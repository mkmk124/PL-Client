package pi.terrainrestore;
import java.nio.file.*;
import net.minecraft.*;
public final class StartupWorld {
 private static volatile String pinned; private static String loading,hovered;
 private static boolean initialized,attempted;
 private static long hoverAt;
 private static int quiet;
 private static final String FILE="preferred-world.txt";
 private static Path attemptFile(){return Predictive.root.resolve("startup-world-in-progress.txt");}
 private static void forgetAttempt() throws java.io.IOException {Files.deleteIfExists(attemptFile());}
 private static void fallback(String reason){
  pinned=null;loading=null;attempted=true;
  System.out.println("[PL Menu] Using the landscape: "+reason);
 }
 public static String pinned(){return pinned;}
 public static boolean preferred(String name){return name!=null&&name.equals(pinned);}
 public static String currentFolder(class_310 c){
  if(c.method_1576()==null)return null;
  try{return c.method_1576().method_27050(class_5218.field_24188).toAbsolutePath().normalize().getFileName().toString();}catch(Exception e){return null;}
 }
 public static boolean loaded(String name){var c=class_310.method_1551();return WorldHome.retained(c)&&name!=null&&name.equals(currentFolder(c));}
 public static boolean loading(String name){return loading!=null&&loading.equals(name);}
 public static void confirmResume(class_310 c,String name){
  if(!loaded(name))return;
  class_437 back=c.field_1755;
  c.method_1507(new class_410(ok->{
   if(ok&&loaded(name)){System.out.println("[PI World Home] resume confirmed from world list");WorldHome.resume(c);}
   else c.method_1507(back);
  },class_2561.method_43470("Resume world?"),class_2561.method_43470("This world is already loaded and paused. Resume exactly where you left off?"),class_2561.method_43470("Resume"),class_2561.method_43470("Cancel")));
 }
 public static boolean inList(){return class_310.method_1551().field_1755 instanceof class_526;}
 static String read(Path file){try{if(Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS)&&Files.size(file)<512)return Files.readString(file).trim();}catch(Exception ignored){}return null;}
 static void init(){
  if(initialized||Predictive.root==null)return;initialized=true;
  Path file=Predictive.root.resolve(FILE);String stored=read(file);
  if(stored!=null){
   if(Predictive.valid(stored)!=null){
    if(stored.equals(read(attemptFile())))fallback("previous startup did not complete; pin the world again to retry");
    else pinned=stored;
   }
   return;
  }
  // A new player sees the landscape until they pin a world.
 }
 public static void pin(String name){
  if(ArchiveControl.clearing()||Predictive.valid(name)==null)return;
  try{
   Path dest=Predictive.root.resolve(FILE),tmp=Files.createTempFile(Predictive.root,"preferred-",".tmp");
   try{Files.writeString(tmp,name);Files.move(tmp,dest,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}finally{Files.deleteIfExists(tmp);}
   forgetAttempt();
   if(!name.equals(pinned))StartupGlass.clearDisk();
   pinned=name;attempted=true;System.out.println("[PI Startup World] preferred world="+name+"; applies on next launch");
   if(class_310.method_1551().field_1687==null)Predictive.request(name,"preferred",false);
  }catch(Exception e){System.err.println("[PI Startup World] could not save preference: "+e);}
 }
 public static boolean clearPreference(){
  try{
   Path dest=Predictive.root.resolve(FILE),tmp=Files.createTempFile(Predictive.root,"preferred-",".tmp");
   try{Files.writeString(tmp,"");Files.move(tmp,dest,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}finally{Files.deleteIfExists(tmp);}
   forgetAttempt();StartupGlass.clearDisk();pinned=null;loading=null;attempted=true;initialized=true;hovered=null;return true;
  }catch(Exception e){System.err.println("[PI Startup World] could not clear preference: "+e);return false;}
 }
 public static void hover(String name){hovered=name;hoverAt=System.nanoTime();}
 public static boolean pinHovered(class_310 c){
  if(ArchiveControl.clearing()||!inList()||hovered==null||System.nanoTime()-hoverAt>500_000_000L||Predictive.valid(hovered)==null)return false;
  String target=hovered;class_437 back=c.field_1755;
  c.method_1507(new class_410(ok->{if(ok)pin(target);c.method_1507(back);},class_2561.method_43470("Set startup world?"),class_2561.method_43470("Make this world the preferred startup world? Restart Minecraft to load it behind the main menu. Exploring it builds the terrain archive. Your previous save and player data are not deleted."),class_2561.method_43470("Pin world"),class_2561.method_43470("Cancel")));
  return true;
 }
 public static void tick(class_310 c){
  init();
  if(attempted||!initialized)return;
  if(c.field_1687!=null){attempted=true;return;}
  if(!(c.field_1755 instanceof class_442)||c.method_18506()!=null){quiet=0;return;}
  if(++quiet<20)return;
  attempted=true;
  if(class_437.method_25442()){System.out.println("[PI Startup World] Shift held: startup preload skipped");return;}
  if(pinned==null)return; if(Predictive.valid(pinned)==null){fallback("preferred world is missing");return;}
  String name=pinned;
  // Validate normal save format and version before opening. Native loader still owns all warnings and locks.
  try(var session=c.method_1586().method_52236(name)){
   var summary=session.method_29584(session.method_54545());
   if(!summary.method_38496()||summary.method_33405().method_33406()){fallback("incompatible save");return;}
  }catch(Exception e){fallback("save validation failed");return;}
  try{Files.writeString(attemptFile(),name);}catch(java.io.IOException e){fallback("startup marker unavailable");return;}
  loading=name;
  System.out.println("[PI Startup World] opening preferred world during startup: "+name);
  try{c.method_41735().method_57784(name,()->{fallback("world opening cancelled");c.method_1507(new class_442(false));});}
  catch(Exception e){fallback("world opening failed");System.err.println("[PI Startup World] native startup load failed: "+e);}
 }
 public static boolean finish(class_310 c){
  if(loading==null||!WorldHome.eligible(c)||!loading.equals(currentFolder(c)))return false;
  try{forgetAttempt();}catch(java.io.IOException e){System.err.println("[PL Menu] Could not clear startup marker");}
  loading=null;var pause=new class_433(true);c.method_1507(pause);WorldHome.open(pause,c);System.out.println("[PI Startup World] startup world retained behind title");return true;
 }
 public static boolean starting(){return loading!=null;} public static boolean cover(class_310 c){init(); return pinned!=null&&!class_437.method_25442()&&(loading!=null||(!attempted&&c.field_1687==null));}
 public static void clearLoading(){loading=null;}
 public static void switchWorld(class_310 c,class_34 summary){
  String name=summary.method_248();if(loaded(name)){WorldHome.resume(c);return;}
  if(!summary.method_54552()||Predictive.valid(name)==null)return;
  class_437 back=c.field_1755;
  String warning="This world is not currently preloaded. It will load normally, with predictive read-ahead. Switching worlds removes our generated terrain archive for the previous world, so revisiting it requires rebuilding. Your actual saves and player data are preserved. To preload this world at startup, hover over it and press Ctrl+P, then restart Minecraft. Explore it to build its terrain archive.";
  c.method_1507(new class_410(ok->{
   if(!ok){c.method_1507(back);return;}
   if(WorldHome.retained(c)&&!WorldHome.unload(c)){return;}
   Predictive.request(name,"confirmed-switch",false);
   c.method_41735().method_57784(name,()->c.method_1507(new class_526(new class_442(false))));
  },class_2561.method_43470("Load a different world?"),class_2561.method_43470(warning),class_2561.method_43470("Load normally"),class_2561.method_43470("Cancel")));
 }
 public static void manage(class_310 c){
  class_437 back=c.field_1755;
  c.method_1507(new class_410(ok->{if(!ok){c.method_1507(back);return;}if(WorldHome.unload(c))c.method_1507(new class_526(new class_442(false)));},class_2561.method_43470("Unload retained world?"),class_2561.method_43470("Save and unload the current world to create, edit, recreate or delete worlds. Your saves are preserved unless you explicitly delete a world using Minecraft's normal controls."),class_2561.method_43470("Save and unload"),class_2561.method_43470("Cancel")));
 }
}