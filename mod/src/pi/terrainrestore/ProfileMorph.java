package pi.terrainrestore;
import net.minecraft.*;
/** Shared-element transition between the real profile and the native Discord Options widget. */
public final class ProfileMorph {
 private static final long FULL=500_000_000L;
 private static class_437 source,destination;
 private static long start,duration;
 private static double from,to,homeScale=1;
 private static boolean active,dockedOrigin;
 private static boolean title(class_437 s){return s instanceof class_442;}
 private static boolean options(class_437 s){return s instanceof class_429;}
 private static double clamp(double t){return Math.max(0,Math.min(1,t));}
 private static double smooth(double t){t=clamp(t);return t*t*(3-2*t);}
 private static double mix(double a,double b,double t){return a+(b-a)*t;}
 private static double progress(long now){return active?mix(from,to,smooth((now-start)/(double)duration)):to;}
 private static int mixColor(int a,int b,double t){
  int result=0;
  for(int shift=0;shift<=24;shift+=8)result|=((int)Math.round(mix((a>>>shift)&255,(b>>>shift)&255,t)))<<shift;
  return result;
 }
 public static void begin(class_310 c,class_437 a,class_437 b){
  if(!(title(a)&&options(b)||options(a)&&title(b))||DiscordProfile.profile()==null){cancel();return;}
  if(DiscordOptionsButton.widthFor(a.field_22789)<64){cancel();return;}
  if(active&&source==a&&destination==b)return;
  long now=System.nanoTime();double next=options(b)?1:0;
  double prior=active?progress(now):options(a)?1:0;
  homeScale=title(a)?ProfileMotion.currentScale():1;dockedOrigin=ProfileIsland.docked();
  source=a;destination=b;from=prior;to=next;start=now;
  duration=Math.max(160_000_000L,(long)(FULL*Math.abs(to-from)));active=true;
  System.out.println("[PI Profile Morph] "+(to==1?"profile -> Discord option":"Discord option -> profile")+"; docked="+dockedOrigin);
 }
 public static boolean suppress(class_437 s){return active&&options(s)&&(s==source||s==destination);}
 public static void cancel(){active=false;source=null;destination=null;}
 public static void tick(class_310 c){
  if(!active)return;
  class_437 current=c.field_1755;
  if(DiscordProfile.profile()==null||(current!=source&&current!=destination)){cancel();return;}
  if(current==destination&&System.nanoTime()-start>=duration&&!MenuMotion.blocked(c)){
   if(title(current))ProfileMotion.setHome();
   cancel();System.out.println("[PI Profile Morph] settled");
  }
 }
 public static boolean draw(class_310 c,class_437 s,class_332 ctx){
  if(!active||(s!=source&&s!=destination)||DiscordProfile.profile()==null)return false;
  int sw=ctx.method_51421(),sh=ctx.method_51443();
  int bw=DiscordOptionsButton.widthFor(sw);int space=sw/2-158;
  if(bw<64)return false;
  double q=progress(System.nanoTime());
  double cap=Math.min(1,Math.max(44,space)/(double)ProfileMotion.WIDTH);
  double hs=cap*homeScale;
  int homeW=Math.max(42,(int)Math.round(ProfileMotion.WIDTH*hs));
  int homeH=Math.max(32,(int)Math.round(46*hs));
  int peek=Math.max(22,(int)Math.round(ProfileIsland.PEEK*homeScale));
  int originX=dockedOrigin?peek-homeW:8;
  int x=(int)Math.round(mix(originX,8,q));
  int y=(int)Math.round(mix(8,sh-26,q));
  int w=Math.max(1,(int)Math.round(mix(homeW,bw,q)));
  int h=Math.max(1,(int)Math.round(mix(homeH,20,q)));
  int radius=Math.max(1,(int)Math.round(mix(10,5,q)));
  if(!LiquidGlass.draw(ctx,x,y,w,h,radius,-10000,-10000,0))DiscordGlass.draw(ctx,x,y,w,h,radius,0);
  // Keep the shared glass surface all the way to the themed Discord Options button.
  float oldAlpha=(float)(1-smooth(q/.60));
  float newAlpha=(float)smooth((q-.38)/.62);
  if(dockedOrigin&&oldAlpha>.02f){
   int size=Math.max(8,(int)Math.round(mix(20*homeScale,12,q)));
   int ax=x+w-(int)Math.round(mix(peek/2.0,w/2.0,q))-size/2;
   DiscordProfile.dockAvatar(ctx,c.field_1772,ax,y+(h-size)/2,size,oldAlpha);
  }else if(oldAlpha>.02f){
   var m=ctx.method_51448();ctx.method_51452();m.method_22903();
   try{
    m.method_46416(x,y,0);
    m.method_22905(w/(float)ProfileMotion.WIDTH,h/46f,1);
    DiscordProfile.drawContents(ctx,c.field_1772,0,0,ProfileMotion.WIDTH,oldAlpha);
    ctx.method_51452();
   }finally{m.method_22909();}
  }
  if(newAlpha>.02f)DiscordOptionsButton.wordmark(ctx,x,y,w,h,newAlpha);
  return true;
 }
}
