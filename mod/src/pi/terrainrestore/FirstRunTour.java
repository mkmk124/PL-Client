package pi.terrainrestore;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.*;
import pi.terrainrestore.GuideOutline.Box;
import static com.mojang.blaze3d.systems.RenderSystem.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/** A guided overlay over a single in-memory frame of the real, fully composed home menu. */
public final class FirstRunTour extends class_437 {
    private record Step(String title,String text,Box focus) {}
    private static final Path SEEN=FabricLoader.getInstance().getConfigDir().resolve("pl-menu-tour-v1.seen");
    private static boolean considered;
    private static long readySince;
    private final class_442 home;
    private final List<Step> steps=new ArrayList<>();
    private final int originalW,originalH;
    private final class_2960 image;
    private int index,previousIndex=-1,cardWidth;
    private long openedAt,lastFrame,changedAt,closingAt;
    private Box target,placement;
    private final SpringBox spotlight=new SpringBox(),panel=new SpringBox();
    private final HoverSpring pulse=new HoverSpring();
    private List<net.minecraft.class_5481> bodyLines=List.of(),oldLines=List.of();

    private static final class SpringBox {
        private final HoverSpring x=new HoverSpring(),y=new HoverSpring(),width=new HoverSpring(),height=new HoverSpring();
        private final HoverSpring rx=new HoverSpring(),ry=new HoverSpring();
        void reset(Box box){
            set(x,box.x());set(y,box.y());set(width,box.w());set(height,box.h());set(rx,box.rx());set(ry,box.ry());
        }
        private static void set(HoverSpring axis,float value){axis.value=value;axis.velocity=0;}
        Box advance(Box goal,double dt){
            x.step(goal.x(),dt,20,.82);y.step(goal.y(),dt,20,.82);
            width.step(goal.w(),dt,22,.71);height.step(goal.h(),dt,22,.71);
            rx.step(goal.rx(),dt,22,.76);ry.step(goal.ry(),dt,22,.76);
            return new Box((float)x.value,(float)y.value,(float)width.value,(float)height.value,(float)rx.value,(float)ry.value);
        }
    }
    private class_4185 previous,next,skip;
    private boolean released;

    private FirstRunTour(class_310 c,class_442 home,class_2960 image) {
        super(class_2561.method_43470("PL Client guide"));
        this.home=home;this.image=image;
        originalW=c.method_22683().method_4486();originalH=c.method_22683().method_4502();
        Box profile=ProfileIsland.guideBounds();
        Box play=button(home,"Play","menu.singleplayer"),mods=button(home,"Mods","modmenu.title");
        steps.add(new Step("Your Discord card","Select this card to link Discord. Your avatar, name and availability appear here. Linking is optional.",profile));
        steps.add(new Step("Your worlds","Play opens your world list. Create your first world here, or resume a world already prepared in the background.",play));
        steps.add(new Step("Choose a startup world","In the world list, hover a save and press Ctrl+P to pin it. On your next launch, PL Client prepares it behind this menu.",play));
        steps.add(new Step("Terrain archive","Exploring builds a local terrain archive, up to 8 GiB. Find storage usage and the clear control in Mods under PL Client.",mods));
        steps.add(new Step("Playing together","Multiplayer opens your server list. The Essential menu also offers Host, Social, Wardrobe, Pictures and account controls.",button(home,"","menu.multiplayer")));
        steps.add(new Step("Discord settings","Open Options, then Discord to manage your connection and social features. Press F1 on the main menu to replay this guide.",button(home,"","menu.options")));
    }

    private static Box button(class_442 home,String literal,String key) {
        var label=class_2561.method_43471(key);
        for(var child:home.method_25396()) if(child instanceof class_339 widget && widget.field_22764) {
            String text=widget.method_25369().getString();
            if(text.equals(label.getString()) || (!literal.isEmpty() && (text.equals(literal) || text.startsWith(literal+" ")))){
                if(widget instanceof GuideOutline.Target target && target.pl$guideFace()!=null)return target.pl$guideFace();
                int h=widget.method_25364(),radius=Math.min(6,h/2);
                return new Box(widget.method_46426(),widget.method_46427(),widget.method_25368(),h,radius,radius);
            }
        }
        return null;
    }

