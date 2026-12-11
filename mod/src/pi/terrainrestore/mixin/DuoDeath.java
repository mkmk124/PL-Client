package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.DuoEncounter;
@Mixin(value=class_1309.class,remap=false)
public class DuoDeath {
 @Inject(method="method_6078",at=@At("HEAD"),remap=false)
 private void pl$duoKilled(class_1282 damage,CallbackInfo ci){DuoEncounter.died((class_1309)(Object)this,damage);}
}
