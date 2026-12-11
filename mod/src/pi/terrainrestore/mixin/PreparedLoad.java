package pi.terrainrestore.mixin;
import com.mojang.serialization.Dynamic;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pi.terrainrestore.PreparedWorld;
@Mixin(value=class_7196.class,remap=false)
public class PreparedLoad {
 @Inject(method="method_54610(Lcom/mojang/serialization/Dynamic;ZLnet/minecraft/class_3283;)Lnet/minecraft/class_6904;",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$reuse(Dynamic<?> data,boolean safe,class_3283 manager,CallbackInfoReturnable<class_6904> cir){
  class_6904 load=PreparedWorld.take(data,safe,manager);if(load!=null)cir.setReturnValue(load);
 }
}