package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import pi.terrainrestore.WorldHome;
@Mixin(value=class_1144.class,remap=false)
public class HomeAudio implements pi.terrainrestore.OfficeAudio {
 @org.spongepowered.asm.mixin.Shadow @org.spongepowered.asm.mixin.Final private class_1140 field_5590;
 @Override public void pl$officeMix(boolean active){((pi.terrainrestore.OfficeAudio)(Object)field_5590).pl$officeMix(active);}

 @ModifyVariable(method="method_18670(Z)V",at=@At("HEAD"),argsOnly=true,ordinal=0,require=1,remap=false)
 private boolean pi$audioTick(boolean paused){return paused&&!WorldHome.retained(class_310.method_1551());}
}