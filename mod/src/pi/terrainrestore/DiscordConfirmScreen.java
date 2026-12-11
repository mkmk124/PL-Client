package pi.terrainrestore;
import net.minecraft.*;
/** Explicit user consent before leaving Minecraft or clearing a local connection. */
public final class DiscordConfirmScreen extends class_437 {
 private final class_437 parent;
 private final boolean unlink;
 private int x,y,w,h;
 private long opened;

 public DiscordConfirmScreen(class_437 parent,boolean unlink){super(class_2561.method_43470(unlink?"Unlink Discord?":"Connect to Discord"));this.parent=parent;this.unlink=unlink;}
 @Override protected void method_25426(){
  w=Math.min(282,field_22789-16);h=118;x=(field_22789-w)/2;y=Math.max(4,(field_22790-h)/2);opened=System.nanoTime();
  int bw=(w-30)/2;
  method_37063(new DiscordActionButton(x+12,y+h-30,bw,"Cancel",0,b->method_25419()));
  method_37063(new DiscordActionButton(x+18+bw,y+h-30,bw,unlink?"Unlink":"Continue",unlink?2:1,b->{
   var c=field_22787;c.method_1507(parent);
   if(unlink)DiscordProfile.disconnect(c);else DiscordProfile.connect(c);
  }));
 }
 @Override public void method_25420(class_332 ctx,int mx,int my,float delta){}
 @Override public void method_25394(class_332 ctx,int mx,int my,float delta){
  DiscordWallpaper.draw(ctx);
  ctx.method_25294(0,0,field_22789,field_22790,0xA0000000);
  double t=Math.min(1,(System.nanoTime()-opened)/300_000_000.0),q=t-1;
  float dy=(float)(18*(1-(1+1.3*q*q+2.3*q*q*q)));
  var m=ctx.method_51448();ctx.method_51452();m.method_22903();
  try{
   m.method_46416(0,dy,0);
   DiscordProfile.rounded(ctx,x,y,w,h,10,0xFF454864);
   DiscordProfile.rounded(ctx,x+1,y+1,w-2,h-2,9,0xFF222433);
   ctx.method_51433(field_22793,unlink?"Unlink Discord?":"Connect to Discord",x+12,y+12,0xFFFFFFFF,false);
   String[] lines=unlink?new String[]{"Remove your Discord account from PL client?","Your saved local connection will be cleared.","You can sign in again at any time."}:new String[]{"You will be redirected to Discord in your browser.","Authorize PL client, then return to Minecraft.","Your profile will connect automatically."};
   for(int i=0;i<lines.length;i++)ctx.method_51433(field_22793,DiscordProfile.fit(field_22793,lines[i],w-24),x+12,y+32+i*12,0xFFC5C7D4,false);
   super.method_25394(ctx,t<1?-10000:mx,t<1?-10000:my,delta);ctx.method_51452();
  }finally{m.method_22909();}
 }
 @Override public boolean method_25402(double mx,double my,int button){if(System.nanoTime()-opened<300_000_000L)return true;return super.method_25402(mx,my,button);}
 @Override public boolean method_25421(){return true;}
 @Override public void method_25419(){field_22787.method_1507(parent);}
}
