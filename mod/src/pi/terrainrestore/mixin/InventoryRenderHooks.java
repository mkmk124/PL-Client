package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.*;
@Mixin(value=class_465.class,remap=false)
public abstract class InventoryRenderHooks {
 @Shadow protected abstract void method_2385(class_332 ctx,class_1735 slot);
 @Redirect(method="method_25394(Lnet/minecraft/class_332;IIF)V",at=@At(value="INVOKE",target="Lnet/minecraft/class_465;method_2385(Lnet/minecraft/class_332;Lnet/minecraft/class_1735;)V"),require=1,remap=false)
 private void pi$slot(class_465<?> s,class_332 ctx,class_1735 slot){if(!CreativeSlide.draw(s,ctx,slot))method_2385(ctx,slot);}
 @Redirect(method="method_25420(Lnet/minecraft/class_332;IIF)V",at=@At(value="INVOKE",target="Lnet/minecraft/class_465;method_52752(Lnet/minecraft/class_332;)V"),require=1,remap=false)
 private void pi$dim(class_465<?> s,class_332 ctx){if(!InventoryMotion.drawing())s.method_52752(ctx);}
}