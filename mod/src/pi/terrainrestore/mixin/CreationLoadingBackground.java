package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.Transitions;
@Mixin(value={class_434.class,class_424.class},remap=false)
public abstract class CreationLoadingBackground {
 @Inject(method="method_25420(Lnet/minecraft/class_332;IIF)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$background(class_332 ctx,int x,int y,float delta,CallbackInfo ci){
  if(Transitions.creationLoadingBackdrop(ctx,class_310.method_1551(),(class_437)(Object)this))ci.cancel();
 }
}
