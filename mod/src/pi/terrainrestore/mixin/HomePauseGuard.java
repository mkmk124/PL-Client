package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import pi.terrainrestore.WorldHome;
@Mixin(value=class_310.class,remap=false)
public class HomePauseGuard {
 @Redirect(method="method_1523(Z)V",at=@At(value="INVOKE",target="Lnet/minecraft/class_437;method_25421()Z"),require=1,remap=false)
 private boolean pi$keepPaused(class_437 screen){return WorldHome.retained((class_310)(Object)this)||screen.method_25421();}
}