    private static boolean ready(class_310 c) {
        return c.field_1755 instanceof class_442 && c.method_18506()==null && StartupGlass.finished()
            && !MenuMotion.blocked(c) && !Transitions.quitVisual() && !StartupWorld.cover(c);
    }
    public static void tick(class_310 c) {
        if(considered)return;
        if(!ready(c)){readySince=0;return;}
        long now=System.nanoTime();
        if(readySince==0)readySince=now;
        if(now-readySince<1_200_000_000L)return;
        considered=true;
        if(Files.exists(SEEN)||DiscordProfile.hasSavedSession()||WorldHome.retained(c)||StartupWorld.pinned()!=null)return;
        open(c);
    }
    public static boolean open(class_310 c) {
        if(!ready(c))return false;
        considered=true;
        class_2960 id=null;
        try{
            var raw=class_318.method_1663(c.method_1522());
            int w=raw.method_4307(),h=raw.method_4323();
            double scale=Math.min(1,Math.sqrt((3840.0*2160)/(w*(double)h)));
            if(scale<1){
                try(var original=raw){
                    var small=new class_1011(original.method_4318(),Math.max(1,(int)(w*scale)),Math.max(1,(int)(h*scale)),false);
                    try{original.method_4300(0,0,w,h,small);}catch(RuntimeException e){small.close();throw e;}
                    raw=small;
                }
            }
            var tex=new class_1043(raw);
            try{id=c.method_1531().method_4617("pl_menu_guide",tex);tex.method_4527(true,false);}
            catch(RuntimeException e){tex.close();throw e;}
            c.method_1507(new FirstRunTour(c,(class_442)c.field_1755,id));
            System.out.println("[PL Guide] opened");return true;
        }catch(Exception e){
            if(id!=null)c.method_1531().method_4615(id);
            System.err.println("[PL Guide] could not open: "+e.getClass().getSimpleName());return false;
        }
    }

