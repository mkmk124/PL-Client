package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.DiscordScreen; import pi.terrainrestore.DiscordOptionsButton;
@Mixin(value=class_429.class,remap=false)
public abstract class DiscordOptions extends class_437 {
 @org.spongepowered.asm.mixin.Unique private pi.terrainrestore.KotoPeek pi$koto;
 protected DiscordOptions(class_2561 title){super(title);}
 @Inject(method="method_25426()V",at=@At("TAIL"),require=1,remap=false)
 private void pi$discord(CallbackInfo ci){
  if(pi.terrainrestore.KotoPeek.class.getResource("/assets/pi_terrainrestore/textures/gui/koto_peek.png")!=null){
  pi$koto=pi.terrainrestore.KotoPeek.inCorner(pi$koto,field_22789,field_22790);
   method_37063(pi$koto);
  }
  int w=DiscordOptionsButton.widthFor(field_22789);
  if(w<64)return;
  method_37063(new DiscordOptionsButton(8,field_22790-26,w,b->field_22787.method_1507(new DiscordScreen(this))));
 }
}
