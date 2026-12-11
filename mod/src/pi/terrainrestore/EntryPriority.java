package pi.terrainrestore;
import com.seibel.distanthorizons.api.DhApi;
import com.seibel.distanthorizons.api.interfaces.config.IDhApiConfigValue;
import net.minecraft.class_310;
final class EntryPriority {
 private static IDhApiConfigValue<Double> ratio;
 private static Double applied;
 private static long deadline,joined;
 static void start(){
  stop();
  deadline=System.nanoTime()+15_000_000_000L;joined=0;
  try{
   if(DhApi.Delayed.configs==null)return;
   var r=DhApi.Delayed.configs.multiThreading().threadRuntimeRatio();
   if(r==null||!r.getCanBeOverrodeByApi()||r.getApiValue()!=null||r.getValue()==null)return;
   double target=Math.max(r.getMinValue()==null?0.0:r.getMinValue(),0.45);
   if(target>=r.getValue())return;
   if(r.setValue(target)){ratio=r;applied=target;System.out.println("[PI Entry Priority] DH temporary CPU duty="+target+"; normal value="+r.getTrueValue());}
  }catch(Exception e){System.err.println("[PI Entry Priority] override skipped: "+e);}
 }
 static void tick(class_310 c){
  if(deadline==0)return;
  long now=System.nanoTime();
  if(c.field_1687!=null&&c.field_1724!=null&&c.method_1496()&&joined==0)joined=now;
  if(now>=deadline||(joined!=0&&now-joined>=4_000_000_000L))stop();
 }
 static void stop(){
  try{if(ratio!=null&&applied!=null&&applied.equals(ratio.getApiValue())){
   if(ratio.clearValue())System.out.println("[PI Entry Priority] DH normal CPU duty restored="+ratio.getValue());
  }}catch(Exception e){System.err.println("[PI Entry Priority] restore: "+e);}
  finally{ratio=null;applied=null;deadline=0;joined=0;}
 }
}