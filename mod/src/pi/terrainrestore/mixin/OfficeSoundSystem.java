package pi.terrainrestore.mixin;

import java.util.Map;
import net.minecraft.*;
import pi.terrainrestore.OfficeAudio;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=class_1140.class,remap=false)
public abstract class OfficeSoundSystem implements OfficeAudio {
    @Shadow @Final private Map<class_1113,class_4235.class_4236> field_18950;
    @Shadow protected abstract float method_4853(class_1113 voice);
    @Unique private boolean pl$office;

    @Unique private static boolean pl$music(class_3419 category) {
        return category==class_3419.field_15253 || category==class_3419.field_15247;
    }
    @Override public void pl$officeMix(boolean active) {
        if(pl$office==active)return;
        pl$office=active;
        field_18950.forEach((voice,channel)->{
            if(pl$music(voice.method_4774())) {
                float gain=method_4853(voice);
                channel.method_19735(source->source.method_19647(gain));
            }
        });
    }
    @Inject(method="method_43222",at=@At("HEAD"),cancellable=true,require=1)
    private void pl$musicGain(float volume,class_3419 category,CallbackInfoReturnable<Float> result) {
        if(pl$office && pl$music(category))result.setReturnValue(0f);
    }
}
