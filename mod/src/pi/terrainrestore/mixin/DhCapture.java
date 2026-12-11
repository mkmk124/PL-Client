package pi.terrainrestore.mixin;
import java.util.*;
import java.nio.*;
import java.util.concurrent.CompletableFuture;
import com.seibel.distanthorizons.core.dataObjects.render.bufferBuilding.LodBufferContainer;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import com.seibel.distanthorizons.api.enums.rendering.EDhApiTerrainVertexFormat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pi.terrainrestore.Restore;
@Mixin(value=LodBufferContainer.class,remap=false)
public class DhCapture {
 @Inject(method="tryMakeAndUploadBuffersAsync",at=@At("HEAD"),require=1,remap=false)
 private static void pi$capture(long pos,IClientLevelWrapper level,ArrayList<ByteBuffer> a,ArrayList<ByteBuffer> b,ArrayList<ByteBuffer> c,EDhApiTerrainVertexFormat format,CallbackInfoReturnable<CompletableFuture<LodBufferContainer>> cir){
  try{var parts=new ArrayList<Restore.Part>();int group=0;for(var list:List.of(a,b,c)){int i=0;for(ByteBuffer buf:list)if(buf!=null)parts.add(new Restore.Part("group"+group+"-"+i++,new int[0],buf));group++;}Restore.capture("dh",pos+":"+format.name()+":"+level.getDhIdentifier(),parts);}catch(Exception ignored){}
 }
}