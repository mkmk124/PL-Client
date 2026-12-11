package pi.terrainrestore.mixin;
import java.util.BitSet;
import net.minecraft.class_374;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(value=class_374.class,remap=false)
public interface PhoneToastSlots {
    @Accessor(value="field_39931",remap=false) BitSet pl$occupiedToastSlots();
}
