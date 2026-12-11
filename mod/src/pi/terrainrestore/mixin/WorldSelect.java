package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.*;
@Mixin(value=class_526.class,remap=false)
public abstract class WorldSelect extends class_437 {
 protected WorldSelect(class_2561 t){super(t);}
 @Shadow private class_4185 field_3224;
 @ModifyArg(method="method_25394(Lnet/minecraft/class_332;IIF)V",at=@At(value="INVOKE",target="Lnet/minecraft/class_332;method_27534(Lnet/minecraft/class_327;Lnet/minecraft/class_2561;III)V"),index=1,require=1,remap=false)
 private class_2561 pi$libraryTitle(class_2561 original){return class_2561.method_43470("World Library");}
 @Inject(method="method_19940(Lnet/minecraft/class_34;)V",at=@At("TAIL"),require=1,remap=false)
 private void pi$selected(class_34 entry,CallbackInfo ci){
  if(entry==null)return;
  if(StartupWorld.loaded(entry.method_248())){field_3224.field_22763=true;field_3224.method_25355(class_2561.method_43470("Play world"));}
  else {field_3224.method_25355(class_2561.method_43471("selectWorld.select"));if(StartupWorld.pinned()!=null&&entry.method_54552())Predictive.request(entry.method_248(),"selection",false);}
 }
 @Inject(method="method_25394(Lnet/minecraft/class_332;IIF)V",at=@At("RETURN"),require=1,remap=false)
 private void pi$hint(class_332 ctx,int mx,int my,float delta,CallbackInfo ci){if(field_22789>=650)ctx.method_25303(field_22793,"Hover + Ctrl+P: pin startup world",8,24,0xFFFFFF);}
}