package pi.terrainrestore;
import net.minecraft.*;
import java.util.*;
/** Render-only continuous health and absorption fill. Native heart containers/layout stay intact. */
public final class HeartMotion {
 private record Slot(int index,int x,int y,boolean hardcore){}
 private static final ArrayList<Slot> slots=new ArrayList<>();
 private static class_1657 owner;
 private static Object world;
 private static long last;
 private static double hp,gold;
 private static int normal,index;
 private static boolean drawing,hardcore;
 private static String style="";
 private static double approach(double from,double to,double dt){double v=to+(from-to)*Math.exp(-20*dt);return Math.abs(v-to)<.015?to:v;}
 public static float absorption(class_1657 p){
  float actual=Math.max(0,p.method_6067());double target=Math.max(0,p.method_6032());
  long now=System.nanoTime();double dt=last==0?1.0/60:Math.min(.1,Math.max(0,(now-last)/1e9));
  if(owner!=p||world!=p.method_37908()||last==0||now-last>500_000_000L){hp=target;gold=actual;style="";}
  else{hp=approach(hp,target,dt);gold=approach(gold,actual,dt);}
  owner=p;world=p.method_37908();last=now;
  return (float)Math.max(actual,gold);
 }
 public static void begin(class_1657 p,float max,int absorption){
  normal=(int)Math.ceil(max/2.0);index=normal+(int)Math.ceil(absorption/2.0)-1;slots.clear();drawing=true;hardcore=false;
 }
 public static void sprite(class_332 ctx,class_2960 id,int x,int y,int w,int h){
  String path=id.method_12832();
  if(!drawing||!path.startsWith("hud/heart/")){ctx.method_52706(id,x,y,w,h);return;}
  if(path.contains("container")){
   hardcore=path.contains("hardcore");slots.add(new Slot(index--,x,y,hardcore));
   ctx.method_52706(id,x,y,w,h);
  }else if(!path.contains("absorbing")){
   String s=path.substring("hud/heart/".length());
   style=s.startsWith("poisoned")?"poisoned_":s.startsWith("withered")?"withered_":s.startsWith("frozen")?"frozen_":"";
  }
 }
 public static void finish(class_332 ctx){
  drawing=false;
  try{
   for(Slot slot:slots){
    boolean absorb=slot.index>=normal;
    double amount=(absorb?gold:hp)-2*(absorb?slot.index-normal:slot.index);
    double q=Math.max(0,Math.min(1,amount/2));if(q<=.005)continue;
    int x=slot.x,y=slot.y;
    if(absorb&&!style.equals("withered_"))SoftGlow.draw(ctx,x+4.5f,y+4.5f,23,0xFFFFD35B,.86f*(float)Math.min(1,q*2));
    String prefix=absorb&&!style.equals("withered_")?"absorbing_":style;
    String key="hud/heart/"+prefix+(slot.hardcore?"hardcore_":"");
    if(Math.abs(q-.5)<.01){ctx.method_52706(class_2960.method_60656(key+"half"),x,y,9,9);}
    else if(q>=.995){ctx.method_52706(class_2960.method_60656(key+"full"),x,y,9,9);}
    else{
     // Crop only the coloured sprite; the native empty heart remains underneath.
     int fill=Math.max(1,Math.min(9,(int)Math.round(1+7*q)));
     ctx.method_52708(class_2960.method_60656(key+"full"),9,9,0,0,x,y,fill,9);
    }
   }
  }finally{slots.clear();}
 }
}
