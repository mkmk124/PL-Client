package pi.terrainrestore;
import net.minecraft.*;
/** Render-only motion. Input and widget geometry remain completely unchanged. */
public final class HoverTransform {
 private final HoverSpring size=new HoverSpring(), x=new HoverSpring(), y=new HoverSpring();
 private long last;
 private class_437 owner;
 private static double clamp(double x,double lo,double hi){return Math.max(lo,Math.min(hi,x));}
 public static boolean screenSupported(class_437 s){return s!=null&&!s.getClass().getName().startsWith("com.frikinjay.dungeonconfig.client.screen.")&&!(s instanceof class_465)&&(!(s instanceof class_433 p)||p.method_53558());}
 public boolean begin(class_332 ctx,class_437 s,boolean hovered,double left,double top,double w,double h,int mx,int my){
  if(!screenSupported(s)||w<6||h<6){last=0;return false;}
  long now=System.nanoTime();double dt=last==0?1.0/60:(now-last)/1e9;
  if(s!=owner||dt>.25||last==0){size.reset();x.reset();y.reset();dt=1.0/60;}
  owner=s;last=now;
  var c=class_310.method_1551();
  boolean hover=hovered&&!MenuMotion.blocked(c)&&ctx.method_58135(mx,my);
  double cx=left+w*.5,cy=top+h*.5;
  double pull=Math.min(1.6,w*.045);
  double tx=hover?clamp((mx-cx)/Math.max(1,w*.5),-1,1)*pull:0;
  double ty=hover?clamp((my-cy)/Math.max(1,h*.5),-1,1)*Math.min(.7,h*.045):0;
  dt=clamp(dt,0,.1);size.step(hover?1:0,dt);x.step(tx,dt);y.step(ty,dt);
  double a=clamp(size.value,-.18,1.3),dx=clamp(x.value,-2,2),dy=clamp(y.value,-1,1);
  if(Math.abs(a)+Math.abs(dx)+Math.abs(dy)<.0005)return false;
  float sx=(float)(1+a*Math.min(.055,3.8/Math.max(1,w))),sy=(float)(1+a*.085);
  var m=ctx.method_51448();ctx.method_51452();m.method_22903();
  m.method_46416((float)(cx+dx),(float)(cy+dy),5);m.method_22905(sx,sy,1);m.method_46416((float)-cx,(float)-cy,0);
  return true;
 }
 public static void end(class_332 ctx){try{ctx.method_51452();}finally{ctx.method_51448().method_22909();}}
}
