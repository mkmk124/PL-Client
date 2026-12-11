package pi.terrainrestore;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.*;

/** Stored in this world's overworld data, shared across its dimensions. */
final class DuoSave extends class_18 {
    static final class Progress {
        int ticks, defeated;
        int phoneTicks, messages;
        long firstTextTime=-1;
        int phoneWait, phoneRetry;
        String phoneDimension="";
        class_2338 phoneSite;
        class_8113.class_8122 phoneDisplay;
        final UUID[] ids=new UUID[2];
        final int[] missing=new int[2];
        final int[] stalled=new int[2];
        final class_243[] lastPosition=new class_243[2];
        final class_1308[] configured=new class_1308[2];
        boolean granted;
    }
    private final Map<UUID,Progress> players=new HashMap<>();
    private static final class_18.class_8645<DuoSave> TYPE=new class_18.class_8645<>(DuoSave::new,DuoSave::load,null);
    static DuoSave get(net.minecraft.server.MinecraftServer server){
        return server.method_30002().method_17983().method_17924(TYPE,"pl_groundskeeper_duo");
    }
    Progress player(UUID id){return players.computeIfAbsent(id,key->new Progress());}
    Progress existing(UUID id){return players.get(id);}
    private static DuoSave load(class_2487 in,class_7225.class_7874 registries){
        DuoSave state=new DuoSave();
        for(String key:in.method_10541()){
            UUID owner;
            try{owner=UUID.fromString(key);}catch(IllegalArgumentException ex){continue;}
            var n=in.method_10562(key);var p=state.player(owner);
            p.ticks=Math.clamp(n.method_10550("played"),0,1200);p.defeated=n.method_10550("defeated")&3;
            p.firstTextTime=n.method_10545("firstTextTime")?n.method_10537("firstTextTime"):-1;
            p.phoneTicks=Math.clamp(n.method_10550("phoneTicks"),0,StrangerPhone.LAST_TICK);
            p.messages=Math.clamp(n.method_10550("phoneMessages"),0,StrangerPhone.COUNT);
            // Before ground encounters, phoneTicks was the only pre-message clock.
            p.phoneWait=Math.clamp(n.method_10545("phoneWait") ? n.method_10550("phoneWait") : p.phoneTicks,0,GroundPhone.WAIT_TICKS);
            if(p.messages==0 && n.method_10545("phoneSite") && !n.method_10558("phoneDimension").isEmpty()){
                p.phoneSite=class_2338.method_10092(n.method_10537("phoneSite"));
                p.phoneDimension=n.method_10558("phoneDimension");
            }
            for(int i=0;i<2;i++)if(n.method_25928("mob"+i))p.ids[i]=n.method_25926("mob"+i);
        }
        return state;
    }
    @Override public class_2487 method_75(class_2487 out,class_7225.class_7874 registries){
        players.forEach((owner,p)->{
            var n=new class_2487();n.method_10569("played",p.ticks);n.method_10569("defeated",p.defeated);
            if(p.firstTextTime>=0)n.method_10544("firstTextTime",p.firstTextTime);
            n.method_10569("phoneTicks",p.phoneTicks);n.method_10569("phoneMessages",p.messages);
            n.method_10569("phoneWait",p.phoneWait);
            if(p.phoneSite!=null){
                n.method_10544("phoneSite",p.phoneSite.method_10063());
                n.method_10582("phoneDimension",p.phoneDimension);
            }
            for(int i=0;i<2;i++)if(p.ids[i]!=null)n.method_25927("mob"+i,p.ids[i]);
            out.method_10566(owner.toString(),n);
        });
        return out;
    }
}
