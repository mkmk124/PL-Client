package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(value=class_465.class,remap=false)
public interface InventoryBounds {
 @Accessor(value="field_2776",remap=false) int pi$x();
 @Accessor(value="field_2800",remap=false) int pi$y();
 @Accessor(value="field_2792",remap=false) int pi$w();
 @Accessor(value="field_2779",remap=false) int pi$h();
}