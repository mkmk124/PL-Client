package pi.terrainrestore;
import net.minecraft.*;
import java.util.*;
import net.minecraft.server.MinecraftServer;
/** Mirror only earned PI awards to the local integrated server's native advancements.
 * Never grant on remote servers, never change any vanilla advancement. */
public final class NativeAchievements {
 private static long last;
 private static boolean reported,missing;
 public static void tick(class_310 c){
  if(!WorldHome.eligible(c)||DiscordProfile.profile()==null)return;
  long now=System.nanoTime();if(now-last<1_000_000_000L)return;last=now;
  var server=c.method_1576();var uuid=c.field_1724.method_5667();
  var earned=ProfileAchievements.ALL.stream().filter(a->!a.id().equals("groundskeepers")&&ProfileAchievements.has(a.id())).map(ProfileAchievements.Award::id).toList();
  server.execute(()->{
   try{
    if(server.method_3860())return;
    var player=server.method_3760().method_14602(uuid);if(player==null)return;
    var manager=server.method_3851();
    var root=manager.method_12896(class_2960.method_60654("pi_terrainrestore:profile/root"));
    if(root==null){if(!missing){missing=true;System.out.println("[PI Advancements] native data pack not available in this world");}return;}
    var tracker=player.method_14236();
    if(!tracker.method_12882(root).method_740())tracker.method_12878(root,"earned");
    int granted=0;
    for(String id:earned){var adv=manager.method_12896(class_2960.method_60654("pi_terrainrestore:profile/"+id));if(adv!=null&&!tracker.method_12882(adv).method_740()&&tracker.method_12878(adv,"earned"))granted++;}
    if(!reported||granted>0){reported=true;System.out.println("[PI Advancements] native local profile tab ready; newly granted="+granted);}
   }catch(Exception e){if(!missing){missing=true;System.err.println("[PI Advancements] sync skipped: "+e.getClass().getSimpleName());}}
  });
 }
}
