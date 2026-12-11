package pi.terrainrestore;
import net.minecraft.*;
/** Client-side environmental material parameters. Never advances world simulation. */
public final class GlassEnvironment {
 private static class_638 world;
 private static long lastSample,lastFrame,epoch=System.nanoTime();
 private static float targetWater,targetRain,targetR=.04f,targetG=.13f,targetB=.22f;
 private static float water,rain,r=.04f,g=.13f,b=.22f;
 private static String reported="";
 public static void update(class_310 c){
  long now=System.nanoTime();
  if(c.field_1687!=world){
   world=c.field_1687;lastSample=0;lastFrame=0;water=rain=targetWater=targetRain=0;reported="";
  }
  if(now-lastSample>=100_000_000L||lastSample==0){
   lastSample=now;targetWater=targetRain=0;
   try{
    if(world!=null&&c.field_1724!=null){
     var camera=c.field_1773.method_19418();
     var pos=camera.method_19328();
     var submersion=camera.method_19334();
     if(submersion==class_5636.field_27886){
      targetWater=1;
      int color=world.method_23753(pos).comp_349().method_8713();
      targetR=((color>>16)&255)/255f;targetG=((color>>8)&255)/255f;targetB=(color&255)/255f;
     }else if(submersion==class_5636.field_27888&&world.method_8520(pos)){
      targetRain=Math.max(0,Math.min(1,world.method_8430(1)));
     }
    }
   }catch(RuntimeException ignored){targetRain=targetWater=0;}
   String state=targetWater>0?"underwater":targetRain>0?"rain":"dry";
   if(!state.equals(reported)){reported=state;System.out.println("[PI Glass Environment] material="+state);}
  }
  double dt=lastFrame==0?1.0/60:Math.min(.1,Math.max(0,(now-lastFrame)/1e9));lastFrame=now;
  float blend=(float)(1-Math.exp(-dt*5.5));
  water+=(targetWater-water)*blend;rain+=(targetRain-rain)*blend;
  r+=(targetR-r)*blend;g+=(targetG-g)*blend;b+=(targetB-b)*blend;
 }
 public static float water(){return water;}
 public static float rain(){return rain*(1-water);}
 public static float r(){return r;}public static float g(){return g;}public static float b(){return b;}
 // Bounded time keeps procedural shader precision stable on very long sessions.
 public static float time(){return ((System.nanoTime()-epoch)%3_600_000_000_000L)/1_000_000_000f;}
}
