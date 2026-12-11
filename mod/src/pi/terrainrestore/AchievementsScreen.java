package pi.terrainrestore;
import net.minecraft.*;
public final class AchievementsScreen extends class_437 {
 private final class_437 parent;
 private class_4185 prev,next;
 private int x,y,w,h,rows,page;
 private boolean widgetsOnly;
 public AchievementsScreen(class_437 parent){super(class_2561.method_43470("PI Achievements"));this.parent=parent;}
 @Override protected void method_25426(){
  w=Math.min(328,field_22789-12);h=Math.min(280,field_22790-10);x=(field_22789-w)/2;y=(field_22790-h)/2;
  rows=Math.max(1,(h-67)/30);page=0;
  prev=method_37063(new DiscordActionButton(x+8,y+h-25,30,"<",0,b->page=Math.max(0,page-1)));
  next=method_37063(new DiscordActionButton(x+42,y+h-25,30,">",0,b->page++));
  method_37063(new DiscordActionButton(x+w-70,y+h-25,62,"Done",0,b->method_25419()));
 }
 @Override public void method_25420(class_332 ctx,int mx,int my,float delta){if(!widgetsOnly)DiscordWallpaper.draw(ctx);}
 @Override public void method_25394(class_332 ctx,int mx,int my,float delta){
  method_25420(ctx,mx,my,delta);
  if(!LiquidGlass.draw(ctx,x,y,w,h,12,mx,my,0))DiscordGlass.draw(ctx,x,y,w,h,12,0);
  ctx.method_25300(field_22793,"PI Profile Achievements",x+w/2,y+9,0xFFFFFFFF);
  int count=ProfileAchievements.count(),total=ProfileAchievements.ALL.size();
  ctx.method_25300(field_22793,count+" / "+total+" unlocked - Local badges",x+w/2,y+22,0xFFCED0D2);
  int pages=(total+rows-1)/rows;page=Math.max(0,Math.min(pages-1,page));
  for(int i=0;i<rows&&page*rows+i<total;i++){
   var a=ProfileAchievements.ALL.get(page*rows+i);boolean earned=ProfileAchievements.has(a.id());int yy=y+37+i*30;
   DiscordProfile.rounded(ctx,x+7,yy,w-14,27,6,earned?0x464E4935:0x303C4044);
   if(earned)SoftGlow.draw(ctx,x+20,yy+13,22,0xFFFFCF65,.65f);
   a.draw(ctx,x+12,yy+5);
   if(earned){
    DiscordProfile.rounded(ctx,x+23,yy+15,8,8,3,0xFF30553E);
    ctx.method_25294(x+24,yy+18,x+26,yy+20,0xFF9CEAB1);
    ctx.method_25294(x+26,yy+17,x+28,yy+19,0xFF9CEAB1);
    ctx.method_25294(x+28,yy+16,x+30,yy+18,0xFF9CEAB1);
   }
   ctx.method_51433(field_22793,DiscordProfile.fit(field_22793,a.title(),w-42),x+34,yy+4,earned?0xFFFFE6B1:0xFFCED0D2,false);
   ctx.method_51433(field_22793,DiscordProfile.fit(field_22793,a.description(),w-42),x+34,yy+15,0xFFB5BAC1,false);
  }
  prev.field_22763=page>0;next.field_22763=page+1<pages;
  ctx.method_25300(field_22793,(page+1)+" / "+pages,x+w/2,y+h-18,0xFFCED0D2);
  widgetsOnly=true;try{super.method_25394(ctx,mx,my,delta);}finally{widgetsOnly=false;}
 }
 @Override public boolean method_25421(){return true;}
 @Override public void method_25419(){field_22787.method_1507(parent);}
}
