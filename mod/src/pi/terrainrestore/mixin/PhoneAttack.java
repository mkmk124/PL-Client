package pi.terrainrestore.mixin;
import net.minecraft.*;
import pi.terrainrestore.StrangerPhone;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(value=class_310.class,remap=false)
public class PhoneAttack {
 @Inject(method="method_1536()Z",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pl$readPhone(CallbackInfoReturnable<Boolean> ci){
  var c=(class_310)(Object)this;
  if(StrangerPhone.held(c)){StrangerPhone.open(c);ci.setReturnValue(false);}
 }
 @Inject(method="method_1590(Z)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pl$protectBlock(boolean breaking,CallbackInfo ci){
  if(breaking&&StrangerPhone.held((class_310)(Object)this))ci.cancel();
 }
}