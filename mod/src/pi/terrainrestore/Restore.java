package pi.terrainrestore;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.zip.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientWorldEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
public final class Restore implements ClientModInitializer {
 public record Part(String name,int[] segments,ByteBuffer bytes){}
 static final long LIMIT=8L<<30, MIN_FREE=15L<<30;
 static final int BUFFER_BUDGET=32<<20;
 static final Semaphore permits=new Semaphore(BUFFER_BUDGET,true);
 static final AtomicLong archiveBytes=new AtomicLong(),reserved=new AtomicLong(),written=new AtomicLong(),duplicates=new AtomicLong(),errors=new AtomicLong(),sodium=new AtomicLong(),dh=new AtomicLong(),pressure=new AtomicLong();
 static final ThreadPoolExecutor io=new ThreadPoolExecutor(2,2,0,TimeUnit.MILLISECONDS,new ArrayBlockingQueue<>(128),r->{Thread t=new Thread(r,"PI-TerrainRestore-Writer");t.setDaemon(true);t.setPriority(Thread.NORM_PRIORITY-2);return t;},new ThreadPoolExecutor.CallerRunsPolicy());
 static final ExecutorService prewarm=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"PI-TerrainRestore-ReadAhead");t.setDaemon(true);t.setPriority(Thread.MIN_PRIORITY);return t;});
 static volatile Session active,pending; static volatile long epoch;
 static volatile Path root,game,retainedDir;
 static volatile boolean ready; static volatile Eviction.Position playerPosition; static final AtomicBoolean cleaning=new AtomicBoolean(); static final AtomicLong lastClean=new AtomicLong(),evictedBytes=new AtomicLong();
 static int ticks;
 static record Session(Path dir,Path world,String dimension,long generation){}
 static String hash(String v){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(v.getBytes(java.nio.charset.StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}}
 static void report(){System.out.println("[PI Terrain Restore V82.1] sodium="+sodium.get()+" dh="+dh.get()+" unique="+written.get()+" duplicates="+duplicates.get()+" archiveBytes="+archiveBytes.get()+" bufferedBytes="+(BUFFER_BUDGET-permits.availablePermits())+" backpressure="+pressure.get()+" evictedBytes="+evictedBytes.get()+" errors="+errors.get());}
 public void onInitializeClient(){
  DuoEncounter.init();
  StrangerPhone.init();
  game=FabricLoader.getInstance().getGameDir().toAbsolutePath().normalize();root=game.resolve("pi-tr2");
  try{Files.createDirectories(root);if(Files.isSymbolicLink(root))throw new IOException("symlink cache root");try(var stream=Files.walk(root)){archiveBytes.set(stream.filter(p->Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)&&p.toString().endsWith(".mesh.gz")).mapToLong(p->{try{return Files.size(p);}catch(IOException e){return 0;}}).sum());}ready=true;}catch(Exception e){System.err.println("[PI Terrain Restore V82.1] archive init failed: "+e);}
  WorldPeers.init();Predictive.init(game,root); ClientWorldEvents.AFTER_CLIENT_WORLD_CHANGE.register((c,w)->{ if(w==null){WorldHome.reset();Predictive.resetForExit();PreparedWorld.reset();}
   active=null; activate(c,w);
  });
  ClientTickEvents.END_CLIENT_TICK.register(c->{ EntryPriority.tick(c); PreparedWorld.tick(c); StartupWorld.tick(c); ArchiveControl.tick(); Transitions.tick(c); MenuMotion.tick(c); FirstRunTour.tick(c); ProfileMorph.tick(c); DiscordProfile.tick(c);WorldPeers.tick(c);SocialExtras.tick(c);NotificationStack.tick();ProfileAchievements.tick(c);NativeAchievements.tick(c);
   if(c.field_1687==null||!c.method_1496()){active=null;playerPosition=null;return;}
   if(active==null)activate(c,c.field_1687); if(active!=null&&c.field_1724!=null){Predictive.playerReady();playerPosition=new Eviction.Position(active.dir(),active.dimension(),(int)Math.floor(c.field_1724.method_23317()),(int)Math.floor(c.field_1724.method_23321())); if(archiveBytes.get()>=Eviction.HIGH)requestClean();}
   if(++ticks%200==0&&active!=null&&c.field_1724!=null){Session s=active;String pos=s.dimension()+"\n"+(int)Math.floor(c.field_1724.method_23317())+"\n"+(int)Math.floor(c.field_1724.method_23321());try{Files.writeString(s.dir().resolve("position.txt"),pos);}catch(IOException ignored){}report();}
  });
  ClientLifecycleEvents.CLIENT_STOPPING.register(c->{NotificationStack.clear();DirectMessages.clear();ProfileAchievements.flush();SocialExtras.close();StartupGlass.finish(c);Transitions.stopping(c);LiquidGlass.close();DiscordPresence.stop();WorldHome.reset();EntryPriority.stop();PreparedWorld.reset();active=null;pending=null;Predictive.worker.shutdownNow();io.shutdown();try{if(!io.awaitTermination(15,TimeUnit.SECONDS))System.out.println("[PI Terrain Restore V82.1] writer drain timed out");}catch(InterruptedException e){Thread.currentThread().interrupt();}report();});
  System.out.println("[PI Terrain Restore V82.1] Persistent archive + native datapack preparation + predictive read-ahead; no mesh replay.");
 }
 static void activate(net.minecraft.class_310 c,net.minecraft.class_638 w){
  if(!ready||StartupWorld.pinned()==null||ArchiveControl.clearing()||w==null||!c.method_1496()||c.method_1576()==null){active=null;return;}
  try{
   Path actual=c.method_1576().method_27050(net.minecraft.class_5218.field_24188).toAbsolutePath().normalize();
   if(!game.resolve("saves").equals(actual.getParent())||!Files.isDirectory(actual,LinkOption.NOFOLLOW_LINKS)){active=null;return;}
   String worldHash=hash(actual.getFileName().toString());Path dir=root.resolve(worldHash);Files.createDirectories(dir);
   if(Files.isSymbolicLink(dir)||!dir.toRealPath().startsWith(root.toRealPath()))return;
   Session s=new Session(dir,actual,w.method_27983().method_29177().toString(),epoch);
   boolean changed;
   synchronized(Restore.class){changed=!dir.equals(retainedDir);retainedDir=dir;active=s;}
   if(changed)prewarm.execute(()->{ Predictive.remember(actual);
    try{
     long removed=Retention.prune(root,worldHash,false,()->dir.equals(retainedDir),Restore.class,n->archiveBytes.addAndGet(-n));
     removed+=Retention.prune(game.resolve("pi-terrainrestore-v1"),worldHash,true,()->dir.equals(retainedDir),Restore.class,n->{});
     System.out.println("[PI Terrain Restore V82.1] confirmed world="+worldHash.substring(0,12)+"; previous-world cache bytes removed="+removed);
    }catch(Exception e){System.err.println("[PI Terrain Restore V82.1] old cache cleanup: "+e);}
   });
  }catch(Exception e){active=null;System.err.println("[PI Terrain Restore V82.1] activate: "+e);}
 }

 public static void begin(String name){
  if(StartupWorld.pinned()==null||ArchiveControl.clearing())return; EntryPriority.start();PreparedWorld.arm(name);active=null;pending=null;if(!ready)return;
  try{
   Path world=game.resolve("saves").resolve(name).normalize();
   if(!world.getParent().equals(game.resolve("saves"))||!Files.isDirectory(world,LinkOption.NOFOLLOW_LINKS))return;
   Path dir=root.resolve(hash(name));Files.createDirectories(dir);if(Files.isSymbolicLink(dir))return;
   Session s=new Session(dir,world,"unknown",epoch);pending=s;Predictive.play(name);
  }catch(Exception e){System.err.println("[PI Terrain Restore V82.1] begin: "+e);}
 }
 static void warm(Session s){
  long start=System.nanoTime(),read=0;
  try{
   Path location=s.dir().resolve("position.txt");if(!Files.isRegularFile(location,LinkOption.NOFOLLOW_LINKS)){System.out.println("[PI Terrain Restore V82.1] no prior position; read-ahead skipped");return;}
   List<String> info=Files.readAllLines(location);if(info.size()!=3)return;
   Path dim=s.world();if(info.get(0).equals("minecraft:the_nether"))dim=dim.resolve("DIM-1");else if(info.get(0).equals("minecraft:the_end"))dim=dim.resolve("DIM1");else if(!info.get(0).equals("minecraft:overworld"))return;
   int rx=Math.floorDiv(Integer.parseInt(info.get(1)),512),rz=Math.floorDiv(Integer.parseInt(info.get(2)),512);
   List<Path> list=new ArrayList<>();Path region=dim.resolve("region");for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++)list.add(region.resolve("r."+(rx+dx)+"."+(rz+dz)+".mca"));
   list.sort(Comparator.comparingInt(p->p.getFileName().toString().equals("r."+rx+"."+rz+".mca")?0:1));
   list.add(1,dim.resolve("data").resolve("DistantHorizons.sqlite"));byte[] buf=new byte[65536];
   for(Path f:list){if(pending!=s||read>=96L<<20)break;if(!Files.isRegularFile(f,LinkOption.NOFOLLOW_LINKS))continue;long cap=f.getFileName().toString().endsWith(".sqlite")?48L<<20:16L<<20,local=0;try(InputStream in=Files.newInputStream(f,LinkOption.NOFOLLOW_LINKS)){while(local<cap&&read<(96L<<20)&&pending==s){int n=in.read(buf,0,(int)Math.min(buf.length,Math.min(cap-local,(96L<<20)-read)));if(n<0)break;local+=n;read+=n;}}catch(IOException ignored){}}
   System.out.println("[PI Terrain Restore V82.1] world region/DH read-ahead bytes="+read+" ms="+((System.nanoTime()-start)/1000000));
  }catch(Exception e){System.err.println("[PI Terrain Restore V82.1] read-ahead: "+e);}
 }
 static void requestClean(){
  Eviction.Position pos=playerPosition;if(pos==null||!pos.dir().equals(retainedDir)||archiveBytes.get()<Eviction.HIGH)return;
  long now=System.currentTimeMillis(),last=lastClean.get();if(now-last<30000||!lastClean.compareAndSet(last,now)||!cleaning.compareAndSet(false,true))return;
  try{prewarm.execute(()->{try{
   // Scan without blocking writers; serialize each deletion with archive commits.
    long removed=Eviction.prune(root,pos,Math.max(0,archiveBytes.get()-Eviction.LOW),()->pos.dir().equals(retainedDir)&&playerPosition!=null&&playerPosition.dir().equals(pos.dir())&&playerPosition.dim().equals(pos.dim())&&Math.max(Math.abs((long)playerPosition.x()-pos.x()),Math.abs((long)playerPosition.z()-pos.z()))<=32,Restore.class,n->{archiveBytes.addAndGet(-n);evictedBytes.addAndGet(n);});
    System.out.println("[PI Terrain Restore V82.1] cache cleanup bytes="+removed+" remaining="+archiveBytes.get());
  }catch(Exception e){System.err.println("[PI Terrain Restore V82.1] cache cleanup: "+e);}finally{cleaning.set(false);}});}catch(RejectedExecutionException e){cleaning.set(false);}
 }
 static void write(Session s,String engine,String key,List<Part> parts,long size){
  if(s.generation()!=epoch||ArchiveControl.clearing())return; long reservation=size+4096;Path tmp=null;
  try{
   if(archiveBytes.get()+reserved.addAndGet(reservation)>LIMIT||Files.getFileStore(s.dir()).getUsableSpace()<MIN_FREE){errors.incrementAndGet();return;}
   MessageDigest md=MessageDigest.getInstance("SHA-256");
   try(DataOutputStream hashOut=new DataOutputStream(new DigestOutputStream(OutputStream.nullOutputStream(),md))){serialize(hashOut,engine,s.dimension()+"|"+key,parts);}
   String h=HexFormat.of().formatHex(md.digest());Path dest=s.dir().resolve(engine+"-"+h+".mesh.gz");
   if(Files.isRegularFile(dest,LinkOption.NOFOLLOW_LINKS)){synchronized(Restore.class){if(s.generation()==epoch&&s.dir().equals(retainedDir))Eviction.touch(dest);}duplicates.incrementAndGet();return;}
   tmp=Files.createTempFile(s.dir(),"pi-", ".tmp");
   try(DataOutputStream out=new DataOutputStream(new GZIPOutputStream(Files.newOutputStream(tmp),65536){{def.setLevel(Deflater.BEST_SPEED);}})){serialize(out,engine,s.dimension()+"|"+key,parts);}
   synchronized(Restore.class){if(s.generation()!=epoch||ArchiveControl.clearing()||!s.dir().equals(retainedDir))return;if(Files.exists(dest,LinkOption.NOFOLLOW_LINKS)){duplicates.incrementAndGet();}else{long n=Files.size(tmp);Files.move(tmp,dest,StandardCopyOption.ATOMIC_MOVE);archiveBytes.addAndGet(n);written.incrementAndGet();if(engine.equals("sodium"))sodium.incrementAndGet();else dh.incrementAndGet();}}
  }catch(Exception e){long n=errors.incrementAndGet();if(n<=5)System.err.println("[PI Terrain Restore V82.1] archive write: "+e);}
  finally{reserved.addAndGet(-reservation);if(tmp!=null)try{Files.deleteIfExists(tmp);}catch(IOException ignored){}}
 }
 static void serialize(DataOutputStream out,String engine,String key,List<Part> parts)throws IOException{
  out.writeInt(0x50495431);out.writeUTF(engine);out.writeUTF(key);out.writeInt(parts.size());byte[] buf=new byte[65536];
  for(Part p:parts){out.writeUTF(p.name());out.writeInt(p.segments().length);for(int v:p.segments())out.writeInt(v);ByteBuffer b=p.bytes().duplicate();out.writeInt(b.remaining());while(b.hasRemaining()){int n=Math.min(b.remaining(),buf.length);b.get(buf,0,n);out.write(buf,0,n);}}
 }
 public static void capture(String engine,String key,List<Part> parts){
  Session s=active;if(s==null||s.generation()!=epoch||ArchiveControl.clearing()||parts.isEmpty())return;
  long size=0;for(Part p:parts)size+=p.bytes().remaining();if(size==0)return;
  if(size>BUFFER_BUDGET){pressure.incrementAndGet();write(s,engine,key,parts,size);return;}
  int bytes=(int)size;
  if(!permits.tryAcquire(bytes)){pressure.incrementAndGet();try{permits.acquire(bytes);}catch(InterruptedException e){Thread.currentThread().interrupt();errors.incrementAndGet();return;}}
  try{
   List<Part> copy=new ArrayList<>();for(Part p:parts){ByteBuffer b=p.bytes().duplicate();byte[] raw=new byte[b.remaining()];b.get(raw);copy.add(new Part(p.name(),p.segments().clone(),ByteBuffer.wrap(raw)));}
   final long total=size;
   if(io.isShutdown()){permits.release(bytes);return;}
   io.execute(()->{try{write(s,engine,key,copy,total);}finally{permits.release(bytes);}});
  }catch(Exception e){permits.release(bytes);errors.incrementAndGet();}
 }
}