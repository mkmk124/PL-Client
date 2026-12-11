package pi.terrainrestore;
import net.minecraft.*;
/** Render-only, frame-rate independent HUD inertia. */
public final class ProfileInertia {
 private static final HoverSpring horizontal=new HoverSpring(),vertical=new HoverSpring();
 private static class_638 world;
 private static class_1297 player;
 private static long last;
 private static float yaw,pitch;
 private static boolean grounded,tracking;
 private static double lastVy,px,py,pz;
 private static double clamp(double v,double lo,double hi){return Math.max(lo,Math.min(hi,v));}
 private static double wrap(double a){return a-360*Math.floor((a+180)/360);}
 public static void reset(){horizontal.reset();vertical.reset();tracking=false;last=0;}
 public static void update(class_310 c,boolean gameplay){
  long now=System.nanoTime();
  if(c.field_1687!=world||c.field_1724!=player){reset();world=c.field_1687;player=c.field_1724;}
  double elapsed=last==0?1.0/60:(now-last)/1e9;
  last=now;
  if(elapsed>.25){horizontal.reset();vertical.reset();tracking=false;}
  double dt=clamp(elapsed,.001,.1);
  if(!gameplay||player==null||world==null){
   tracking=false;horizontal.step(0,dt);vertical.step(0,dt);return;
  }
  var camera=c.field_1773.method_19418();
  float cy=camera.method_19330(),cp=camera.method_19329();
  var pos=camera.method_19326();
  boolean ground=player.method_24828();
  double vy=player.method_18798().field_1351;
  double dx=pos.field_1352-px,dy=pos.field_1351-py,dz=pos.field_1350-pz;
  if(!tracking||dx*dx+dy*dy+dz*dz>25){
   tracking=true;yaw=cy;pitch=cp;grounded=ground;lastVy=vy;
   px=pos.field_1352;py=pos.field_1351;pz=pos.field_1350;
   horizontal.step(0,dt);vertical.step(0,dt);return;
  }
  double yawRate=wrap(cy-yaw)/dt,pitchRate=(cp-pitch)/dt;
  double x=clamp(-yawRate*.016,-5,5);
  double y=clamp(-pitchRate*.012,-3.0,3.0);
  // A rising player leaves the glass slightly behind, falling lifts it.
  if(!ground)y+=clamp(vy*9,-3,3);
  if(!ground&&grounded&&vy>.08)vertical.velocity+=28;
  if(ground&&!grounded&&lastVy<-.08)vertical.velocity-=clamp(-lastVy*75,12,48);
  horizontal.step(x,dt);vertical.step(clamp(y,-5,5),dt);
  yaw=cy;pitch=cp;grounded=ground;lastVy=vy;
  px=pos.field_1352;py=pos.field_1351;pz=pos.field_1350;
 }
 public static float x(boolean docked){return (float)clamp(horizontal.value,docked?-2.5:-6,docked?2.5:6);}
 public static float y(){return (float)clamp(vertical.value,-6,6);}
}
