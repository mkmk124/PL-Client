package pi.terrainrestore;
import net.minecraft.*;
import java.util.*;
/** Send a user-written message only after an explicit Send click. */
public final class ReplyScreen extends class_437 {
 private final class_437 parent;
 private final DirectMessages.Contact contact;
 private class_342 input;
 private class_4185 send,open;
 private int x,y,w,h;
 private boolean widgetsOnly;
 private String detail="Write a message and press Send";
 private boolean pending;
 public ReplyScreen(class_437 parent,DirectMessages.Contact contact){super(class_2561.method_43470("Discord conversation"));this.parent=parent;this.contact=contact;}
 @Override protected void method_25426(){
  w=Math.min(340,field_22789-12);h=Math.min(160,field_22790-10);x=(field_22789-w)/2;y=(field_22790-h)/2;
  input=method_37063(new class_342(field_22793,x+8,y+65,w-16,20,class_2561.method_43470("Message")));
  input.method_1880(2000);
  send=method_37063(new DiscordActionButton(x+8,y+91,(w-20)/2,"Send",1,b->{
   String text=input.method_1882();if(text.isBlank()||pending)return;
   pending=true;detail="Sending to Discord...";
   if(!DiscordPresence.sendDm(contact.user(),text,ok->{
    pending=false;detail=ok?"Message sent":"Discord did not accept the message";
    if(ok){input.method_1852("");ProfileAchievements.award("dm_sent");}
   })){pending=false;detail="Messaging unavailable - check authorization";}
  }));
  open=method_37063(new DiscordActionButton(x+12+(w-20)/2,y+91,(w-20)/2,"Open Discord",0,b->DirectMessages.openDiscord(contact)));
  method_37063(new DiscordActionButton(x+8,y+h-25,w-16,"Back",0,b->method_25419()));
 }
 @Override public void method_25420(class_332 ctx,int mx,int my,float delta){if(!widgetsOnly)DiscordWallpaper.draw(ctx);}
 @Override public void method_25394(class_332 ctx,int mx,int my,float delta){
  method_25420(ctx,mx,my,delta);
  if(!LiquidGlass.draw(ctx,x,y,w,h,12,mx,my,0))DiscordGlass.draw(ctx,x,y,w,h,12,0);
  ctx.method_25300(field_22793,"Discord conversation",x+w/2,y+9,0xFFFFFFFF);
  ctx.method_51433(field_22793,DiscordProfile.fit(field_22793,"To: "+contact.name(),w-16),x+8,y+26,0xFFFFFFFF,false);
  ctx.method_51433(field_22793,DiscordProfile.fit(field_22793,contact.channel()!=0?"Open Discord to start a real private call.":"Open Discord for private calls.",w-16),x+8,y+39,0xFFCED0D2,false);
  ctx.method_51433(field_22793,DiscordProfile.fit(field_22793,detail,w-16),x+8,y+51,0xFFB5BAC1,false);
  send.field_22763=DiscordPresence.dmReady()&&!pending&&!input.method_1882().isBlank();
  input.method_1888(!pending);
  widgetsOnly=true;try{super.method_25394(ctx,mx,my,delta);}finally{widgetsOnly=false;}
 }
 @Override public boolean method_25421(){return true;}
 @Override public void method_25419(){field_22787.method_1507(parent);}
}
