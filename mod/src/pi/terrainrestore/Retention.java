package pi.terrainrestore;
import java.io.*;
import java.nio.file.*;
import java.util.function.*;
import java.util.regex.*;
final class Retention {
 private static final Pattern WORLD=Pattern.compile("[0-9a-f]{64}");
 private static final Pattern V2=Pattern.compile("(sodium|dh)-[0-9a-f]{64}\\.mesh\\.gz");
 private static final Pattern V1=Pattern.compile("(sodium|dh)-[0-9a-f]{64}-[0-9a-f-]{36}\\.mesh\\.gz");
 private static final Pattern SESSION=Pattern.compile("[0-9a-f-]{36}");
 static long prune(Path base,String keep,boolean legacy,BooleanSupplier valid,Object lock,LongConsumer onDelete)throws IOException{
  if(!Files.isDirectory(base,LinkOption.NOFOLLOW_LINKS)||Files.isSymbolicLink(base))return 0;
  Path real=base.toRealPath(); long removed=0;
  try(var worlds=Files.newDirectoryStream(base)){
   for(Path world:worlds){
    String name=world.getFileName().toString();
    if(name.equals(keep)||!WORLD.matcher(name).matches()||!safeDir(world,real))continue;
    if(legacy){
     try(var sessions=Files.newDirectoryStream(world)){
      for(Path session:sessions){
       if(!SESSION.matcher(session.getFileName().toString()).matches()||!safeDir(session,real))continue;
       try(var files=Files.newDirectoryStream(session)){for(Path f:files){long n=delete(f,real,V1,valid,lock,onDelete);if(n<0)return removed;removed+=n;}}
      }
     }
     long n=delete(world.resolve("latest.txt"),real,null,valid,lock,onDelete);if(n<0)return removed;removed+=n;
    }else{
     try(var files=Files.newDirectoryStream(world)){
      for(Path f:files){long n=delete(f,real,V2,valid,lock,onDelete);if(n<0)return removed;removed+=n;}
     }
     long n=delete(world.resolve("position.txt"),real,null,valid,lock,onDelete);if(n<0)return removed;removed+=n;
    }
   }
  }
  return removed;
 }
 static boolean safeDir(Path p,Path root)throws IOException{return Files.isDirectory(p,LinkOption.NOFOLLOW_LINKS)&&!Files.isSymbolicLink(p)&&p.toRealPath().startsWith(root);}
 private static long delete(Path f,Path real,Pattern pattern,BooleanSupplier valid,Object lock,LongConsumer onDelete)throws IOException{
  if(pattern!=null&&!pattern.matcher(f.getFileName().toString()).matches())return 0;
  synchronized(lock){
   if(!valid.getAsBoolean())return -1;
   if(!Files.isRegularFile(f,LinkOption.NOFOLLOW_LINKS)||Files.isSymbolicLink(f)||!f.toRealPath().startsWith(real))return 0;
   long size=Files.size(f);
   if(Files.deleteIfExists(f)){if(pattern!=null)onDelete.accept(size);return size;}
   return 0;
  }
 }
}