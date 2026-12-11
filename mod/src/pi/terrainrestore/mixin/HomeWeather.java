package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import pi.terrainrestore.WorldHome;
/** Only precipitation texture coordinates advance; no simulation tick or weather state changes. */
@Mixin(value=class_761.class,remap=false)
public class HomeWeather {
 @Shadow private int field_4073;
 @Unique private class_638 pi$world;
 @Unique private long pi$start;
 @Unique private double pi$base;
 @Unique private int pi$offset,pi$weatherTicks;
 @Unique private float pi$originalDelta;
 @Unique private boolean pi$active;
 @ModifyVariable(method="method_22714(Lnet/minecraft/class_765;FDDD)V",at=@At("HEAD"),argsOnly=true,ordinal=0,require=1,remap=false)
 private float pi$visualTime(float delta){
  var c=class_310.method_1551();
  pi$originalDelta=delta;
  if(pi$world!=c.field_1687){pi$world=c.field_1687;pi$start=0;pi$offset=0;pi$active=false;}
  if(!WorldHome.eligible(c)){pi$start=0;pi$offset=0;pi$active=false;pi$weatherTicks=field_4073;return delta;}
  long now=System.nanoTime();
  if(WorldHome.retained(c)){
   if(!pi$active){pi$active=true;pi$start=now;pi$base=(double)field_4073+pi$offset+delta;System.out.println("[PI Home Weather] independent precipitation clock started");}
   double time=pi$base+(now-pi$start)/50_000_000.0;
   pi$weatherTicks=(int)Math.floor(time);
   return (float)(time-Math.floor(time));
  }
  if(pi$active){
   double time=pi$base+(now-pi$start)/50_000_000.0;
   pi$offset=(int)Math.floor(time)-field_4073;
   pi$active=false;
   System.out.println("[PI Home Weather] returned to gameplay precipitation clock");
  }
  pi$weatherTicks=field_4073+pi$offset;
  return delta;
 }
 @ModifyArg(method="method_22714(Lnet/minecraft/class_765;FDDD)V",at=@At(value="INVOKE",target="Lnet/minecraft/class_638;method_8430(F)F"),index=0,require=1,remap=false)
 private float pi$preserveRainStrength(float delta){return pi$originalDelta;}
 @ModifyExpressionValue(method="method_22714(Lnet/minecraft/class_765;FDDD)V",at=@At(value="FIELD",target="Lnet/minecraft/class_761;field_4073:I",opcode=180),require=3,remap=false)
 private int pi$precipitationTicks(int original){return pi$weatherTicks;}
}
