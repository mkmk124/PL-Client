package pi.terrainrestore.mixin;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import pi.terrainrestore.WorldHome;
@Pseudo
@Mixin(targets="team.creative.ambientsounds.engine.AmbientTickHandler",remap=false)
public class HomeAmbient {
 @Redirect(method="onTick()V",at=@At(value="INVOKE",target="Lnet/minecraft/class_310;method_1493()Z"),require=1,remap=false)
 private boolean pi$ambientPause(class_310 c){return c.method_1493()&&!WorldHome.retained(c);}
}