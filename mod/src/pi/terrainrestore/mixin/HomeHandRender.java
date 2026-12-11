package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.HomeHand;
/** Both vanilla and Iris call this renderer, so preserve Iris's GameRenderer redirect. */
@Mixin(value=class_759.class,remap=false)
public class HomeHandRender {
 @Unique private boolean pi$translated;
 @Inject(method="method_22976(FLnet/minecraft/class_4587;Lnet/minecraft/class_4597$class_4598;Lnet/minecraft/class_746;I)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$lower(float tick,class_4587 matrices,class_4597.class_4598 buffers,class_746 player,int light,CallbackInfo ci){
  pi$translated=false;
  double down=HomeHand.offset(class_310.method_1551());
  if(down>=.9999){ci.cancel();return;}
  if(Math.abs(down)<.0001)return;
  matrices.method_22903();matrices.method_46416(0,(float)(-1.85*down),0);pi$translated=true;
 }
 @Inject(method="method_22976(FLnet/minecraft/class_4587;Lnet/minecraft/class_4597$class_4598;Lnet/minecraft/class_746;I)V",at=@At("RETURN"),require=1,remap=false)
 private void pi$restore(float tick,class_4587 matrices,class_4597.class_4598 buffers,class_746 player,int light,CallbackInfo ci){
  if(pi$translated){pi$translated=false;matrices.method_22909();}
 }
}
