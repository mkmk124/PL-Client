package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(value=class_442.class,remap=false)
public interface TitleAccess {
 @Invoker(value="method_19860",remap=false) void pi$multiplayer(class_4185 b);
 @Invoker(value="method_41198",remap=false) void pi$realms(class_4185 b);
}