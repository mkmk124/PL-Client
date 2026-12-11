package pi.terrainrestore;
import net.minecraft.*;
import com.mojang.blaze3d.systems.RenderSystem;
public final class Transitions {
 private static final class_2960 MOJANG=class_2960.method_60656("textures/gui/title/mojangstudios.png");
 private static class_2960 image;
 private static int imageW,imageH;
 private static boolean leaving,attemptedCapture;
 private static class_437 libraryCapture;
 private static boolean preparingLogged,creating;
 
 private static long firstTitle, quitRequestedAt; private static boolean quitPending,quitAllowed,quitVisual;
 public static boolean progress(class_437 s){return s instanceof class_424||s instanceof class_3928||s instanceof class_405||s instanceof class_434||s instanceof class_435;}
 public static boolean startup(class_310 c,class_437 s){return StartupWorld.cover(c)&&(s instanceof class_442||progress(s));}
 public static void splash(class_332 ctx,class_310 c){StartupGlass.draw(ctx,c,false,1,-1);}
 public static void newHome(class_310 c){release(c);attemptedCapture=false;}
 public static void capture(class_310 c,class_332 ctx){
  boolean freshQuit=quitPending&&!quitAllowed&&WorldHome.retained(c)&&c.field_1755 instanceof class_442;
  if(freshQuit&&System.nanoTime()-quitRequestedAt<2_000_000_000L)return;
  if(freshQuit)attemptedCapture=false;
    if(leaving||!WorldHome.retained(c))return;
  boolean library=c.field_1755 instanceof class_526&&libraryCapture!=c.field_1755;
  if(!library&&(attemptedCapture||!(c.field_1755 instanceof class_442)))return;
  if(library)libraryCapture=c.field_1755;else attemptedCapture=true;
  class_1011 raw=null;boolean captured=false;
  try{
   ctx.method_51452();
   raw=class_318.method_1663(c.method_1522());imageW=raw.method_4307();imageH=raw.method_4323();
   if(imageW<1||imageH<1||((long)imageW*imageH)>16777216L)return;
   if(!library)StartupGlass.save(c,raw);
   class_1043 texture=new class_1043(raw);raw=null;
   try{var next=c.method_1531().method_4617("pi_world_transition",texture);if(image!=null)c.method_1531().method_4615(image);image=next;}catch(Exception e){texture.close();throw e;}
   captured=true;System.out.println("[PI Transition] captured temporary world backdrop "+imageW+"x"+imageH);
  }catch(Exception e){System.err.println("[PI Transition] capture skipped: "+e);}
  finally{if(raw!=null)raw.close();if(quitPending&&captured){beginExit(c);quitAllowed=true;}}
 }
 public static void beginExit(class_310 c){if(image!=null&&WorldHome.retained(c)){leaving=true;firstTitle=0;System.out.println("[PI Transition] holding world snapshot during save/unload");}}
 public static boolean preview(class_332 ctx,int x,int y,int w,int h){
  if(image==null||imageW<1||imageH<1||w<1||h<1)return false;
  float aspect=w/(float)h;
  int cw=Math.min(imageW,Math.max(1,(int)(imageH*aspect))),ch=Math.min(imageH,Math.max(1,(int)(imageW/aspect)));
  ctx.method_51452();ctx.method_51422(1,1,1,1);
  ctx.method_25293(image,x,y,w,h,(imageW-cw)/2f,(imageH-ch)/2f,cw,ch,imageW,imageH);
  ctx.method_51452();return true;
 }
 public static boolean background(class_332 ctx,class_310 c){
  if(!leaving||image==null)return false;
  int w=ctx.method_51421(),h=ctx.method_51443();
  ctx.method_51452();ctx.method_51422(1,1,1,1);
  ctx.method_25293(image,0,0,w,h,0f,0f,imageW,imageH,imageW,imageH);
  ctx.method_25294(0,0,w,h,0x35000000);ctx.method_51452();return true;
 }
 public static void beginCreationCommit(class_310 c){creating=true;beginExit(c);}
 public static boolean creationLoadingBackdrop(class_332 ctx,class_310 c,class_437 s){
  if(!progress(s))return false;
  if(background(ctx,c))return true;
  drawCreationLandscape(ctx);
  return true;
 }
 private static void drawCreationLandscape(class_332 ctx){
  MenuMotion.fixedBegin(ctx);
  try{
   MenuLandscape.draw(ctx,1);
   ctx.method_25294(0,0,ctx.method_51421(),ctx.method_51443(),0x35000000);
  }finally{MenuMotion.fixedEnd(ctx);}
 }
 public static boolean creating(){return creating;}
 public static void generationCard(class_332 ctx,int completed){
  var font=class_310.method_1551().field_1772;
  int sw=ctx.method_51421(),sh=ctx.method_51443(),w=Math.min(244,sw-12),h=64;
  int x=(sw-w)/2,y=(sh-h)/2,pct=Math.clamp(completed,0,100);
  if(!KirriTheme.surface(ctx,x,y,w,h,12,0))DiscordGlass.draw(ctx,x,y,w,h,12,0);
  ctx.method_25300(font,"Preparing spawn area",sw/2,y+12,0xffffffff);
  ctx.method_27534(font,class_2561.method_43469("loading.progress",pct),sw/2,y+28,0xffd0e0df);
  int bx=x+17,bw=w-34,by=y+h-14,filled=bw*pct/100;
  DiscordProfile.rounded(ctx,bx,by,bw,5,2,0x55474f54);
  if(filled>0)DiscordProfile.rounded(ctx,bx,by,filled,5,Math.min(2,filled/2),0xffb6d7cf);
 }
 public static boolean creationBackdrop(class_332 ctx,class_310 c){
  if(image==null||!WorldHome.retained(c))return false;
  MenuMotion.fixedBegin(ctx);
  try{
   if(!preview(ctx,0,0,ctx.method_51421(),ctx.method_51443()))return false;
   ctx.method_25294(0,0,ctx.method_51421(),ctx.method_51443(),0x65000000);return true;
  }finally{MenuMotion.fixedEnd(ctx);}
 }
 public static boolean preparingCreation(class_332 ctx,class_310 c,class_437 s){
  if(!(s instanceof class_424)||!s.method_25440().equals(class_2561.method_43471("createWorld.preparing")))return false;
  int sw=ctx.method_51421(),sh=ctx.method_51443();
  if(!creationBackdrop(ctx,c))drawCreationLandscape(ctx);
  int w=Math.min(244,sw-12),h=72,x=(sw-w)/2,y=(sh-h)/2;
  if(!KirriTheme.surface(ctx,x,y,w,h,12,0))DiscordGlass.draw(ctx,x,y,w,h,12,0);
  ctx.method_25300(c.field_1772,s.method_25440().getString(),sw/2,y+13,0xFFFFFFFF);
  ctx.method_25300(c.field_1772,"Setting up world options",sw/2,y+28,0xFFCED0D2);
  int bx=x+17,bw=w-34,by=y+51;
  DiscordProfile.rounded(ctx,bx,by,bw,5,2,0x55474F54);
  double q=(System.nanoTime()%1_400_000_000L)/1_400_000_000.0;
  int seg=Math.max(4,bw/4),dx=(int)((bw-seg)*(.5-.5*Math.cos(q*2*Math.PI)));
  DiscordProfile.rounded(ctx,bx+dx,by,seg,5,2,0xCCB6D7CF);
  if(!preparingLogged){preparingLogged=true;System.out.println("[PI Create World] glass preparation screen rendered");}
  return true;
 }
 public static boolean saveScreen(class_332 ctx,class_310 c,class_437 s){
  if(creating||!progress(s)||!background(ctx,c))return false;
  ctx.method_25300(c.field_1772,"Saving world...",ctx.method_51421()/2,ctx.method_51443()/2,0xFFFFFF);return true;
 }
 public static boolean quitVisual(){return quitVisual;}
 public static void stopping(class_310 c){
  // The texture manager itself owns the last release after forced disconnect frames.
  if(quitVisual){System.out.println("[PI Transition] holding shutdown image until texture manager close");return;}
  if(image!=null&&WorldHome.retained(c)){quitVisual=true;leaving=true;System.out.println("[PI Transition] holding shutdown image for window close");return;}
  release(c);
 }
 // The outgoing menu has finished. Never redraw it while the fresh capture and native shutdown are pending.
 public static boolean quitBackdrop(class_332 ctx,class_310 c,class_437 s){
  if(!quitVisual||(!(s instanceof class_442)&&!progress(s)))return false;
  if(quitPending&&!quitAllowed&&WorldHome.retained(c)){ctx.method_51452();return true;}
  if(image!=null){
   preview(ctx,0,0,ctx.method_51421(),ctx.method_51443());
   ctx.method_25294(0,0,ctx.method_51421(),ctx.method_51443(),0x35000000);
  }else if(c.field_1687!=null&&WorldHome.retained(c)){
   ctx.method_25294(0,0,ctx.method_51421(),ctx.method_51443(),0x36000000);
  }else{
   ctx.method_25294(0,0,ctx.method_51421(),ctx.method_51443(),0xFF000000);
  }
  ctx.method_51452();return true;
 }
 public static boolean requestQuit(class_310 c){
  if(!WorldHome.retained(c)||!(c.field_1755 instanceof class_442)||quitAllowed){beginExit(c);return false;}
  if(!quitPending&&MenuMotion.defer(c,()->c.method_1592(),false))return true;
  if(!quitPending){quitPending=true;quitVisual=true;quitRequestedAt=System.nanoTime();System.out.println("[PI Transition] quit animation complete; title hidden until shutdown");}return true;
 }
 public static void tick(class_310 c){
  if(quitPending&&(quitAllowed||System.nanoTime()-quitRequestedAt>4_000_000_000L)){quitPending=false;quitAllowed=true;beginExit(c);c.method_1592();return;}
  if(quitVisual)return;
  if(c.field_1755==null&&c.field_1687!=null){
   if(image!=null||creating||leaving){release(c);System.out.println("[PI Transition] loading capture released; live gameplay");}
   if(c.method_18506()==null&&!StartupWorld.starting()&&!StartupWorld.cover(c))StartupGlass.finish(c);
   return;
  }
  if(creating){
   if(c.field_1755!=null&&!progress(c.field_1755)&&!(c.field_1755 instanceof class_525)&&!(c.field_1755 instanceof class_410))release(c);
   return;
  }
  if(quitVisual||!leaving)return;
  if(c.field_1755 instanceof class_442&&!WorldHome.retained(c)){
   long now=System.nanoTime();if(firstTitle==0)firstTitle=now;
   else if(now-firstTitle>700_000_000L)release(c);
  }else if(c.field_1755!=null&&!progress(c.field_1755)&&!WorldHome.retained(c))release(c);
 }
 public static void release(class_310 c){
  if(image!=null){try{c.method_1531().method_4615(image);}catch(Exception ignored){}image=null;}
  leaving=false;creating=false;firstTitle=0;libraryCapture=null;preparingLogged=false;
 }
}
