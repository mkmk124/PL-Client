package pi.terrainrestore;

import java.util.UUID;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.*;
import net.minecraft.server.MinecraftServer;

/** Scripted, offline phone thread belonging to the current single-player save. */
public final class StrangerPhone {
    static final String CONTACT="crazy";
    static final String[] TEXTS={"you still up?", "check your pockets.", "I'm gonna take them.", "I'm gonna take them yams."};
    private static final int[] ARRIVALS={300,500,760,1020};
    static final int COUNT=TEXTS.length, LAST_TICK=ARRIVALS[COUNT-1];
    public static final class_2960 MODEL=id("item/stranger_phone");
    private static final class_3414 CHIME=class_3414.method_47908(id("stranger_text"));
    private static final class_2487 MARKER=new class_2487();
    static {MARKER.method_10556("pl_stranger_phone",true);}
    private record Session(MinecraftServer server,UUID owner){}
    private record Inbox(Session owner,int count,long firstTime){}
    private static volatile Session active;
    private static volatile Inbox inbox;
    private static Session clientSession;
    static int bannerMessage=-1;
    static long bannerStart;
    public static class_2960 id(String path){return class_2960.method_60654("pi_terrainrestore:"+path);}
    public static void init(){
        ModelLoadingPlugin.register(ctx->ctx.addModels(MODEL));
        ClientTickEvents.END_CLIENT_TICK.register(StrangerPhone::client);
        ServerTickEvents.END_SERVER_TICK.register(StrangerPhone::server);
    }
    public static void suspend(){active=null;}
    private static boolean same(Session s,class_310 c){
        return s!=null&&c.method_1576()==s.server&&c.field_1724!=null&&s.owner.equals(c.field_1724.method_5667());
    }
    private static void client(class_310 c){
        if(!WorldHome.eligible(c)){
            suspend();clientSession=null;bannerMessage=-1;inbox=null;return;
        }
        if(!same(clientSession,c)){clientSession=new Session(c.method_1576(),c.field_1724.method_5667());bannerMessage=-1;}
        boolean playing=(c.field_1755==null||c.field_1755 instanceof StrangerPhoneScreen)&&!WorldHome.retained(c)
            &&!StartupWorld.starting()&&!c.method_1493()&&c.method_18506()==null;
        active=playing?clientSession:null;
        if(!playing)bannerMessage=-1;
    }
    static int count(class_310 c){var i=inbox;return i!=null&&same(i.owner,c)?i.count:0;}
    static long firstTime(class_310 c){var i=inbox;return i!=null&&same(i.owner,c)?i.firstTime:-1;}
    public static boolean isPhone(class_1799 stack){
        if(!stack.method_31574(class_1802.field_8407))return false;
        var tag=stack.method_57824(class_9334.field_49628);
        return tag!=null&&tag.method_57460(MARKER);
    }
    static class_1799 makePhone(){
        var stack=new class_1799(class_1802.field_8407);
        stack.method_57379(class_9334.field_49628,class_9279.method_57456(MARKER));
        stack.method_57379(class_9334.field_50239,class_2561.method_43470("Phone"));
        stack.method_57379(class_9334.field_50071,1);
        stack.method_57379(class_9334.field_49632,new class_9290(java.util.List.of(class_2561.method_43470("Left-click to read messages"))));
        return stack;
    }
    static boolean give(class_1661 inv){
        for(int i=0;i<inv.method_5439();i++)if(isPhone(inv.method_5438(i)))return true;
        int empty=inv.method_7376();if(empty<0)return false;
        int slot=empty;
        if(empty>=9){
            slot=inv.field_7545==8?7:8;
            inv.method_5447(empty,inv.method_5438(slot));
        }
        inv.method_5447(slot,makePhone());inv.method_5431();return true;
    }
    private static void server(MinecraftServer s){
        var session=active;
        if(session==null||session.server!=s||s.method_3860())return;
        var player=s.method_3760().method_14602(session.owner);
        if(player==null||!player.method_5805()||player.method_7325())return;
        var state=DuoSave.get(s);var p=state.player(session.owner);
        if(p.messages<COUNT){
            if(p.messages==0){
                if(!GroundPhone.collect(player,state,p))return;
                p.phoneTicks=ARRIVALS[0];
            }
            int due=ARRIVALS[p.messages];
            if(p.phoneTicks<due){p.phoneTicks++;state.method_80();}
            if(p.phoneTicks>=due){
                int message=p.messages++;if(message==0)p.firstTextTime=s.method_30002().method_8532();state.method_80();
                publish(session,p.messages,p.firstTextTime);
                var c=class_310.method_1551();
                c.execute(()->{
                    if(!same(session,c))return;
                    bannerStart=System.nanoTime();bannerMessage=message;
                    if(c.field_1755 instanceof StrangerPhoneScreen screen)screen.received(message,bannerStart);
                    c.method_1483().method_4873(class_1109.method_4757(CHIME,1f,.72f));
                });
                return;
            }
        }
        publish(session,p.messages,p.firstTextTime);
    }
    private static void publish(Session session,int count,long time){
        var i=inbox;if(i==null||!i.owner.equals(session)||i.count!=count||i.firstTime!=time)inbox=new Inbox(session,count,time);
    }
    public static boolean held(class_310 c){
        return WorldHome.eligible(c)&&!WorldHome.retained(c)&&c.field_1755==null&&isPhone(c.field_1724.method_6047());
    }
    public static void open(class_310 c){
        if(c.field_1761!=null&&c.field_1761.method_2923())c.field_1761.method_2925();
        c.method_1507(new StrangerPhoneScreen());
    }
}
