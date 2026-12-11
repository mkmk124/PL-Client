package pi.terrainrestore.mixin;

import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.config.types.ConfigEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;
import pi.terrainrestore.ClientRenderDefaults;

/** Define the release radius before DH builds either its file defaults or its settings screen. */
@Mixin(value=Config.Client.Advanced.Graphics.Quality.class,remap=false)
public abstract class ClientLodRadius {
    @Redirect(method="<clinit>", remap=false, require=1, allow=1,
        slice=@Slice(to=@At(value="FIELD", target="Lcom/seibel/distanthorizons/core/config/Config$Client$Advanced$Graphics$Quality;lodChunkRenderDistanceRadius:Lcom/seibel/distanthorizons/core/config/types/ConfigEntry;")),
        at=@At(value="INVOKE", target="Lcom/seibel/distanthorizons/core/config/types/ConfigEntry$Builder;build()Lcom/seibel/distanthorizons/core/config/types/ConfigEntry;"))
    private static ConfigEntry<Integer> pi$fixedLodRadius(ConfigEntry.Builder<Integer> builder){
        int radius=ClientRenderDefaults.LOD_CHUNK_RADIUS;
        ConfigEntry<Integer> entry=builder.setMinDefaultMax(radius,radius,radius)
                .comment("PL Client sets this LOD radius to "+radius+" chunks.")
                .setUseApiOverwrite(false).build();
        entry.setMcVersionOverrideValue(radius);
        return entry;
    }
}
