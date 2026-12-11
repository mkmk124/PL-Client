package pi.terrainrestore;
import java.nio.file.*;
import java.util.*;
import com.mojang.serialization.Dynamic;
import net.minecraft.*;
public final class PreparedWorld {
 private record Prepared(String name,Dynamic<?> data,class_6904 load,List<String> packs,long time){}
 private static Prepared cached;
 private static String attempted,armed;
 private static boolean preparing;
 private static int quietTicks;
 private static final long TTL=120_000L; private static long armedAt;
 private static boolean simple(String name){
  Path world=Predictive.valid(name);if(world==null)return false;
  try{
   Path packs=world.resolve("datapacks");
   if(Files.exists(packs,LinkOption.NOFOLLOW_LINKS)){
    if(!Files.isDirectory(packs,LinkOption.NOFOLLOW_LINKS)||Files.isSymbolicLink(packs))return false;
    try(var files=Files.list(packs)){if(files.findAny().isPresent())return false;}
   }
   return true;
  }catch(Exception e){return false;}
 }
 public static void arm(String name){armedAt=System.currentTimeMillis();armed=name;if(cached!=null&&!cached.name().equals(name))clear();}
 public static void reset(){armed=null;attempted=null;quietTicks=0;clear();}
 public static void clear(){Prepared p=cached;cached=null;if(p!=null)try{p.load().close();}catch(Exception e){System.err.println("[PI Prepared World] close: "+e);}}
 public static void tick(class_310 c){
  if(preparing)return; if(StartupWorld.pinned()==null||ArchiveControl.clearing()){clear();return;}
  if(c.field_1687!=null){if(cached!=null)clear();armed=null;return;}
  if(cached!=null&&System.currentTimeMillis()-cached.time()>TTL){clear();attempted=null;}
  if(armed!=null){if(System.currentTimeMillis()-armedAt<30000)return;armed=null;attempted=null;}
  boolean menu=c.field_1755 instanceof class_442||c.field_1755 instanceof class_526;
  if(!menu){quietTicks=0;attempted=null;clear();return;}
  if(++quietTicks<10)return;
  var job=Predictive.current;if(job==null){try{Path marker=Predictive.root.resolve("preferred-world.txt");if(Files.isRegularFile(marker,LinkOption.NOFOLLOW_LINKS)&&Files.size(marker)<512)Predictive.request(Files.readString(marker).trim(),"menu-return",false);}catch(Exception ignored){}return;}String name=job.name();
  if(cached!=null&&!cached.name().equals(name))clear();
  if(name.equals(attempted)||!simple(name))return;
  attempted=name;preparing=true;class_6904 load=null;long start=System.nanoTime();
  try(var session=c.method_1586().method_52236(name)){
   Dynamic<?> data=session.method_54545();
   class_34 summary=session.method_29584(data);
   if(!summary.method_38496()||summary.method_33405().method_33406())return;
   var manager=class_3286.method_45285(session);
   load=c.method_41735().method_54610(data,false,manager); for(class_5363 dimension:load.comp_358().method_45926().method_30530(class_7924.field_41224)){dimension.comp_1013().method_59825();}
   // Vanilla uses the same server-resource load object. Do not initialize a server or tick a world here.
   if(c.field_1687!=null||armed!=null||Predictive.current==null||!name.equals(Predictive.current.name()))return;
   cached=new Prepared(name,data,load,List.copyOf(manager.method_29210()),System.currentTimeMillis());load=null;
   System.out.println("[PI Prepared World] native datapack/registry/generator preparation complete in "+((System.nanoTime()-start)/1_000_000)+" ms; enabled packs="+cached.packs().size());
  }catch(Exception e){System.err.println("[PI Prepared World] preparation skipped: "+e);}
  finally{if(load!=null)try{load.close();}catch(Exception ignored){}preparing=false;}
 }
 public static class_6904 take(Dynamic<?> data,boolean safeMode,class_3283 manager){
  if(preparing||safeMode||armed==null||cached==null)return null;
  Prepared p=cached;
  try{
   if(!p.name().equals(armed)||!simple(armed)||System.currentTimeMillis()-p.time()>TTL||!Objects.equals(p.data().getValue(),data.getValue())){System.out.println("[PI Prepared World] cache invalidated: world data changed or expired");clear();return null;}
   // Configure the real pack manager using vanilla's own pack-selection path.
   var selection=class_32.method_54522(data,manager,false); net.minecraft.server.MinecraftServer.method_29736(manager,selection.comp_636(),selection.comp_993(),selection.comp_637());
   if(!p.packs().equals(List.copyOf(manager.method_29210()))){System.out.println("[PI Prepared World] pack selection changed; native load; prepared="+p.packs()+" actual="+manager.method_29210()+"");clear();return null;}
   cached=null;armed=null;
   System.out.println("[PI Prepared World] reused native prepared registries and datapacks");return p.load();
  }catch(Exception e){clear();System.err.println("[PI Prepared World] validation fallback: "+e);return null;}
 }
}