package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.MenuMotion;
@Mixin(value=class_310.class,remap=false)
public class MotionClient {
 @Inject(method="method_18096(Lnet/minecraft/class_437;Z)V",at=@At("HEAD"),require=1,remap=false)
 private void pl$exitGameplay(class_437 target,boolean transferring,CallbackInfo ci){pi.terrainrestore.DuoEncounter.disconnect();}
 @Inject(method="method_1507(Lnet/minecraft/class_437;)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$motion(class_437 target,CallbackInfo ci){if(target!=null)pi.terrainrestore.DuoEncounter.suspend();
  if(MenuMotion.intercept((class_310)(Object)this,target))ci.cancel();}
}
