package pi.terrainrestore;
import net.minecraft.*;
/** Native lower HUD moves as one group, never relocates individual icons. */
public final class HudSlide {
 private static final long OUT=260_000_000L, IN=300_000_000L;
 private static class_638 owner;
 private static long start;
 private static boolean leaving,active;
 private static double from;
 private static boolean valid(class_310 c){return WorldHome.eligible(c)&&c.field_1761!=null&&!c.field_1690.field_1842;}
 private static double clamp(double t){return Math.max(0,Math.min(1,t));}
 public static double outgoing(double t){
  t=clamp(t);
  if(t<.24){double u=t/.24;return -.075*Math.sin(u*Math.PI/2);}
  double u=(t-.24)/.76;return -.075+1.075*u*u;
 }
 public static double incoming(double t){t=clamp(t);double q=t-1;return -(1.10*q*q*q+.10*q*q);}
 private static double value(long now){
  double t=clamp((now-start)/(double)(leaving?OUT:IN));
  return leaving?from+(1-from)*outgoing(t):from*incoming(t);
 }
 public static long begin(class_310 c){
  if(!valid(c))return 0;
  long now=System.nanoTime();double prior=active&&owner==c.field_1687?value(now):0;
  owner=c.field_1687;from=prior;start=now;leaving=true;active=true;
  System.out.println("[PI HUD Slide] native bottom HUD bump and exit");
  return OUT;
 }
 public static void resume(class_310 c){
  if(!valid(c))return;
  // Retained home has no visible native HUD; return only after gameplay begins.
  if(!active||owner!=c.field_1687){owner=c.field_1687;active=true;leaving=true;from=1;start=System.nanoTime()-OUT;}
 }
 public static int offset(class_310 c){
  if(!valid(c)||owner!=c.field_1687){active=false;owner=null;return 0;}
  if(!active)return 0;
  long now=System.nanoTime();
  if(c.field_1755==null&&leaving){from=value(now);start=now;leaving=false;System.out.println("[PI HUD Slide] native bottom HUD returns");}
  if(!leaving&&now-start>=IN){active=false;return 0;}
  int rows=Math.max(1,(int)Math.ceil((c.field_1724.method_6063()+c.field_1724.method_6067())/20.0));
  int distance=Math.max(86,64+rows*10);
  return (int)Math.round(distance*value(now));
 }
 public static boolean hidden(class_310 c){
  return active&&leaving&&owner==c.field_1687&&c.field_1755!=null&&System.nanoTime()-start>=OUT;
 }
}
