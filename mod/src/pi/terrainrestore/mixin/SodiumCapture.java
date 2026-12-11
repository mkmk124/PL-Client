package pi.terrainrestore.mixin;
import java.util.*;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.*;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.tasks.ChunkBuilderMeshingTask;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.*;
import net.caffeinemc.mods.sodium.client.util.task.CancellationToken;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pi.terrainrestore.Restore;
@Mixin(value=ChunkBuilderMeshingTask.class,remap=false)
public class SodiumCapture {
 @Inject(method="execute(Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildContext;Lnet/caffeinemc/mods/sodium/client/util/task/CancellationToken;)Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/ChunkBuildOutput;",at=@At("RETURN"),require=1,remap=false)
 private void pi$capture(ChunkBuildContext ctx,CancellationToken cancel,CallbackInfoReturnable<ChunkBuildOutput> cir){
  try{var o=cir.getReturnValue();if(o==null)return;var parts=new ArrayList<Restore.Part>();var r=o.render;
   for(var e:o.meshes.entrySet()){var v=e.getValue();var p=e.getKey();String name=p==DefaultTerrainRenderPasses.SOLID?"solid":p==DefaultTerrainRenderPasses.CUTOUT?"cutout":p==DefaultTerrainRenderPasses.TRANSLUCENT?"translucent":"other";parts.add(new Restore.Part(name,v.getVertexSegments(),v.getVertexData().getDirectBuffer()));}
   Restore.capture("sodium",r.getChunkX()+":"+r.getChunkY()+":"+r.getChunkZ(),parts);
  }catch(Exception ignored){}
 }
}