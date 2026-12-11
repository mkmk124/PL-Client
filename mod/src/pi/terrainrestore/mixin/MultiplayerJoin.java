package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.WorldHome;
@Mixin(value=class_412.class,remap=false)
public class MultiplayerJoin {
 @Inject(method="method_36877(Lnet/minecraft/class_437;Lnet/minecraft/class_310;Lnet/minecraft/class_639;Lnet/minecraft/class_642;ZLnet/minecraft/class_9112;)V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private static void pi$saveBeforeJoin(class_437 parent,class_310 c,class_639 address,class_642 info,boolean quick,class_9112 transfer,CallbackInfo ci){
  if(!WorldHome.retained(c))return;
  System.out.println("[PI World Home] actual multiplayer connection requested; saving local world first");
  if(!WorldHome.unload(c)||c.field_1687!=null){System.err.println("[PI World Home] multiplayer connection cancelled: local world still loaded");ci.cancel();return;}
  System.out.println("[PI World Home] local world unloaded; continuing native multiplayer connection");
 }
}
