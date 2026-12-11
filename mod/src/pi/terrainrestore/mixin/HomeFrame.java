package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin; import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.WorldHome;
@Mixin(value=class_757.class,remap=false)
public class HomeFrame { @Unique private boolean pi$gameFrame;
 @Inject(method="method_3192(Lnet/minecraft/class_9779;Z)V",at=@At("HEAD"),require=1,remap=false) private void pi$start(class_9779 tick,boolean render,CallbackInfo ci){var c=class_310.method_1551();pi$gameFrame=render&&c.field_1755==null&&c.field_1687!=null&&!c.method_1493();}
 @Inject(method="method_3192(Lnet/minecraft/class_9779;Z)V",at=@At("TAIL"),require=1,remap=false)
 private void pi$frame(class_9779 tick,boolean render,CallbackInfo ci){if(pi$gameFrame)WorldHome.frame(class_310.method_1551());}
}