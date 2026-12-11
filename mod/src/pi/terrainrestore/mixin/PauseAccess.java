package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(value=class_433.class,remap=false)
public interface PauseAccess {
 @Invoker(value="method_47632",remap=false) void pi$nativeDisconnect();
}