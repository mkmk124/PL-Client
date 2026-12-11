package pi.terrainrestore;

import java.util.ArrayDeque;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.minecraft.*;
import net.minecraft.server.MinecraftServer;
import pi.terrainrestore.mixin.DuoGoals;

/** Single-player, server-authoritative followers. The client only publishes whether the world is being played. */
public final class DuoEncounter {
    private static final String[] TAG={"pl.duo.mordecai","pl.duo.rigby"};
    private static final String OWNER="pl.duo.owner.";
    private static final String[] NAME={"Mordecai","Rigby"};
    private record Gate(MinecraftServer server,UUID player){}
    public record View(MinecraftServer server,UUID player,UUID bird,UUID fox,int birdId,int foxId,int defeated){}
    private static volatile Gate active;
    static volatile View view;
    // FastQuit can save one integrated server while the next world opens.
    private static final ConcurrentHashMap<MinecraftServer,ArrayDeque<class_1308>> pendingLoads=new ConcurrentHashMap<>();

    public static void init(){
        if(DuoEncounter.class.getResource("/assets/pi_terrainrestore/textures/entity/groundskeepers/rigby.png")==null)return;
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(DuoEncounter::client);
        ServerTickEvents.END_SERVER_TICK.register(DuoEncounter::server);
        ServerEntityEvents.ENTITY_LOAD.register((e,w)->{
            if(e instanceof class_1308 mob&&w.method_8503() instanceof class_1132 server&&role(mob)>=0)
                pendingLoads.computeIfAbsent(server,key->new ArrayDeque<>()).add(mob);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(s->{pendingLoads.remove(s);});
    }
    public static void suspend(){active=null;StrangerPhone.suspend();}
    public static void disconnect(){suspend();view=null;}
    private static void client(class_310 c){
        if(WorldHome.eligible(c)&&c.field_1755==null&&c.method_18506()==null&&!c.method_1493()&&!WorldHome.retained(c)&&!StartupWorld.starting()){
            var id=c.field_1724.method_5667();
            if(active==null||active.server!=c.method_1576()||!active.player.equals(id))active=new Gate(c.method_1576(),id);
        }else active=null;
        DuoVoices.tick(c,active!=null,view);
    }
    public static int role(class_1297 e){
        if(e instanceof class_1428 && e.method_5752().contains(TAG[0]))return 0;
        if(e instanceof class_4019 && e.method_5752().contains(TAG[1]))return 1;
        return -1;
    }
    private static UUID owner(class_1297 e){
        for(String tag:e.method_5752())if(tag.startsWith(OWNER))
            try{return UUID.fromString(tag.substring(OWNER.length()));}catch(IllegalArgumentException ex){return null;}
        return null;
    }
    private static void checkLoaded(MinecraftServer s){
        var loaded=pendingLoads.get(s);
        if(loaded==null)return;
        while(!loaded.isEmpty()){
            var mob=loaded.removeFirst();
            if(mob.method_31481()||mob.method_37908().method_8503()!=s)continue;
            int k=role(mob);UUID id=owner(mob);if(k<0||id==null)continue;
            var p=DuoSave.get(s).existing(id);
            if(p==null||!mob.method_5667().equals(p.ids[k])||(p.defeated&(1<<k))!=0)mob.method_31472();
            else setup(p,k,mob);
        }
    }
    private static void setup(DuoSave.Progress p,int k,class_1308 mob){
        if(p.configured[k]==mob)return;
        var goals=(DuoGoals)mob;goals.pl$goals().method_35113(g->true);goals.pl$targets().method_35113(g->true);
        goals.pl$goals().method_6277(0,new class_1347(mob));mob.method_5980(null);mob.method_5971();
        mob.method_5803(true);p.configured[k]=mob;p.lastPosition[k]=null;p.stalled[k]=0;
    }
    private static void server(MinecraftServer s){
        if(!(s instanceof class_1132)||s.method_3860())return;
        checkLoaded(s);
        Gate play=active;if(play==null||play.server!=s)return;
        var player=s.method_3760().method_14602(play.player);
        if(player==null||!player.method_5805()||player.method_7325())return;
        var state=DuoSave.get(s);var p=state.player(play.player);
        if(p.ticks<1200){p.ticks++;state.method_80();if(p.ticks<1200)return;}
        if(p.defeated==3){
            publish(s,play.player,p,-1,-1);
            if(!p.granted){
                var adv=s.method_3851().method_12896(class_2960.method_60654("pi_terrainrestore:profile/groundskeepers"));
                if(adv!=null){var tracker=player.method_14236();
                    var root=s.method_3851().method_12896(class_2960.method_60654("pi_terrainrestore:profile/root"));
                    if(root!=null&&!tracker.method_12882(root).method_740())tracker.method_12878(root,"earned");
                    p.granted=tracker.method_12882(adv).method_740()||tracker.method_12878(adv,"earned");}
            }
            return;
        }
        int bird=follow(s,state,p,0,player),fox=follow(s,state,p,1,player);
        publish(s,play.player,p,bird,fox);
    }
    private static void publish(MinecraftServer s,UUID owner,DuoSave.Progress p,int bird,int fox){
        var old=view;
        if(old!=null&&old.server==s&&old.player.equals(owner)&&old.birdId==bird&&old.foxId==fox&&old.defeated==p.defeated
            &&java.util.Objects.equals(old.bird,p.ids[0])&&java.util.Objects.equals(old.fox,p.ids[1]))return;
        view=new View(s,owner,p.ids[0],p.ids[1],bird,fox,p.defeated);
    }
    private static class_1308 find(MinecraftServer s,DuoSave.Progress p,int k){
        UUID id=p.ids[k];if(id==null)return null;
        var cached=p.configured[k];
        if(cached!=null&&!cached.method_31481()&&cached.method_5667().equals(id)&&cached.method_5805())return cached;
        for(var world:s.method_3738()){
            var e=world.method_14190(id);
            if(e instanceof class_1308 m&&m.method_5805()&&role(m)==k)return m;
        }
        return null;
    }
    private static boolean airborne(class_3222 player){return player.method_31549().field_7479||player.method_6128();}
    // Prefer a supported landing in a loaded chunk. Water is valid when the player is swimming.
    private static class_2338 landing(class_3222 player,int k){
        var w=player.method_51469();var at=player.method_24515();
        for(int r:new int[]{4,3,2,1,5,6})for(int h:new int[]{0,1,-1,2,-2,3,-3,-4,4})
            for(int j=0;j<8;j++){
                int i=(j+k*4)&7;
                int dx=switch(i){case 0,1,7->r;case 3,4,5->-r;default->0;};
                int dz=switch(i){case 1,2,3->r;case 5,6,7->-r;default->0;};
                var b=at.method_10069(dx,h,dz);
                if(!w.method_24794(b)||!w.method_8621().method_11952(b)||!w.method_22340(b))continue;
                boolean wet=w.method_8316(b).method_15767(class_3486.field_15517);
                boolean headWater=w.method_8316(b.method_10084()).method_15767(class_3486.field_15517);
                if(!w.method_8320(b.method_10084()).method_26215()&&!(wet&&headWater&&player.method_5869()))continue;
                if(w.method_8320(b).method_26215()&&w.method_8320(b.method_10074()).method_26206(w,b.method_10074(),class_2350.field_11036))return b;
                if(wet||(airborne(player)&&w.method_8320(b).method_26215()))return b;
            }
        return null;
    }
    private static class_1308 spawn(DuoSave state,DuoSave.Progress p,int k,class_3222 player){
        var w=player.method_51469();var pos=landing(player,k);if(pos==null)return null;
        class_1308 mob=k==0?class_1299.field_6132.method_5883(w):class_1299.field_17943.method_5883(w);
        if(mob==null)return null;
        mob.method_5808(pos.method_10263()+.5,pos.method_10264(),pos.method_10260()+.5,player.method_36454(),0);
        mob.method_5780(TAG[k]);mob.method_5780(OWNER+player.method_5667());mob.method_5665(class_2561.method_43470(NAME[k]));
        UUID prior=p.ids[k];p.ids[k]=mob.method_5667();setup(p,k,mob);
        if(!w.method_8649(mob)){p.ids[k]=prior;p.configured[k]=null;return null;}
        p.missing[k]=0;state.method_80();return mob;
    }
    private static int follow(MinecraftServer s,DuoSave state,DuoSave.Progress p,int k,class_3222 player){
        if((p.defeated&(1<<k))!=0)return -1;
        var mob=find(s,p,k);int tick=s.method_3780();
        if(mob==null){
            if(p.ids[k]!=null&&++p.missing[k]<80)return -1;
            if(p.ids[k]==null&&p.missing[k]>0&&--p.missing[k]>0)return -1;
            mob=spawn(state,p,k,player);if(mob==null){p.missing[k]=20;return -1;}
        }
        setup(p,k,mob);p.missing[k]=0;
        var w=player.method_51469();boolean abroad=mob.method_37908()!=w;
        double distance=abroad?Double.MAX_VALUE:mob.method_5858(player);
        boolean floating=airborne(player);
        if(mob.method_5740()!=floating){mob.method_5875(floating);mob.field_6017=0;}
        if(floating&&!abroad&&distance<=28*28){
            mob.method_5942().method_6340();mob.field_6017=0;
            var target=player.method_19538().method_1031(k==0?-1.6:1.6,.15,1.1).method_1020(mob.method_19538());
            double length=Math.sqrt(target.method_1027());
            mob.method_18799(target.method_1021(Math.min(.24,.75/Math.max(.001,length))));
            mob.method_5988().method_6226(player,30,30);p.stalled[k]=0;
            return mob.method_5628();
        }
        if(abroad||distance>28*28||p.stalled[k]>=80){
            if(tick%10==0){
                var b=landing(player,k);
                if(b!=null){
                    var dest=new class_243(b.method_10263()+.5,b.method_10264(),b.method_10260()+.5);
                    var moved=mob.method_5731(new class_5454(w,dest,class_243.field_1353,player.method_36454(),0,class_5454.field_52245));
                    if(moved instanceof class_1308 m){mob=m;setup(p,k,mob);p.stalled[k]=0;mob.method_5942().method_6340();}
                }
            }
        }else if(tick%10==0){
            mob.method_5988().method_6226(player,30,30);
            if(distance>9){
                var pos=mob.method_19538();
                boolean stuck=p.lastPosition[k]!=null&&pos.method_1025(p.lastPosition[k])<.12;
                p.stalled[k]=stuck?p.stalled[k]+10:0;p.lastPosition[k]=pos;
                mob.method_5942().method_6335(player,k==0?1.4:1.22);
            }else{mob.method_5942().method_6340();p.stalled[k]=0;p.lastPosition[k]=null;}
        }
        return mob.method_37908()==w?mob.method_5628():-1;
    }
    public static void died(class_1309 mob,class_1282 cause){
        int k=role(mob);if(k<0||!(mob.method_37908() instanceof class_3218 w)||!(w.method_8503() instanceof class_1132 s)||s.method_3860())return;
        UUID owner=owner(mob);if(owner==null)return;
        var state=DuoSave.get(s);var p=state.existing(owner);if(p==null||!mob.method_5667().equals(p.ids[k]))return;
        var attacker=cause.method_5529();
        if(attacker==null)attacker=mob.method_6124();
        if(attacker instanceof class_3222&&owner.equals(attacker.method_5667()))p.defeated|=1<<k;
        p.ids[k]=null;p.configured[k]=null;p.missing[k]=60;state.method_80();
    }
}
