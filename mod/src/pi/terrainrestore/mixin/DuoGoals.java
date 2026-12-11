package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(value=class_1308.class,remap=false)
public interface DuoGoals {
 @Accessor("field_6201") class_1355 pl$goals();
 @Accessor("field_6185") class_1355 pl$targets();
}
