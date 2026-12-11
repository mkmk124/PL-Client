package pi.terrainrestore.mixin;

import java.util.Arrays;
import net.minecraft.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import pi.terrainrestore.OfficeScreen;

@Mixin(value=class_443.class, remap=false)
public abstract class FunkOptions {
    @ModifyArg(method="method_60325", at=@At(value="INVOKE",
        target="Lnet/minecraft/class_353;method_20408([Lnet/minecraft/class_7172;)V", ordinal=0), index=0)
    private class_7172<?>[] pl$addFunk(class_7172<?>[] volumes) {
        if (OfficeScreen.class.getResource("/assets/pi_terrainrestore/textures/office/office.png")==null)return volumes;
        var row = Arrays.copyOf(volumes, volumes.length + 1);
        class_443 owner = (class_443)(Object)this;
        row[volumes.length] = new class_7172<Integer>("options.pl.fnaf_funk", class_7172.method_42399(),
            (label,value) -> label.method_27661().method_27693(": " + value + "%"),
            new class_7172.class_7174(0,100,true), 0,
            value -> { if (value == 100) OfficeScreen.request(owner); });
        return row;
    }
}
