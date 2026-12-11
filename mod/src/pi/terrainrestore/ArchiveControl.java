package pi.terrainrestore;
import net.minecraft.*;
import java.nio.file.*;
import java.util.concurrent.*;
import pi.terrainrestore.mixin.PauseAccess;
public final class ArchiveControl {
 private static volatile boolean clearing;
 private static volatile String status="Archive ready";
 private static int delay;
 public static boolean clearing(){return clearing;}
 public static String status(){return status;}
 public static void start(class_310 c,class_437 back){
  if(clearing)return;
  // Do not touch a remote multiplayer session or a live save that cannot be safely disconnected.
  if(c.field_1687!=null){
   if(!WorldHome.eligible(c)){status="Leave the world safely first.";c.method_1507(back);return;}
   if(WorldHome.retained(c)){if(!WorldHome.unload(c)){status="World unload failed; archive kept.";return;}}
   else {var pause=new class_433(true);c.method_1507(pause);((PauseAccess)pause).pi$nativeDisconnect();}
  }
  if(c.field_1687!=null||c.method_1576()!=null){status="World still active; archive kept.";c.method_1507(back);return;}
  if(!StartupWorld.clearPreference()){status="Could not clear preference; archive kept.";c.method_1507(new class_442(false));return;}
  clearing=true;status="Clearing generated archive...";
  synchronized(Restore.class){Restore.epoch++;Restore.active=null;Restore.pending=null;Restore.retainedDir=null;Restore.playerPosition=null;}
  Predictive.sequence.incrementAndGet();Predictive.current=null;Predictive.clicked=0;Predictive.readyTick=0;
  PreparedWorld.reset();WorldHome.reset();
  c.method_1507(new class_442(false));
  delay=3;
  System.out.println("[PI Archive Control] returned to normal title before archive removal");
 }
 static void tick(){
  if(!clearing||delay<=0||--delay!=0)return;
  try{Restore.prewarm.execute(()->{
   try{
    long removed=Retention.prune(Restore.root,"",false,()->clearing,Restore.class,n->Restore.archiveBytes.addAndGet(-n));
    removed+=Retention.prune(Restore.game.resolve("pi-terrainrestore-v1"),"",true,()->clearing,Restore.class,n->{});
    status="Archive cleared; choose a startup world.";
    System.out.println("[PI Archive Control] removed generated archive bytes="+removed+"; saves untouched");
   }catch(Exception e){status="Archive cleanup incomplete; retry.";System.err.println("[PI Archive Control] "+e);}
   finally{
    try(var files=Files.walk(Restore.root)){Restore.archiveBytes.set(files.filter(p->Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)&&p.toString().endsWith(".mesh.gz")).mapToLong(p->{try{return Files.size(p);}catch(Exception e){return 0;}}).sum());}catch(Exception e){System.err.println("[PI Archive Control] recount: "+e);}
    clearing=false;
   }
  });}catch(RejectedExecutionException e){clearing=false;status="Archive cleanup unavailable; retry.";}
 }
}