    @Override protected void method_25426(){
        skip=method_37063(new DiscordActionButton(0,0,45,"Skip",0,b->finish()));
        previous=method_37063(new DiscordActionButton(0,0,47,"Back",0,b->change(-1)));
        next=method_37063(new DiscordActionButton(0,0,56,"Next",1,b->change(1)));
        layout();
        long now=System.nanoTime();
        boolean opening=openedAt==0;
        if(opening)openedAt=now;
        lastFrame=now;
        panel.reset(opening?new Box(placement.x()+5,placement.y()+8,placement.w()-10,placement.h()-5,16,16):placement);
        if(target!=null)spotlight.reset(opening?target.grow(2.5f):target);
        moveButtons(placement);
    }
    private void change(int d){
        if(closingAt!=0 || index+d<0)return;
        if(index+d>=steps.size()){finish();return;}
        previousIndex=index;oldLines=bodyLines;index+=d;changedAt=System.nanoTime();
        boolean hadFocus=target!=null;
        layout();
        if(!hadFocus && target!=null)spotlight.reset(target);
        pulse.velocity=Math.clamp(pulse.velocity+76,-95,95);
    }
    private void layout(){
        Step step=steps.get(index);
        target=step.focus==null?null:step.focus.scale(field_22789/(float)originalW,field_22790/(float)originalH);
        cardWidth=Math.min(248,field_22789-12);
        bodyLines=field_22793.method_1728(class_2561.method_43470(step.text),cardWidth-20);
        int h=68+bodyLines.size()*10;
        float center=target==null?field_22789*.5f:target.centerX();
        float x=Math.clamp(center-cardWidth/2f,6f,Math.max(6f,field_22789-cardWidth-6f));
        float below=target==null?(field_22790-h)*.5f:target.y()+target.h()+13;
        float y=below+h<=field_22790-4?below:(target==null?4:target.y()-h-13);
        placement=new Box(x,Math.clamp(y,4f,Math.max(4f,field_22790-h-4f)),cardWidth,h,13,13);
        previous.field_22763=index>0;
        next.method_25355(class_2561.method_43470(index==steps.size()-1?"Finish":"Next"));
    }
    private void moveButtons(Box surface){
        int left=Math.round(surface.x()),right=Math.round(surface.x()+surface.w()),y=Math.round(surface.y()+surface.h())-26;
        skip.method_46421(left+8);skip.method_46419(y);
        previous.method_46421(right-116);previous.method_46419(y);
        next.method_46421(right-64);next.method_46419(y);
    }
    private static float ease(double t){float u=(float)Math.clamp(t,0,1);return u*u*(3-2*u);}
    private void menuFrame(class_332 ctx,float alpha){
        ctx.method_51452();enableBlend();defaultBlendFunc();ctx.method_51422(1,1,1,alpha);
        try{ctx.method_25293(image,0,0,field_22789,field_22790,0,0,1,1,1,1);ctx.method_51452();}
        finally{ctx.method_51422(1,1,1,1);}
    }
    @Override public void method_25420(class_332 ctx,int x,int y,float delta){}
    @Override public void method_25394(class_332 ctx,int mx,int my,float delta){
        long now=System.nanoTime();
        double dt=Math.max(0,(now-lastFrame)*1e-9);lastFrame=now;
        Box focus=target==null?null:spotlight.advance(target,dt);
        Box base=panel.advance(placement,dt);
        pulse.step(0,dt);
        float bounce=(float)pulse.value;
        float exit=closingAt==0?0:ease((now-closingAt)/145_000_000.0);
        Box card=new Box(base.x()-bounce,base.y()+bounce*.5f+exit*5,base.w()+bounce*2,base.h()-bounce,13,13);
        menuFrame(ctx,1);
        GuideOutline outline=new GuideOutline(ctx);
        outline.spotlight(field_22789,field_22790,focus,1);
        outline.leader(focus,card,1);
        outline.panel(card,1);
        ctx.method_51452();
        moveButtons(card);
        float page=previousIndex<0?1:(float)Math.clamp((now-changedAt)/165_000_000.0,0,1);
        boolean outgoing=previousIndex>=0 && page<.42f;
        int which=outgoing?previousIndex:index;
        float ink=outgoing?1-ease(page/.42):ease((page-.42)/.58);
        if(ink>.02f){
            int x=Math.round(card.x())+10,y=Math.round(card.y());
            var matrices=ctx.method_51448();matrices.method_22903();
            try{
                matrices.method_46416(card.x()-Math.round(card.x()),card.y()-Math.round(card.y())+(outgoing?-2:3)*(1-ink),0);
                ctx.method_51433(field_22793,"PL CLIENT GUIDE   "+(which+1)+" / "+steps.size(),x,y+8,GuideOutline.opacity(0xff99d9c5,ink),false);
                ctx.method_51433(field_22793,steps.get(which).title,x,y+23,GuideOutline.opacity(0xfff4f8fa,ink),false);
                y+=37;
                for(var line:outgoing?oldLines:bodyLines){
                    ctx.method_51430(field_22793,line,x,y,GuideOutline.opacity(0xffd0dbdf,ink),false);y+=10;
                }
            }finally{matrices.method_22909();}
        }
        super.method_25394(ctx,mx,my,delta);
        float opacity=ease((now-openedAt)/170_000_000.0)*(1-exit);
        if(opacity<.999f)menuFrame(ctx,1-opacity);
    }
    @Override public void method_25393(){
        if(closingAt!=0 && System.nanoTime()-closingAt>=145_000_000L)field_22787.method_1507(home);
    }
    private void finish(){
        if(closingAt!=0)return;
        closingAt=System.nanoTime();
        try{Files.createDirectories(SEEN.getParent());Files.writeString(SEEN,"1\n");}
        catch(java.io.IOException e){System.err.println("[PL Guide] unable to save completion");}
    }
    @Override public void method_25419(){finish();}
    @Override public boolean method_25404(int key,int scan,int mods){
        if(key==262){change(1);return true;}
        if(key==263){change(-1);return true;}
        return super.method_25404(key,scan,mods);
    }
    @Override public boolean method_25421(){return true;}
    @Override public void method_25432(){
        if(!released){field_22787.method_1531().method_4615(image);released=true;}
        super.method_25432();
    }
}