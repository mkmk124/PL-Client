package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.Transitions;
@Mixin(value=class_310.class,remap=false)
public class TransitionQuit {
 @Inject(method="method_1592()V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$quit(CallbackInfo ci){if(Transitions.requestQuit((class_310)(Object)this))ci.cancel();}
}