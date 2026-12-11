package pi.terrainrestore;
import net.minecraft.*;
/** Explicit opt-in; authorization happens in the official Discord browser flow. */
public final class DirectMessageScreen extends class_437 {
 private final class_437 parent;
 private class_4185 connect,alerts,preview,inbox,copy;
 private int x,y,w,h;
 private boolean widgetsOnly;
 public DirectMessageScreen(class_437 parent){super(class_2561.method_43470("Discord DM notifications"));this.parent=parent;}
 @Override protected void method_25426(){
  w=Math.min(316,field_22789-12);h=Math.min(234,field_22790-10);x=(field_22789-w)/2;y=(field_22790-h)/2;
  connect=method_37063(new DiscordActionButton(x+8,y+68,w-16,"Enable DM notifications",1,b->{if(DiscordProfile.authorizing())DiscordProfile.cancelSignIn();else if(!DiscordProfile.busy())DiscordProfile.connect(field_22787,true);}));
  alerts=method_37063(new DiscordActionButton(x+8,y+94,w-16,"DM notifications",1,b->DirectMessages.toggle()));
  copy=method_37063(new DiscordActionButton(x+8,y+94,w-16,"Copy authorization link",0,b->DiscordProfile.copyAuthorization(field_22787)));
  preview=method_37063(new DiscordActionButton(x+8,y+120,w-16,"Show message text",0,b->DirectMessages.togglePreview()));
  inbox=method_37063(new DiscordActionButton(x+8,y+145,w-16,"Open inbox / reply",1,b->field_22787.method_1507(new InboxScreen(this))));
  method_37063(new DiscordActionButton(x+8,y+h-25,w-16,"Done",0,b->method_25419()));
 }
 @Override public void method_25420(class_332 ctx,int mx,int my,float delta){if(!widgetsOnly)DiscordWallpaper.draw(ctx);}
 @Override public void method_25394(class_332 ctx,int mx,int my,float delta){
  method_25420(ctx,mx,my,delta);
  if(!LiquidGlass.draw(ctx,x,y,w,h,12,mx,my,0))DiscordGlass.draw(ctx,x,y,w,h,12,0);
  ctx.method_25300(field_22793,"Discord direct messages",x+w/2,y+9,0xFFFFFFFF);
  String[] lines={"Receive incoming 1-to-1 Discord messages.","Authorize Discord communication access once.","No message text is saved or logged."};
  for(int i=0;i<lines.length;i++)ctx.method_51433(field_22793,DiscordProfile.fit(field_22793,lines[i],w-16),x+8,y+25+i*11,0xFFCED0D2,false);
  boolean authorized=DiscordProfile.communicationGranted();
  connect.method_25355(class_2561.method_43470(DiscordProfile.authorizing()?"Cancel authorization":DiscordProfile.busy()?"Connecting...":authorized?(DiscordPresence.dmReady()?"DM access connected":"DM access - connecting"):"Enable / authorize DM access"));
  connect.field_22763=DiscordProfile.authorizing()||(!authorized&&!DiscordProfile.busy());
  alerts.method_25355(class_2561.method_43470(DirectMessages.enabled()?"DM notifications: ON":"DM notifications: OFF"));
  preview.method_25355(class_2561.method_43470(DirectMessages.preview()?"Message previews: ON":"Message previews: OFF"));
  copy.field_22764=DiscordProfile.canCopyAuthorization();copy.field_22763=copy.field_22764;alerts.field_22764=!copy.field_22764;alerts.field_22763=authorized;preview.field_22763=authorized;inbox.field_22763=authorized;inbox.field_22764=h>=196;
  if(h>=210)ctx.method_51433(field_22793,DiscordProfile.fit(field_22793,authorized?"Messages received this session: "+DirectMessages.received():DiscordProfile.status(),w-16),x+8,y+172,0xFFB5BAC1,false);
  else if(!authorized)ctx.method_51433(field_22793,DiscordProfile.fit(field_22793,DiscordProfile.status(),w-16),x+8,y+146,0xFFB5BAC1,false);
  widgetsOnly=true;try{super.method_25394(ctx,mx,my,delta);}finally{widgetsOnly=false;}
 }
 @Override public boolean method_25421(){return true;}
 @Override public void method_25419(){field_22787.method_1507(parent);}
}
