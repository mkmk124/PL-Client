package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.StartupWorld;
@Mixin(value=class_434.class,remap=false)
public class StartupFinish {
 @Inject(method="method_25419()V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$finish(CallbackInfo ci){if(StartupWorld.finish(class_310.method_1551()))ci.cancel();}
}