package pi.terrainrestore;
import net.minecraft.*;
/** Render-only first-person hand motion; never modifies items, equipment or player state. */
public final class HomeHand {
 private static final long LOWER=330_000_000L,RAISE=360_000_000L;
 private static class_638 owner;
 private static boolean leaving,raising;
 private static long start;
 private static double from;
 private static double clamp(double t){return Math.max(0,Math.min(1,t));}
 private static double lower(double t){t=clamp(t);return t*t*(3-2*t);}
 private static double rise(double t){t=clamp(t);double q=t-1;return 1+1.15*q*q+2.15*q*q*q;}
 private static double value(long now){
  if(leaving)return from+(1-from)*lower((now-start)/(double)LOWER);
  if(raising)return from*(1-rise((now-start)/(double)RAISE));
  return 0;
 }
 public static void leave(class_310 c){
  if(!WorldHome.eligible(c))return;
  long now=System.nanoTime();double prior=owner==c.field_1687?value(now):0;
  if(leaving&&owner==c.field_1687)return;
  owner=c.field_1687;from=prior;start=now;leaving=true;raising=false;
  System.out.println("[PI Home Hand] lowering first-person hand");
 }
 public static void resume(class_310 c){
  if(!WorldHome.retained(c))return;
  long now=System.nanoTime();from=owner==c.field_1687&&leaving?value(now):1;
  owner=c.field_1687;start=now;leaving=false;raising=true;
  System.out.println("[PI Home Hand] raising first-person hand");
 }
 public static double offset(class_310 c){
  if(!WorldHome.eligible(c)){reset();return 0;}
  if(owner!=c.field_1687){reset();if(WorldHome.retained(c)){owner=c.field_1687;leaving=true;from=1;start=System.nanoTime()-LOWER;}else return 0;}
  long now=System.nanoTime();
  if(leaving&&!WorldHome.retained(c)&&!(c.field_1755 instanceof class_433)){reset();return 0;}
  if(raising&&now-start>=RAISE){reset();return 0;}
  return value(now);
 }
 public static void reset(){owner=null;leaving=false;raising=false;from=0;start=0;}
}
