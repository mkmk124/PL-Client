package pi.terrainrestore.mixin;
import net.minecraft.class_7196;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.Restore;
@Mixin(value=class_7196.class,remap=false)
public class WorldOpen {
 @Inject(method="method_57784(Ljava/lang/String;Ljava/lang/Runnable;)V",at=@At("HEAD"),require=1,remap=false)
 private void pi$begin(String world,Runnable cancel,CallbackInfo ci){pi.terrainrestore.Transitions.release(net.minecraft.class_310.method_1551()); Restore.begin(world);}
}