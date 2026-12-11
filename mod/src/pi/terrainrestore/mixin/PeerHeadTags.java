package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.WorldPeers;
@Mixin(value=class_1007.class,remap=false)
public abstract class PeerHeadTags extends class_922<class_742,class_591<class_742>>{
 protected PeerHeadTags(class_5617.class_5618 context,class_591<class_742> model,float shadow){super(context,model,shadow);}
 // Only the actual player-name draw, never the scoreboard label. Vanilla decides whether this
 // method runs, and the same native renderer enforces distance, crouching and depth behaviour.
 @Inject(method="method_4213(Lnet/minecraft/class_742;Lnet/minecraft/class_2561;Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;IF)V",at=@At(value="INVOKE",target="Lnet/minecraft/class_922;method_3926(Lnet/minecraft/class_1297;Lnet/minecraft/class_2561;Lnet/minecraft/class_4587;Lnet/minecraft/class_4597;IF)V",ordinal=1,shift=At.Shift.AFTER),require=0,remap=false)
 private void pl$profile(class_742 player,class_2561 original,class_4587 matrices,class_4597 vertices,int light,float tickDelta,CallbackInfo ci){
  var line=WorldPeers.headLine(player.method_5667());
  if(line==null)return;
  matrices.method_22903();
  try{
   // Native label uses 0.025 world units per font pixel; 11px spacing preserves original text.
   matrices.method_46416(0,.275f,0);
   super.method_3926(player,line,matrices,vertices,light,tickDelta);
  }finally{matrices.method_22909();}
 }
}
