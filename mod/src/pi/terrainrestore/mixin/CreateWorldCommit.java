package pi.terrainrestore.mixin;
import net.minecraft.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pi.terrainrestore.WorldHome;
/** Delay the retained-world unload until the user actually commits creation. */
@Mixin(value=class_525.class,remap=false)
public abstract class CreateWorldCommit extends class_437 {
 protected CreateWorldCommit(class_2561 title){super(title);}
 @Shadow @Final @Mutable private class_437 field_3187;
 @Shadow private void method_2736(){throw new AssertionError();}
 @Unique private boolean pi$confirming;
 // This callback runs after the experimental-world prompt, for cold and retained launches alike.
 @Inject(method="method_41847",at=@At("HEAD"),require=1,remap=false)
 private void pi$beginAcceptedCreation(CallbackInfo ci){
  pi.terrainrestore.Transitions.beginCreationCommit(field_22787);
 }
 @Inject(method="method_2736()V",at=@At("HEAD"),cancellable=true,require=1,remap=false)
 private void pi$confirmCreate(CallbackInfo ci){
  var c=field_22787;
  if(!WorldHome.retained(c))return;
  ci.cancel();
  if(pi$confirming)return;
  pi$confirming=true;
  class_525 draft=(class_525)(Object)this;
  c.method_1507(new class_410(ok->{
   pi$confirming=false;
   if(!ok){
    c.method_1507(draft);
    System.out.println("[PI Create World] canceled unload; original creation draft retained");
    return;
   }
   pi.terrainrestore.Transitions.beginCreationCommit(c);
   if(!WorldHome.unload(c)||c.field_1687!=null){
    pi.terrainrestore.Transitions.release(c);
    c.method_1507(draft);
    System.err.println("[PI Create World] unload incomplete; creation not started");
    return;
   }
   field_3187=new class_526(new class_442(false));
   c.method_1507(draft);
   System.out.println("[PI Create World] retained world unloaded; submitting original creation draft");
   method_2736();
  },class_2561.method_43470("Unload retained world?"),class_2561.method_43470("Save and unload the current world to create, edit, recreate or delete worlds. Your saves are preserved unless you explicitly delete a world using Minecraft's normal controls."),class_2561.method_43470("Save and unload"),class_2561.method_43470("Cancel")));
 }
}
