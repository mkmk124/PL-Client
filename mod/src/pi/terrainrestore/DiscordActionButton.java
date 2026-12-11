package pi.terrainrestore;
import net.minecraft.*;
public final class DiscordActionButton extends class_4185 {
 private final int style;
 public DiscordActionButton(int x,int y,int w,String label,int style,class_4241 action){super(x,y,w,20,class_2561.method_43470(label),action,field_40754);this.style=style;}
 @Override protected void method_48579(class_332 ctx,int mx,int my,float delta){
  int color=!field_22763?0xFF383449:style==1?(field_22762?0xFF7280FA:0xFF5865F2):style==2?(field_22762?0xFF7F3338:0xFF523035):(field_22762?0xFF4A4466:0xFF38334E);
  int x=method_46426(),y=method_46427(),w=method_25368(),h=method_25364();
  int kind=!field_22763?4:style==2?3:style==1?2:1;
  if(!KirriTheme.button(ctx,x,y,w,h,field_22762,field_22763)&&!LiquidGlass.controls(ctx,java.util.List.of(new LiquidGlass.Control(x,y,w,h,7,field_22762&&field_22763?1:0,kind,0)),mx,my))
   DiscordProfile.rounded(ctx,x,y,w,h,7,color);
  ctx.method_25300(class_310.method_1551().field_1772,method_25369().getString(),method_46426()+method_25368()/2,method_46427()+6,field_22763?0xFFFFFF:0x9396A5);
 }
}
