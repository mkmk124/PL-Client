package pi.terrainrestore;
import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.FileTime;
import java.util.*;
import java.util.function.*;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;
import com.seibel.distanthorizons.core.pos.DhSectionPos;
final class Eviction {
 static final long HIGH=7L<<30, LOW=6L<<30, RECENT=300000;
 static final Pattern FILE=Pattern.compile("(sodium|dh)-[0-9a-f]{64}\\.mesh\\.gz");
 record Position(Path dir,String dim,int x,int z){}
 record Item(Path path,String key,long bytes,long touched,long distance,boolean protectedArea){}
 static void touch(Path p) {
  try{long now=System.currentTimeMillis();if(now-Files.getLastModifiedTime(p,LinkOption.NOFOLLOW_LINKS).toMillis()>RECENT&&Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS))Files.setLastModifiedTime(p,FileTime.fromMillis(now));}catch(IOException ignored){}
 }
 static Item inspect(Path p,Position pos)throws IOException{
  if(!FILE.matcher(p.getFileName().toString()).matches()||!Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)||Files.isSymbolicLink(p))return null;
  try(var in=new DataInputStream(new GZIPInputStream(Files.newInputStream(p,LinkOption.NOFOLLOW_LINKS)))){
   if(in.readInt()!=0x50495431)return null;String engine=in.readUTF(),key=in.readUTF();
   if(!p.getFileName().toString().startsWith(engine+"-"))return null;
   int split=key.indexOf('|');if(split<0)return null;
   String dim=key.substring(0,split),k=key.substring(split+1);long dist;
   if(engine.equals("sodium")){
    String[] xyz=k.split(":");if(xyz.length!=3)return null;
    long x=16L*Integer.parseInt(xyz[0]),z=16L*Integer.parseInt(xyz[2]);dist=Math.max(axisDistance(pos.x(),x,16),axisDistance(pos.z(),z,16));
   }else if(engine.equals("dh")){
    int colon=k.indexOf(':');if(colon<1)return null;long code=Long.parseLong(k.substring(0,colon));int width=DhSectionPos.getBlockWidth(code);if(width<=0)return null;
    dist=Math.max(axisDistance(pos.x(),DhSectionPos.getMinCornerBlockX(code),width),axisDistance(pos.z(),DhSectionPos.getMinCornerBlockZ(code),width));
   }else return null;
   boolean same=dim.equals(pos.dim());boolean protect=same&&dist<= (engine.equals("sodium")?256:512);
   return new Item(p,engine+"|"+key,Files.size(p),Files.getLastModifiedTime(p,LinkOption.NOFOLLOW_LINKS).toMillis(),same?dist:Long.MAX_VALUE,protect);
  }catch(IllegalArgumentException ex){return null;}
 }
 static long axisDistance(long v,long start,long width){return Math.max(0,Math.max(start-v,v-(start+width-1)));}
 static long prune(Path root,Position pos,long need,BooleanSupplier valid,Object lock,LongConsumer onDelete)throws IOException{
  if(need<=0||!Files.isDirectory(root,LinkOption.NOFOLLOW_LINKS)||Files.isSymbolicLink(root)||!Files.isDirectory(pos.dir(),LinkOption.NOFOLLOW_LINKS)||Files.isSymbolicLink(pos.dir()))return 0;
  Path real=root.toRealPath(),dir=pos.dir().toRealPath();if(!dir.getParent().equals(real))return 0;
  List<Item> items=new ArrayList<>();Map<String,Long> newest=new HashMap<>();
  try(var files=Files.newDirectoryStream(dir,"*.mesh.gz")){for(Path p:files){if(!valid.getAsBoolean())return 0;try{Item i=inspect(p,pos);if(i!=null){items.add(i);newest.merge(i.key(),i.touched(),Math::max);}}catch(IOException ignored){}}}
  // Older versions of the same section first; then least recently seen, farther away first.
  items.sort(Comparator.comparing((Item i)->i.touched()>=newest.get(i.key())).thenComparingLong(i->i.touched()/RECENT).thenComparing(Comparator.comparingLong(Item::distance).reversed()));
  long removed=0;for(Item i:items){
   if(removed>=need||!valid.getAsBoolean())break;if(i.protectedArea())continue;
   synchronized(lock){if(!valid.getAsBoolean())break;Path p=i.path();if(!Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)||Files.isSymbolicLink(p)||!p.toRealPath().getParent().equals(dir))continue;
   if(Files.getLastModifiedTime(p,LinkOption.NOFOLLOW_LINKS).toMillis()!=i.touched())continue;
   if(Files.deleteIfExists(p)){removed+=i.bytes();onDelete.accept(i.bytes());}}
  }
  return removed;
 }
}