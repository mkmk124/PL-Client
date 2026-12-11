package pi.terrainrestore.mixin;
import net.minecraft.*;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(value=MinecraftServer.class,remap=false)
public interface LiveSessionAccess {
 @Accessor(value="field_23784",remap=false) class_32.class_5143 pi$session();
}