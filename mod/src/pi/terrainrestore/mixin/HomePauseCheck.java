package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.function.BooleanSupplier;
import pi.terrainrestore.WorldHome;
@Mixin(value=class_1132.class,remap=false)
public class HomePauseCheck {
 @Unique private long pi$start=-1,pi$wall,pi$time;
 @Unique private boolean pi$reported;
 @Inject(method="method_3748(Ljava/util/function/BooleanSupplier;)V",at=@At("RETURN"),require=1,remap=false)
 private void pi$observe(BooleanSupplier shouldKeepTicking,CallbackInfo ci){
  class_1132 self=(class_1132)(Object)this;
  if(WorldHome.suspended!=self){pi$start=-1;pi$reported=false;return;}
  if(!self.method_54809()||self.method_3860()){pi$start=-1;return;}
  var w=self.method_30002();if(w==null)return;
  long now=System.nanoTime(),time=w.method_8510();
  if(pi$start==-1){pi$start=now;pi$time=time;pi$reported=false;System.out.println("[PI World Home] server confirms vanilla pause; world time="+time);}
  else if(!pi$reported&&now-pi$start>=1_000_000_000L){pi$reported=true;System.out.println("[PI World Home] pause verification: elapsedMs="+((now-pi$start)/1_000_000)+" worldTickDelta="+(time-pi$time));}
 }
}