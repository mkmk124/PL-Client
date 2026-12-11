package pi.terrainrestore;
import net.minecraft.*;
import java.util.Locale;
public final class ArchiveScreen extends class_437 {
 private final class_437 parent;
 private class_4185 clear;
 private int start;
 public ArchiveScreen(class_437 parent){super(class_2561.method_43470("PI Terrain Restore - Settings"));this.parent=parent;}
 @Override protected void method_25426(){
  start=Math.max(30,field_22790/2-55);
  int w=Math.min(240,field_22789-20),x=(field_22789-w)/2;
  clear=method_37063(class_4185.method_46430(class_2561.method_43470("Clear terrain archive..."),b->confirm()).method_46434(x,start+65,w,20).method_46431());
  clear.field_22763=!ArchiveControl.clearing();
  method_37063(class_4185.method_46430(class_2561.method_43471("gui.done"),b->method_25419()).method_46434(x,start+92,w,20).method_46431());
 }
 @Override public void method_25394(class_332 ctx,int mx,int my,float delta){
  method_25420(ctx,mx,my,delta);super.method_25394(ctx,mx,my,delta);
  ctx.method_25300(field_22793,"PI Terrain Restore - Settings",field_22789/2,start-22,0xFFFFFF);
  String p=StartupWorld.pinned();
  ctx.method_25300(field_22793,p==null?"Startup world: Not selected":"Startup world: "+p,field_22789/2,start, p==null?0xCCCCCC:0xFFFFC83D);
  ctx.method_25300(field_22793,String.format(Locale.ROOT,"Terrain archive: %.2f / 8.00 GiB",Restore.archiveBytes.get()/1073741824.0),field_22789/2,start+14,0xDDDDDD);
  ctx.method_25300(field_22793,"Hover a world and press Ctrl+P to select it.",field_22789/2,start+28,0xAAAAAA);
  ctx.method_25300(field_22793,ArchiveControl.status(),field_22789/2,start+45,0xDDDDDD);
  if(clear!=null)clear.field_22763=!ArchiveControl.clearing();
 }
 @Override public boolean method_25421(){return true;}
 @Override public void method_25419(){field_22787.method_1507(parent);}
 private void confirm(){
  var c=field_22787;
  c.method_1507(new class_410(ok->{if(ok)ArchiveControl.start(c,this);else c.method_1507(this);},
   class_2561.method_43470("Clear the preloaded terrain archive?"),
   class_2561.method_43470("Minecraft will safely save and unload your current singleplayer world, return to its normal home screen, remove the preferred startup world and delete this mod's generated terrain archive. Your worlds, inventory, player data and builds will NOT be deleted. Select a preferred world with Ctrl+P again to enable startup loading."),
   class_2561.method_43470("Save, unload and clear"),class_2561.method_43470("Cancel")));
 }
}