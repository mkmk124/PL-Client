package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pi.terrainrestore.WorldPeers;
@Mixin(value=class_355.class,remap=false)
public abstract class PeerTabNames{
 @Inject(method="method_1918(Lnet/minecraft/class_640;)Lnet/minecraft/class_2561;",at=@At("RETURN"),cancellable=true,require=0,remap=false)
 private void pl$name(class_640 player,CallbackInfoReturnable<class_2561> cir){cir.setReturnValue(WorldPeers.decorate(player,cir.getReturnValue()));}
}
