package pi.terrainrestore;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.*;

/** The office runs entirely inside the options screen lifecycle. */
public final class OfficeScreen extends class_437 {
    private enum Phase { TEAR, OFFICE, DOOR, SCARE, RETURN }
    private static final String[] ART = {"office","left_light","right_light","bonnie","left_door",
        "right_door","panels","fan","scare0","scare1"};
    private static final class_2960[] art = new class_2960[ART.length];
    static {
        for (int i=0;i<art.length;i++)
            art[i]=class_2960.method_60654("pi_terrainrestore:textures/office/"+ART[i]+".png");
    }
    private static final class_2960 SNAP = class_2960.method_60654("pi_terrainrestore:dynamic/office_menu");
    private static class_443 requested;
    private final class_443 parent;
    private final int captureW,captureH;
    private Phase phase=Phase.TEAR;
    private long started,lastFrame,fanDue,lampDue;
    private double pan=.5;
    private int lamp;
    private final List<class_1109> voices=new ArrayList<>();
    private class_1109 lampSound, revealSound, honkSound;

    public static void request(class_443 owner){
        if(class_310.method_1551().field_1755==owner) requested=owner;
    }

    public static void afterMenuRender(class_437 rendered,class_332 ctx){
        if(requested==null)return;
        var client=class_310.method_1551();
        if(client.field_1755!=requested){requested=null;return;}
        if(rendered!=requested)return;
        class_443 parent=requested;requested=null;
        ctx.method_51452();
        var image=class_318.method_1663(client.method_1522());
        var scene=new OfficeScreen(parent,image.method_4307(),image.method_4323());
        client.method_1531().method_4616(SNAP,new class_1043(image));
        client.method_1507(scene);
    }

    private OfficeScreen(class_443 parent,int w,int h){
        super(class_2561.method_43470("FNAF Funk"));
        this.parent=parent;captureW=w;captureH=h;
    }

    private class_1109 sound(String name,float volume){
        var id=class_2960.method_60654("pi_terrainrestore:office_"+name);
        var voice=class_1109.method_4757(class_3414.method_47908(id),1f,volume);
        field_22787.method_1483().method_4873(voice);
        voices.removeIf(v->!field_22787.method_1483().method_4877(v));
        voices.add(voice);
        return voice;
    }
    private class_1109 ambience;
    private int ambienceRetry;
    private void startAmbience() {
        var id=class_2960.method_60654("pi_terrainrestore:office_ambience");
        ambience=new class_1109(id,class_3419.field_15256,.52f,1f,class_1113.method_43221(),true,0,
            class_1113.class_1114.field_5478,0,0,0,true);
        field_22787.method_1483().method_4873(ambience);
        ambienceRetry=40;
    }
    @Override protected void method_25426() {
        super.method_25426();
        ((OfficeAudio)(Object)field_22787.method_1483()).pl$officeMix(true);
        if(ambience==null)startAmbience();
    }
    @Override public void method_25393() {
        super.method_25393();
        if(--ambienceRetry>0)return;
        ambienceRetry=40;
        if(field_22787.method_18506()==null && field_22787.field_1690.method_1630(class_3419.field_15256)>0
                && !field_22787.method_1483().method_4877(ambience))startAmbience();
    }
    private void stop(class_1109 sound){
        if(sound!=null)field_22787.method_1483().method_4870(sound);
    }
    private void silence(){
        for(var voice:voices)stop(voice);
        voices.clear();lampSound=null;revealSound=null;
    }
    private void phase(Phase next,long now){phase=next;started=now;}
    private double scale(){return Math.max(field_22790/720.0,field_22789/1280.0);}
    private double camera(){return Math.max(0,1600-field_22789/scale())*pan;}
    private double top(){return (field_22790-720*scale())*.5;}
    private static double clamp(double x){return Math.max(0,Math.min(1,x));}
    private static double ease(double x){x=clamp(x);return x*x*(3-2*x);}

    private void lights(int side,long now){
        stop(lampSound);lampSound=null;
        lamp=lamp==side?0:side;
        if(lamp!=0){lampSound=sound("lamp",.20f);lampDue=now+8_630_000_000L;}
    }
    @Override public boolean method_25402(double mx,double my,int button){
        if(button!=0||phase!=Phase.OFFICE)return false;
        double x=mx/scale()+camera(),y=(my-top())/scale();
        // The back wall is 1600 x 720. Match the nose in the original poster after inverse camera projection.
        double nx=(x-679.0)/10.0, ny=(y-239.0)/8.0;
        if(nx*nx+ny*ny<=1.0){
            stop(honkSound);honkSound=sound("honk",.64f);ProfileAchievements.award("office_honk");return true;
        }
        int side=(x>=10&&x<=76)?1:(x>=1525&&x<=1594)?2:0;
        if(side==0||y<261||y>450)return false;
        long now=System.nanoTime();
        if(y>=354) lights(side,now);
        else if(side==2) sound("jam",.47f);
        else{
            if(lamp!=1){stop(lampSound);lampSound=null;}
            lamp=1;sound("door",.55f);phase(Phase.DOOR,now);
        }
        return true;
    }

