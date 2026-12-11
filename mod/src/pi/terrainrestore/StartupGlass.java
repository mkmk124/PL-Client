package pi.terrainrestore;
import net.minecraft.*;
import java.nio.file.*;
import java.io.*;
import java.nio.ByteBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
/** One startup visual across resource reload and preferred-world loading.
 * Only our own single local preview is persisted. Never stores game state. */
public final class StartupGlass {
 private static final String FILE="startup-preview.bin";
 private static final int MAGIC=0x50494731, MAX=8*1024*1024;
 private static class_2960 image;
 private static int iw,ih;
 private static boolean tried,shown,finished,lastResources; private static float lastProgress;
 private static long fadeAt;
 private static Path file(){return Predictive.root==null?null:Predictive.root.resolve(FILE);}
 public static void save(class_310 c,class_1011 raw){
  String folder=StartupWorld.currentFolder(c);
  Path dest=file();
  if(dest==null||!WorldHome.retained(c)||!StartupWorld.preferred(folder))return;
  Path tmp=null;
  try{
   double scale=Math.min(1,Math.min(1440.0/raw.method_4307(),810.0/raw.method_4323()));
   int w=Math.max(1,(int)(raw.method_4307()*scale)),h=Math.max(1,(int)(raw.method_4323()*scale));
   byte[] png;
   try(var small=new class_1011(raw.method_4318(),w,h,false)){
    raw.method_4300(0,0,raw.method_4307(),raw.method_4323(),small);
    png=small.method_24036();
   }
   if(png.length>MAX)return;
   tmp=Files.createTempFile(dest.getParent(),"startup-preview-",".tmp");
   try(var out=new DataOutputStream(Files.newOutputStream(tmp))){out.writeInt(MAGIC);out.writeUTF(folder);out.writeInt(png.length);out.write(png);}
   try{Files.move(tmp,dest,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
   catch(AtomicMoveNotSupportedException e){Files.move(tmp,dest,StandardCopyOption.REPLACE_EXISTING);}
   System.out.println("[PI Startup Glass] saved local preferred-world preview "+w+"x"+h);
  }catch(Exception e){System.err.println("[PI Startup Glass] preview save skipped: "+e.getClass().getSimpleName());}
  finally{if(tmp!=null)try{Files.deleteIfExists(tmp);}catch(IOException ignored){}}
 }
 public static void clearDisk(){Path p=file();if(p!=null)try{Files.deleteIfExists(p);}catch(IOException ignored){}}
 private static void load(class_310 c){
  if(tried||finished||file()==null)return;
  tried=true;
  StartupWorld.cover(c);
  String preferred=StartupWorld.pinned();
  Path p=file();
  if(preferred==null||class_437.method_25442())return;
  try{
   if(!Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)||Files.size(p)>MAX+2048)return;
   byte[] png;
   try(var in=new DataInputStream(Files.newInputStream(p))){
    if(in.readInt()!=MAGIC||!preferred.equals(in.readUTF()))return;
    int n=in.readInt();if(n<32||n>MAX)return;
    png=in.readNBytes(n);if(png.length!=n)return;
   }
   ByteBuffer header=ByteBuffer.wrap(png);
   if(header.getLong(0)!=0x89504E470D0A1A0AL)return;
   int w=header.getInt(16),h=header.getInt(20);
   if(w<1||w>1440||h<1||h>810)return;
   // The byte[] overload copies the entire PNG onto LWJGL's small MemoryStack.
   // Use a bounded native heap buffer instead; free it immediately after decode.
   class_1011 raw;
   ByteBuffer encoded=org.lwjgl.system.MemoryUtil.memAlloc(png.length);
   try{encoded.put(png).flip();raw=class_1011.method_4324(encoded);}
   finally{org.lwjgl.system.MemoryUtil.memFree(encoded);}
   if(raw.method_4307()!=w||raw.method_4323()!=h){raw.close();return;}
   // A tiny separable Gaussian on the saved preview, once per startup.
   // Preserve the original preview on disk; never blur the actual world.
   try{soften(raw,w,h);}catch(RuntimeException|OutOfMemoryError e){System.err.println("[PI Startup Glass] soft blur skipped");}
   var tex=new class_1043(raw);
   try{image=c.method_1531().method_4617("pi_startup_preview",tex);iw=w;ih=h;}
   catch(Exception|OutOfMemoryError e){tex.close();throw e;}
   System.out.println("[PI Startup Glass] restored local startup preview");
  }catch(Exception|OutOfMemoryError e){System.err.println("[PI Startup Glass] preview unavailable: "+e.getClass().getSimpleName());}
 }
 private static int weighted(int a,int b,int c,int d,int e){
  int result=0xFF000000;
  for(int shift=0;shift<24;shift+=8){
   int v=((a>>>shift&255)+4*(b>>>shift&255)+6*(c>>>shift&255)+4*(d>>>shift&255)+(e>>>shift&255)+8)/16;
   result|=v<<shift;
  }
  return result;
 }
 private static void soften(class_1011 raw,int w,int h){
  int[] src=new int[w*h],tmp=new int[w*h];
  for(int y=0;y<h;y++)for(int x=0;x<w;x++)src[y*w+x]=raw.method_4315(x,y);
  for(int y=0;y<h;y++)for(int x=0;x<w;x++){
   int i=y*w;tmp[i+x]=weighted(src[i+Math.max(0,x-2)],src[i+Math.max(0,x-1)],src[i+x],src[i+Math.min(w-1,x+1)],src[i+Math.min(w-1,x+2)]);
  }
  for(int y=0;y<h;y++)for(int x=0;x<w;x++)
   raw.method_4305(x,y,weighted(tmp[Math.max(0,y-2)*w+x],tmp[Math.max(0,y-1)*w+x],tmp[y*w+x],tmp[Math.min(h-1,y+1)*w+x],tmp[Math.min(h-1,y+2)*w+x]));
 }
 public static boolean finished(){return finished;}
 public static boolean pending(){return shown&&!finished;}
 public static int clearColor(class_310 c){return Boolean.TRUE.equals(c.field_1690.method_41772().method_41753())?0xFF080808:0xFF242A30;}
 public static void titleBackdrop(class_332 ctx,class_310 c){
  load(c);background(ctx,ctx.method_51421(),ctx.method_51443(),1,Boolean.TRUE.equals(c.field_1690.method_41772().method_41753()));
 }
 private static int a(int color,float alpha){return DiscordProfile.alpha(color,alpha);}
 private static void round(class_332 ctx,int x,int y,int w,int h,int radius,int color,float opacity){
  DiscordProfile.rounded(ctx,x,y,w,h,radius,a(color,opacity));
 }
 private static void background(class_332 ctx,int w,int h,float alpha,boolean mono){
  ctx.method_25294(0,0,w,h,a(mono?0xFF080808:0xFF242A30,alpha));ctx.method_51452();
  if(image==null&&!mono){MenuLandscape.draw(ctx,alpha);return;}
  if(image!=null&&!mono){
   float aspect=w/(float)h;
   int cw=Math.min(iw,Math.max(1,(int)(ih*aspect))),ch=Math.min(ih,Math.max(1,(int)(iw/aspect)));
   ctx.method_51452();ctx.method_51422(1,1,1,alpha);
   try{ctx.method_25293(image,0,0,w,h,(iw-cw)/2f,(ih-ch)/2f,cw,ch,iw,ih);ctx.method_51452();}
   finally{ctx.method_51422(1,1,1,1);}
   ctx.method_25294(0,0,w,h,a(0x3020272B,alpha));
  }
 }
 public static void draw(class_332 ctx,class_310 c,boolean resources,float alpha,float progress){
  if(finished||alpha<=.005f)return;
  load(c);shown=true;if(alpha>=.999f){lastResources=resources;lastProgress=progress;}
  int sw=ctx.method_51421(),sh=ctx.method_51443();
  boolean mono=Boolean.TRUE.equals(c.field_1690.method_41772().method_41753());
  if(sw<60||sh<50)return;
  // Match Minecraft 1.21.1 native splash proportions and positioning.
  double logoH=Math.min(sw*.75,sh)*.25;
  int half=Math.max(1,(int)(logoH*2));
  ctx.method_51452();
  RenderSystem.disableDepthTest();RenderSystem.depthMask(false);RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
  try{
   background(ctx,sw,sh,alpha,mono);
   MenuLandscape.mark(ctx,alpha);
   int bx=sw/2-half,bw=half*2,by=(int)(sh*.8325)-5;
   // Same lower-screen loading bar as the original Mojang composition.
   round(ctx,bx,by,bw,10,2,0xA0FFFFFF,alpha);
   round(ctx,bx+1,by+1,bw-2,8,2,0x60303A40,alpha);
   bx+=3;bw-=6;by+=3;
   if(c.field_1772!=null&&!resources)ctx.method_25300(c.field_1772,"Preparing preferred world",sw/2,by-16,a(0xFFFFFFFF,alpha));
   if(resources&&progress>=0){
    int fill=Math.max(1,Math.round(bw*Math.max(0,Math.min(1,progress))));
    round(ctx,bx,by,fill,4,1,0xFFFFFFFF,alpha);
   }else{
    double phase=(System.nanoTime()%1_400_000_000L)/1_400_000_000.0;
    int seg=Math.max(4,bw/4),dx=(int)((bw-seg)*(.5-.5*Math.cos(phase*2*Math.PI)));
    round(ctx,bx+dx,by,seg,4,1,0xFFFFFFFF,alpha);
   }
   ctx.method_51452();
   DeveloperIntro.draw(ctx,c,alpha);
  }finally{ctx.method_51422(1,1,1,1);RenderSystem.defaultBlendFunc();RenderSystem.disableBlend();RenderSystem.depthMask(true);RenderSystem.enableDepthTest();}
 }
 public static void pacedIntro(class_332 ctx,class_310 client,class_4011 reload) {
  // Resource application can monopolize the render thread for seconds. Keep the
  // short credit on the first splash, while the background reload workers run.
  if (!DeveloperIntro.needsPresentation()) return;
  var window=client.method_22683();
  var framebuffer=client.method_1522();
  var overlay=client.method_18506();
  var initialScreen=client.field_1755;
  while (DeveloperIntro.needsPresentation()) {
   int width=window.method_4489(),height=window.method_4506();
   var screen=client.field_1755;
   if (reload.method_18364().isCompletedExceptionally() || window.method_22093()
       || client.method_18506()!=overlay || (screen!=initialScreen && screen!=null && !(screen instanceof class_442) && !Transitions.progress(screen))
       || width<=0 || height<=0) {
    System.out.println("[PL Intro] yielded: reloadFailure="+reload.method_18364().isCompletedExceptionally()+", close="+window.method_22093()+", overlayChanged="+(client.method_18506()!=overlay)+", screenChanged="+(screen!=initialScreen)+", size="+width+"x"+height);
    DeveloperIntro.finish(client);
    return;
   }
   long frameStart=System.nanoTime();
   framebuffer.method_1240();
   try {
    framebuffer.method_1237(width,height);
    window.method_15998();
   } finally {framebuffer.method_1235(true);}
   long wait=8_333_333L-(System.nanoTime()-frameStart);
   if(wait>0) java.util.concurrent.locks.LockSupport.parkNanos(wait);
   // The window can maximize during the first event poll. Rebuild the GUI
   // projection for its new logical size before drawing another credit frame.
   RenderSystem.backupProjectionMatrix();
   try {
    var projection=new org.joml.Matrix4f().setOrtho(0,ctx.method_51421(),ctx.method_51443(),0,1000,21000);
    RenderSystem.setProjectionMatrix(projection,class_8251.field_43361);
    draw(ctx,client,true,1,reload.method_18229());
   } finally {RenderSystem.restoreProjectionMatrix();}
  }
 }
 public static void reveal(class_332 ctx,class_310 c,class_437 screen){
  if(!shown||finished||c.method_18506()!=null)return;
  if(StartupWorld.cover(c)){fadeAt=0;return;}
  if(!(screen instanceof class_442)){if(fadeAt!=0&&!Transitions.progress(screen))finish(c);return;}
  long now=System.nanoTime();
  if(fadeAt==0){fadeAt=now;System.out.println("[PI Startup Glass] revealing live title");}
  double t=Math.min(1,(now-fadeAt)/420_000_000.0);
  if(t>=1){finish(c);return;}
  draw(ctx,c,lastResources,(float)(1-t*t*(3-2*t)),lastProgress);
 }
 public static void finish(class_310 c){ DeveloperIntro.finish(c);
  if(image!=null){try{c.method_1531().method_4615(image);}catch(Exception ignored){}image=null;}
  finished=true;
 }
}
