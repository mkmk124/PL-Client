package pi.terrainrestore;
import net.minecraft.*;
/** Real native pressable widget, with branded visual and native keyboard/narration. */
public final class DiscordOptionsButton extends class_4185 {
 private static final class_2960 WORD=class_2960.method_60654("pi_terrainrestore:textures/gui/discord_white.png");
 public static int widthFor(int screenWidth){return Math.min(128,(screenWidth-200)/2-12);}
 public static void wordmark(class_332 ctx,int x,int y,int w,int h,float alpha){
  int width=Math.min(w-12,96);if(width<=0||h<=2)return;
  int height=Math.max(1,(int)Math.round(width*32.0/219));
  if(height>h-2){height=h-2;width=Math.max(1,(int)Math.round(height*219.0/32));}
  ctx.method_51452();ctx.method_51422(1,1,1,alpha);
  try{ctx.method_25293(WORD,x+(w-width)/2,y+(h-height)/2,width,height,0,0,219,32,219,32);ctx.method_51452();}
  finally{ctx.method_51422(1,1,1,1);}
 }
 @Override public void method_25306(){if(!ProfileMorph.suppress(class_310.method_1551().field_1755))super.method_25306();}
 public DiscordOptionsButton(int x,int y,int w,class_4241 action){super(x,y,w,20,class_2561.method_43470("Discord"),action,field_40754);}
 @Override protected void method_48579(class_332 ctx,int mx,int my,float delta){
  if(ProfileMorph.suppress(class_310.method_1551().field_1755))return; int x=method_46426(),y=method_46427(),w=method_25368();
  if(!KirriTheme.button(ctx,x,y,w,20,field_22762,field_22763))DiscordProfile.rounded(ctx,x,y,w,20,5,!field_22763?0xFF414458:field_22762?0xFF7280FA:0xFF5865F2);

  wordmark(ctx,x,y,w,20,1);
 }
}
