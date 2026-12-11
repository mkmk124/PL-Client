package pi.terrainrestore;
import java.io.*;
import java.nio.*;
import java.nio.channels.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
public final class Predictive {
 static final long LIMIT=192L<<20, DH_LIMIT=64L<<20, TTL=120_000L;
 static final int RADIUS=12;
 static final ExecutorService worker=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"PI-Predictive-Loader");t.setDaemon(true);t.setPriority(Thread.MIN_PRIORITY);return t;});
 static volatile Path game,root;
 static final AtomicLong sequence=new AtomicLong();
 static volatile Job current;
 static volatile long clicked,readyTick;
 static record Job(String name,long ticket,long start,String phase,AtomicLong bytes,AtomicInteger chunks,AtomicBoolean complete){}
 static void init(Path g,Path r){game=g;root=r;worker.execute(()->{
  try{
   Path marker=root.resolve("preferred-world.txt");String candidate=null;
   if(Files.isRegularFile(marker,LinkOption.NOFOLLOW_LINKS)&&Files.size(marker)<512){String v=Files.readString(marker).trim();if(valid(v)!=null)candidate=v;}
   if(candidate!=null&&current==null)request(candidate,"startup",false);
  }catch(Exception e){System.err.println("[PI Predictive] startup discovery: "+e);}
 });}
 static Path valid(String name){
  if(game==null||name==null||name.isBlank())return null;
  try{
   Path n=Path.of(name);if(n.isAbsolute()||n.getNameCount()!=1||name.equals(".")||name.equals(".."))return null;
   Path saves=game.resolve("saves"),p=saves.resolve(n).normalize();
   if(!saves.equals(p.getParent())||!Files.isDirectory(p,LinkOption.NOFOLLOW_LINKS)||Files.isSymbolicLink(p)||!Files.isRegularFile(p.resolve("level.dat"),LinkOption.NOFOLLOW_LINKS))return null;
   if(!p.toRealPath().getParent().equals(saves.toRealPath()))return null;return p;
  }catch(Exception e){return null;}
 }
 public static synchronized void request(String name,String phase,boolean force){
  if(valid(name)==null)return;
  Job old=current;long now=System.currentTimeMillis();
  if(old!=null&&old.name().equals(name)&&(!old.complete().get()||(!force&&now-old.start()<TTL))){
   if(phase.equals("play"))System.out.println("[PI Predictive] Play selected; prior read-ahead bytes="+old.bytes().get()+" chunks="+old.chunks().get()+" complete="+old.complete().get()+" ageMs="+(now-old.start()));
   return;
  }
  long id=sequence.incrementAndGet();Job j=new Job(name,id,now,phase,new AtomicLong(),new AtomicInteger(),new AtomicBoolean());current=j;
  try{worker.execute(()->run(j));}catch(RejectedExecutionException ignored){}
 }
 static void play(String name){clicked=System.nanoTime();readyTick=0;request(name,"play",false);}
 static void playerReady(){if(clicked!=0&&readyTick==0){readyTick=System.nanoTime();System.out.println("[PI Predictive] Play to client player available="+((readyTick-clicked)/1_000_000)+" ms (not first rendered frame)");}}
 static void remember(Path world){try{Files.writeString(root.resolve("last-world.txt"),world.getFileName().toString());}catch(IOException ignored){}}
 static void resetForExit(){clicked=0;readyTick=0;Job j=current;if(j!=null&&j.complete().get())current=null;}
 static boolean live(Job j){return sequence.get()==j.ticket()&&j.bytes().get()<LIMIT&&!Thread.currentThread().isInterrupted();}
 static boolean safeFile(Path f,Path world)throws IOException{return Files.isRegularFile(f,LinkOption.NOFOLLOW_LINKS)&&!Files.isSymbolicLink(f)&&f.toRealPath().startsWith(world.toRealPath());}
 static long read(FileChannel c,long offset,long len,ByteBuffer buf,Job j)throws IOException{
  long total=0;while(len>0&&live(j)){buf.clear();buf.limit((int)Math.min(buf.capacity(),Math.min(len,LIMIT-j.bytes().get())));if(!buf.hasRemaining())break;
   int n=c.read(buf,offset+total);if(n<=0)break;total+=n;len-=n;j.bytes().addAndGet(n);}
  return total;
 }
 static void sequential(Path f,Path world,long max,ByteBuffer buf,Job j){
  try{if(!live(j)||!safeFile(f,world))return;try(var c=FileChannel.open(f,StandardOpenOption.READ,LinkOption.NOFOLLOW_LINKS)){read(c,0,Math.min(max,c.size()),buf,j);}}catch(IOException ignored){}
 }
 record Chunk(int x,int z,int distance){}
 static void regionChunks(Path dim,Path world,int cx,int cz,ByteBuffer buf,Job j)throws IOException{
  List<Chunk> chunks=new ArrayList<>();for(int dx=-RADIUS;dx<=RADIUS;dx++)for(int dz=-RADIUS;dz<=RADIUS;dz++)chunks.add(new Chunk(cx+dx,cz+dz,Math.max(Math.abs(dx),Math.abs(dz))));
  chunks.sort(Comparator.comparingInt(Chunk::distance));
  Map<Path,FileChannel> open=new HashMap<>();Map<Path,ByteBuffer> headers=new HashMap<>();Set<Path> absent=new HashSet<>();
  try{for(Chunk ch:chunks){
   if(!live(j))break;Path p=dim.resolve("region").resolve("r."+Math.floorDiv(ch.x(),32)+"."+Math.floorDiv(ch.z(),32)+".mca");
   if(absent.contains(p))continue;
   FileChannel c=open.get(p);ByteBuffer h=headers.get(p);
   if(c==null){
    if(!safeFile(p,world)){absent.add(p);continue;}
    c=FileChannel.open(p,StandardOpenOption.READ,LinkOption.NOFOLLOW_LINKS);open.put(p,c);h=ByteBuffer.allocate(4096);
    while(h.hasRemaining()){int n=c.read(h,h.position());if(n<=0)break;j.bytes().addAndGet(n);}
    if(h.position()!=4096){absent.add(p);continue;}h.flip();headers.put(p,h);
   }
   if(h==null)continue;int i=(Math.floorMod(ch.x(),32)+32*Math.floorMod(ch.z(),32))*4;int loc=h.getInt(i);long offset=((long)(loc>>>8))*4096L;long len=(loc&255L)*4096L;
   if(offset<8192||len<=0||offset+len>c.size())continue;
   if(read(c,offset,len,buf,j)==len)j.chunks().incrementAndGet();
  }}finally{for(FileChannel c:open.values())try{c.close();}catch(IOException ignored){}}
 }
 static void run(Job j){
  if(!live(j))return;long start=System.nanoTime();Path world=valid(j.name());if(world==null)return;
  try{
   ByteBuffer b=ByteBuffer.allocate(65536);sequential(world.resolve("level.dat"),world,8L<<20,b,j);
   Path saved=root.resolve(Restore.hash(j.name())).resolve("position.txt");if(!Files.isRegularFile(saved,LinkOption.NOFOLLOW_LINKS)||Files.size(saved)>512){System.out.println("[PI Predictive] "+j.phase()+" metadata only: no recorded player position");return;}
   List<String> info=Files.readAllLines(saved);if(info.size()!=3)return;
   Path dim=world;switch(info.get(0)){case "minecraft:the_nether":dim=world.resolve("DIM-1");break;case "minecraft:the_end":dim=world.resolve("DIM1");break;case "minecraft:overworld":break;default:return;}
   int cx=Math.floorDiv(Integer.parseInt(info.get(1)),16),cz=Math.floorDiv(Integer.parseInt(info.get(2)),16);
   regionChunks(dim,world,cx,cz,b,j);
   sequential(dim.resolve("data").resolve("DistantHorizons.sqlite"),world,DH_LIMIT,b,j);
   sequential(dim.resolve("data").resolve("DistantHorizons.sqlite-wal"),world,16L<<20,b,j);
  }catch(Exception e){System.err.println("[PI Predictive] "+j.phase()+" read-ahead: "+e);}
  finally{j.complete().set(true);System.out.println("[PI Predictive] "+j.phase()+" read-ahead "+(sequence.get()==j.ticket()?"finished":"cancelled")+" bytes="+j.bytes().get()+" nearbyChunks="+j.chunks().get()+" ms="+((System.nanoTime()-start)/1_000_000)+" (OS file cache; no live world started)");}
 }
}