    private void sprite(class_332 ctx,int index,int x,int y,int w,int h,int cw,int ch,int cols,int rows,int frame){
        ctx.method_25293(art[index],x,y,w,h,(frame%cols)*cw,(frame/cols)*ch,cw,ch,cols*cw,rows*ch);
    }
    private void room(class_332 ctx,long now,double age){
        var m=ctx.method_51448();m.method_22903();
        try{
            double z=scale();
            m.method_46416((float)(-camera()*z),(float)top(),0);
            m.method_22905((float)z,(float)z,1);
            if(phase==Phase.SCARE || (phase==Phase.RETURN && scareOnReturn)){
                int frame=phase==Phase.RETURN?10:Math.min(10,(int)(age*15.0));
                sprite(ctx,8+frame/6,0,0,1600,720,800,360,2,3,frame%6);
            }else{
                int bg=phase==Phase.DOOR?3:lamp==1?1:lamp==2?2:0;
                sprite(ctx,bg,0,0,1600,720,1600,720,1,1,0);
                sprite(ctx,7,780,302,138,196,138,196,3,1,(int)((now/85_000_000L)%3));
                int door=phase==Phase.DOOR?14-(int)Math.min(14,age*33):14;
                sprite(ctx,4,71,0,223,720,223,720,5,3,door);
                sprite(ctx,5,1264,0,248,720,248,720,1,1,0);
                sprite(ctx,6,0,225,92,247,92,247,4,2,(phase==Phase.DOOR?0:1)+(lamp==1?2:0));
                sprite(ctx,6,1512,225,92,247,92,247,4,2,5+(lamp==2?2:0));
            }
        }finally{m.method_22909();}
    }

    // Sample the real options framebuffer in two ragged halves. Neighbouring strips
    // share source boundaries even when the window size or GUI scale changes.
    private void strip(class_332 ctx,int x0,int x1,int y0,int y1,int dx,int dy){
        int w=field_22789,h=field_22790;
        int u0=Math.round(x0*(float)captureW/w),u1=Math.round(x1*(float)captureW/w);
        int v0=Math.round(y0*(float)captureH/h),v1=Math.round(y1*(float)captureH/h);
        ctx.method_25293(SNAP,x0+dx,y0+dy,x1-x0,y1-y0,u0,v0,u1-u0,v1-v0,captureW,captureH);
    }
    private void tear(class_332 ctx,double progress){
        int w=field_22789,h=field_22790,rows=32;
        for(int i=0;i<rows;i++){
            int y0=i*h/rows,y1=(i+1)*h/rows;if(y1==y0)continue;
            double pos=(i+.5)/rows;
            int edge=(int)(w*(.50+.035*Math.sin(i*.72)+.012*Math.cos(i*2.7)));
            double move=ease(progress*1.23-pos*.20);
            int dx=(int)Math.round((w*.68+18)*move);
            int dy=(int)Math.round((pos-.68)*h*.16*move);
            strip(ctx,0,edge,y0,y1,-dx,dy);strip(ctx,edge,w,y0,y1,dx,-dy);
        }
    }

    private boolean scareOnReturn;
    private void returning(long now){
        if(phase==Phase.RETURN)return;
        scareOnReturn=phase==Phase.SCARE;silence();phase(Phase.RETURN,now);
    }
    @Override public void method_25419(){returning(System.nanoTime());}

    @Override public void method_25394(class_332 ctx,int mx,int my,float delta){
        if(lastFrame==0){
            for(var id:art)field_22787.method_1531().method_4619(id);
            lastFrame=System.nanoTime();if(started==0)started=lastFrame;
        }
        long now=System.nanoTime();
        double dt=Math.min(.12,(now-lastFrame)*1e-9);lastFrame=now;
        double age=(now-started)*1e-9;
        if(phase==Phase.TEAR && age>=.60){phase(Phase.OFFICE,now);ProfileAchievements.award("office_entry");age=0;}
        if(phase==Phase.OFFICE || phase==Phase.DOOR){
            double target=phase==Phase.DOOR?0:clamp((mx/(double)field_22789-.24)/.52);
            pan+=(target-pan)*(-Math.expm1(-7.5*dt));
            if(now>=fanDue){sound("fan",.20f);fanDue=now+9_590_000_000L;}
            if(lamp!=0 && lampSound!=null && now>=lampDue){lampSound=sound("lamp",.20f);lampDue=now+8_630_000_000L;}
            if(phase==Phase.DOOR && age>=.36 && revealSound==null)revealSound=sound("reveal",.34f);
            if(phase==Phase.DOOR && age>=1.12){
                silence();sound("scare",.47f);phase(Phase.SCARE,now);age=0;
            }
        }
        if(phase==Phase.SCARE && age>=.80){ProfileAchievements.award("office_bonnie");returning(now);age=0;}
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();ctx.method_51422(1,1,1,1);
        room(ctx,now,age);
        if(phase==Phase.TEAR)tear(ctx,age/.60);
        if(phase==Phase.RETURN){
            tear(ctx,1-clamp(age/.52));
            if(age>=.52){ctx.method_51452();field_22787.method_1507(parent);}
        }
    }
    @Override public void method_25432(){
        try {stop(ambience);ambience=null;silence();}
        finally {
            ((OfficeAudio)(Object)field_22787.method_1483()).pl$officeMix(false);
            field_22787.method_1531().method_4615(SNAP);super.method_25432();
        }
    }
}
