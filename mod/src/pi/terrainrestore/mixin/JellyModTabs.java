package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.HoverTransform;
@Pseudo
@Mixin(targets={"me.flashyreese.mods.reeses_sodium_options.client.gui.frame.tab.TabButtonWidget"},remap=false)
public abstract class JellyModTabs {
 
 @Unique private HoverTransform pi$hover;
 @Unique private boolean pi$pushed;
 @Inject(method="method_25394(Lnet/minecraft/class_332;IIF)V",at=@At("HEAD"),require=1,remap=false)
 private void pi$begin(class_332 ctx,int mx,int my,float delta,CallbackInfo ci){
  var s=class_310.method_1551().field_1755;
  if(!HoverTransform.screenSupported(s))return;
  var widget=(class_364)(Object)this;
  var r=widget.method_48202();
  if(pi$hover==null)pi$hover=new HoverTransform();
  pi$pushed=pi$hover.begin(ctx,s,widget.method_25405(mx,my),r.method_49620(),r.method_49618(),r.comp_1196(),r.comp_1197(),mx,my);
 }
 @Inject(method="method_25394(Lnet/minecraft/class_332;IIF)V",at=@At("RETURN"),require=1,remap=false)
 private void pi$end(class_332 ctx,int mx,int my,float delta,CallbackInfo ci){if(pi$pushed){pi$pushed=false;HoverTransform.end(ctx);}}
}
