package pi.terrainrestore.mixin;

import net.minecraft.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.Transitions;

@Mixin(value=class_3928.class,remap=false)
public abstract class CreationSpawnProgress {
 @Shadow @Final private class_3953 field_17406;

 // Vanilla has already drawn the backdrop and updated its narrator at this point.
 @Inject(method="method_25394",at=@At(value="INVOKE",target="Lnet/minecraft/class_3928;method_17538(Lnet/minecraft/class_332;Lnet/minecraft/class_3953;IIII)V"),cancellable=true,require=1,remap=false)
 private void pi$spawnProgress(class_332 ctx,int mx,int my,float delta,CallbackInfo ci){
  if(Transitions.creating()){
   Transitions.generationCard(ctx,field_17406.method_17679());
   ci.cancel();
  }
 }
}

