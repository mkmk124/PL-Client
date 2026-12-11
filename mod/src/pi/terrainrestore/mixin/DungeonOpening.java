package pi.terrainrestore.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
@Pseudo
@Mixin(targets="com.frikinjay.dungeonconfig.client.screen.DungeonConfigScreen",remap=false)
public class DungeonOpening {
 // The screen-level slide owns the entrance. Native panels render at their final layout.
 @Redirect(method="lambda$paint$18",at=@At(value="INVOKE",target="Lcom/frikinjay/dungeonconfig/client/ui/DungeonsAnim;easeOut(F)F"),require=1,remap=false)
 private float pi$stableOpening(float progress){return 1.0f;}
}
