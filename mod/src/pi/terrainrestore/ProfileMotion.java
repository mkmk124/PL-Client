package pi.terrainrestore;
import net.minecraft.*;
/** Screen-space profile overlay, independent of the menu's translation. */
public final class ProfileMotion {
 private static final double COMPACT=.76;
 private static final long DURATION=440_000_000L;
 public static final int WIDTH=136;
 private static double from=1,target=1;
 private static long start;
 private static boolean initialized;
 private static class_437 resumingTitle;
 private static final HoverSpring debugSpring=new HoverSpring();
 private static long debugFrame;
 private static boolean debugActive;
 private static class_638 debugWorld;
 private static void resetDebug(){debugSpring.reset();debugFrame=0;debugActive=false;}
 private static double debugPosition(class_310 c,long now){
  if(debugWorld!=c.field_1687){resetDebug();debugWorld=c.field_1687;}
  boolean active=c.field_1755==null&&c.method_53526().method_53536();
  if(active!=debugActive){debugActive=active;if(active)ProfileAchievements.award("debug");System.out.println("[PI Profile Motion] F3 centre="+active);}
  double dt=debugFrame==0?1.0/60:Math.max(.001,Math.min(.1,(now-debugFrame)/1e9));
  debugFrame=now;debugSpring.step(active?1:0,dt);
  return Math.max(0,Math.min(1.09,debugSpring.value));
 }
 public static double ease(double t){
  t=Math.max(0,Math.min(1,t));double q=t-1;
  return 1+1.55*q*q+2.55*q*q*q;
 }
 private static double scale(long now){
  if(!initialized||now-start>=DURATION)return target;
  return from+(target-from)*ease((now-start)/(double)DURATION);
 }
 private static void aim(double next,long now){
  if(!initialized){initialized=true;from=target=next;start=now-DURATION;return;}
  if(next==target)return;
  from=scale(now);target=next;start=now;
 }
 public static double currentScale(){return scale(System.nanoTime());}
 public static void setHome(){initialized=true;from=target=1;start=System.nanoTime()-DURATION;resumingTitle=null;}
 public static void resume(class_310 c){
  if(WorldHome.retained(c)){
   ProfileIsland.close();resumingTitle=c.field_1755 instanceof class_442?c.field_1755:null;aim(COMPACT,System.nanoTime());
   System.out.println("[PI Profile Motion] independent compact transition");
  }
 }
 public static void screen(class_310 c,class_437 screen,class_332 ctx,int mx,int my){
  if(!(screen instanceof class_433)){ProfileInertia.reset();resetDebug();}
  if(ProfileMorph.draw(c,screen,ctx))return; boolean home=screen instanceof class_442;
  boolean pause=screen instanceof class_433&&WorldHome.eligible(c);
  if(!home&&!pause){resumingTitle=null;return;}
  if(!home)resumingTitle=null;
  if(!home&&c.field_1690.field_1842)return;
  if(home&&resumingTitle!=screen)resumingTitle=null;
  if(home&&resumingTitle==null){long now=System.nanoTime();aim(1,now);ProfileIsland.render(c,screen,ctx,mx,my,scale(now));return;}
  ProfileIsland.close();render(c,ctx,COMPACT);
 }
 public static void hud(class_310 c,class_332 ctx){
  if(c.field_1755!=null||c.field_1690.field_1842){ProfileInertia.reset();if(c.field_1687==null)OxygenIsland.reset();return;}if(!WorldHome.eligible(c)){if(c.field_1687!=null&&!c.method_53526().method_53536())NotificationStack.draw(c,ctx,8,4,150,0);return;}
  resumingTitle=null;render(c,ctx,COMPACT);
 }
 private static boolean render(class_310 c,class_332 ctx,double destination){
  long now=System.nanoTime();aim(destination,now);
  if(DiscordProfile.profile()==null){OxygenIsland.reset();return false;}
  // Same width cap in menu and gameplay avoids a discontinuity on resume.
  int space=ctx.method_51421()/2-158;
  if(space<76&&destination==1)return false;
  float cap=(float)Math.min(1,Math.max(44,space)/(double)WIDTH);
  float s=(float)(scale(now)*cap);
  var m=ctx.method_51448();ctx.method_51452();m.method_22903();
  float airX=8,airY=8;int airW=104,airH=35;boolean airDocked=false,airCentered=false;
  try{
   boolean docked=ProfileIsland.docked();
   ProfileInertia.update(c,c.field_1755==null);
   double q=debugPosition(c,now),blend=Math.min(1,q);
   // Read the real debug HUD state rather than treating every F3 key press as a toggle.
   // Preserve the saved dock choice; F3 is only a temporary position override.
   int w=Math.max(42,Math.round(WIDTH*s)),h=Math.max(25,Math.round(46*s));
   int peek=Math.max(22,Math.round(ProfileIsland.PEEK*(float)scale(now)));
   float origin=docked?peek-w:8;
   float center=(ctx.method_51421()-WIDTH*s)/2f;
   float x=(float)(origin+(center-origin)*q);
   x=Math.min(ctx.method_51421()-w-2,x);
   float inertia=(float)(1-.75*blend);
   airX=x+ProfileInertia.x(docked)*inertia;airY=8+ProfileInertia.y()*inertia;airW=w;airH=h;airDocked=docked;airCentered=blend>.5;
   m.method_46416(airX,airY,0);
   if(docked){
    if(!LiquidGlass.draw(ctx,0,0,w,h,Math.max(6,Math.round(10*s)),-10000,-10000,0))DiscordGlass.draw(ctx,0,0,w,h,Math.max(6,Math.round(10*s)),0);
    float content=(float)Math.max(0,Math.min(1,(blend-.18)/.57));
    content=content*content*(3-2*content);
    int size=Math.max(14,Math.round(20*(float)scale(now)));
    if(content<.98f)DiscordProfile.dockAvatar(ctx,c.field_1772,w-peek+(peek-size)/2,(h-size)/2,size,1-content);
    if(content>.02f){
     ctx.method_51452();m.method_22903();
     try{m.method_22905(s,s,1);DiscordProfile.drawContents(ctx,c.field_1772,0,0,WIDTH,content);ctx.method_51452();}
     finally{m.method_22909();}
    }
   }else{
    m.method_22905(s,s,1);
    DiscordProfile.draw(ctx,c,c.field_1772,0,0,WIDTH);
   }
   ctx.method_51452();
  }finally{m.method_22909();}
  boolean live=c.field_1755==null&&OxygenIsland.draw(c,ctx,airX,airY,airW,airH,airDocked,airCentered);
  if(!c.method_53526().method_53536())NotificationStack.draw(c,ctx,Math.max(8,Math.round(airX)),Math.round(airY),airW,airH+(live?32:0));
  return live;
 }
}
