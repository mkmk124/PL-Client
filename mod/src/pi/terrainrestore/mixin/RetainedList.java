package pi.terrainrestore.mixin;
import net.minecraft.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pi.terrainrestore.WorldHome;
@Mixin(value=class_528.class,remap=false)
public class RetainedList {
 @Inject(method="method_43462()Ljava/util/concurrent/CompletableFuture;",at=@At("RETURN"),cancellable=true,require=1,remap=false)
 private void pi$merge(CallbackInfoReturnable<CompletableFuture<List<class_34>>> cir){
  class_34 live=WorldHome.metadata();
  if(live==null)return;
  cir.setReturnValue(cir.getReturnValue().thenApply(entries->{
   ArrayList<class_34> result=new ArrayList<>(entries);
   result.removeIf(e->e.method_248().equals(live.method_248()));
   result.add(live);Collections.sort(result);
   System.out.println("[PI World Home] restored retained save to world list: "+live.method_248()+"; entries="+result.size());
   return result;
  }));
 }
}