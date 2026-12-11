package pi.terrainrestore;
import net.minecraft.*;
import java.util.*;
public final class WorldPeersScreen extends class_437{
 private final class_437 parent;
 private class_4185 share,prev,next;
 private int x,y,w,h,page;
 private boolean widgetsOnly;
 public WorldPeersScreen(class_437 parent){super(class_2561.method_43470("PL World Players"));this.parent=parent;}
 @Override protected void method_25426(){
  w=Math.min(340,field_22789-12);h=Math.min(264,field_22790-10);x=(field_22789-w)/2;y=(field_22790-h)/2;
  share=method_37063(new DiscordActionButton(x+8,y+65,w-16,"Discord matching: OFF",1,b->WorldPeers.toggle()));
  prev=method_37063(new DiscordActionButton(x+8,y+h-25,30,"<",0,b->page=Math.max(0,page-1)));
  next=method_37063(new DiscordActionButton(x+42,y+h-25,30,">",0,b->page++));
  method_37063(new DiscordActionButton(x+w-70,y+h-25,62,"Done",0,b->method_25419()));
 }
 @Override public void method_25420(class_332 ctx,int mx,int my,float delta){if(!widgetsOnly)DiscordWallpaper.draw(ctx);}
 @Override public void method_25394(class_332 ctx,int mx,int my,float delta){
  method_25420(ctx,mx,my,delta);
  if(!LiquidGlass.draw(ctx,x,y,w,h,12,mx,my,0))DiscordGlass.draw(ctx,x,y,w,h,12,0);
  ctx.method_25300(field_22793,"PL World Players",x+w/2,y+9,0xFFFFFFFF);
  String[] lines={WorldPeers.supported()?"Compatible host detected":"No compatible discovery host", "Optional: share a session fingerprint for friend matching.", "Known friends may recognize you. Not identity verification."};
  for(int i=0;i<lines.length;i++)ctx.method_51433(field_22793,DiscordProfile.fit(field_22793,lines[i],w-16),x+8,y+25+i*12,0xFFCED0D2,false);
  share.field_22763=WorldPeers.supported()&&DiscordProfile.profile()!=null;
  share.method_25355(class_2561.method_43470(WorldPeers.sharing()?"Discord matching: ON (this session)":"Discord matching: OFF"));
  var net=field_22787.method_1562();var list=new ArrayList<class_640>();
  if(net!=null)for(var id:net.method_31363()){var info=net.method_2871(id);if(info!=null)list.add(info);}
  list.sort(Comparator.comparing(p->p.method_2966().getName(),String.CASE_INSENSITIVE_ORDER));
  int rows=Math.max(1,(h-117)/29),pages=Math.max(1,(list.size()+rows-1)/rows);page=Math.min(page,pages-1);
  for(int i=0;i<rows&&page*rows+i<list.size();i++){
   var info=list.get(page*rows+i);UUID id=info.method_2966().getId();var friend=WorldPeers.match(id);int yy=y+92+i*29;
   DiscordProfile.rounded(ctx,x+7,yy,w-14,26,6,0x403C4044);
   if(friend!=null){SocialExtras.avatar(ctx,friend,x+11,yy+3,20);int color=DiscordPresence.colorFor(friend.status());
    if(!LiquidGlass.controls(ctx,List.of(new LiquidGlass.Control(x+25,yy+16,8,8,4,1,20+friend.status(),color)),-10000,-10000))DiscordProfile.rounded(ctx,x+25,yy+16,8,8,4,color);
   }else ctx.method_25300(field_22793,WorldPeers.installed(id)?"PL":"MC",x+21,yy+9,WorldPeers.installed(id)?0xFF80D8BC:0xFFCED0D2);
   String name=friend==null?info.method_2966().getName():WorldPeers.safeName(friend.name())+" ["+info.method_2966().getName()+"]";
   ctx.method_51433(field_22793,DiscordProfile.fit(field_22793,name,w-43),x+37,yy+3,0xFFFFFFFF,false);
   String label=friend==null?WorldPeers.label(id):"Discord friend match - "+DiscordPresence.labelFor(friend.status());
   ctx.method_51433(field_22793,DiscordProfile.fit(field_22793,label,w-43),x+37,yy+14,friend!=null?0xFF80D8BC:0xFFB5BAC1,false);
  }
  prev.field_22763=page>0;next.field_22763=page+1<pages;
  ctx.method_25300(field_22793,(page+1)+" / "+pages,x+w/2,y+h-18,0xFFCED0D2);
  widgetsOnly=true;try{super.method_25394(ctx,mx,my,delta);}finally{widgetsOnly=false;}
 }
 @Override public boolean method_25421(){return true;}
 @Override public void method_25419(){field_22787.method_1507(parent);}
}
