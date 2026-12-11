package pi.terrainrestore;

import net.minecraft.*;
import org.joml.Quaternionf;
import com.mojang.blaze3d.systems.RenderSystem;

/** One encounter per visit to Options. The portrait is a bundled credit asset. */
public final class KotoPeek extends class_4185 {
    private static final String NAME="Koto_VA", LINE="I'm scared";
    private static final class_2960 PORTRAIT=class_2960.method_60654("pi_terrainrestore:textures/gui/koto_peek.png");
    private final long appeared=System.nanoTime();
    private final HoverSpring hover=new HoverSpring();
    private final Quaternionf turn=new Quaternionf();
    private long last=appeared,pressed;

    KotoPeek(int x,int y,int w,int h){
        super(x,y,w,h,class_2561.method_43470(NAME),b->((KotoPeek)b).start(),field_40754);
    }
    public static KotoPeek inCorner(KotoPeek existing,int w,int h){
        // Keep the entire hit area to the right of the centered Done button.
        int room=(w-200)/2-5;
        int available=Math.max(16,Math.min(48,room));
        if(existing==null)return new KotoPeek(w-available-3,h-43,available,43);
        existing.method_46421(w-available-3);existing.method_46419(h-43);existing.method_25358(available);
        return existing;
    }
    private void start(){
        if(pressed!=0)return;
        pressed=System.nanoTime();
        ProfileAchievements.award("koto_peek");
        field_22763=false;
    }
    private static float smooth(double t){float u=(float)Math.clamp(t,0,1);return u*u*(3-2*u);}
    private static float pop(double t){
        if(t<=0)return 0;
        return (float)(1-Math.exp(-11*t)*(Math.cos(15*t)+11.0/15*Math.sin(15*t)));
    }
    @Override protected void method_48579(class_332 ctx,int mx,int my,float delta){
        long now=System.nanoTime();
        double age=(now-appeared)*1e-9, dt=(now-last)*1e-9, sequence=pressed==0?-1:(now-pressed)*1e-9;
        last=now;
        if(sequence>=2.4){field_22764=false;return;}
        hover.step(pressed==0 && (field_22762||method_25370())?1:0,dt);
        int size=Math.min(34,method_25368()-2);
        float life=(float)Math.sin(age*2.15),rise=smooth((age-.12)/.5);
        float shy=smooth((sequence-1.17)/.17)*(1-smooth((sequence-1.96)/.25));
        float sink=smooth((sequence-1.93)/.47);
        float tap=sequence<0?0:(float)(Math.exp(-10*sequence)*Math.sin(25*sequence));
        float dx=(float)(2.1*shy*Math.sin(54*sequence)+.7*Math.sin(age*.85));
        float cx=method_46426()+method_25368()*.5f+dx;
        float bottom=method_46427()+method_25364();
        float top=bottom-size*.76f+(1-rise)*(size+18)+sink*(size+20)+life*.8f-(float)hover.value*2.5f;
        float angle=(float)(-.09+.024*Math.sin(age*1.6)+.06*shy*Math.sin(54*sequence));
        var m=ctx.method_51448();ctx.method_51452();m.method_22903();
        try{
            m.method_46416(cx,top+size*.7f,0);m.method_22907(turn.rotationZ(angle));
            m.method_22905(1+.075f*tap,1-.10f*tap,1);
            m.method_46416(-size/2f,-size*.7f,0);
            RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();ctx.method_51422(1,1,1,1);
            ctx.method_25293(PORTRAIT,0,0,size,size,0,0,256,256,256,256);ctx.method_51452();
        }finally{m.method_22909();}
        var font=class_310.method_1551().field_1772;
        float nameScale=Math.min(.69f,(method_25368()-2f)/(font.method_1727(NAME)+4));
        m.method_22903();
        try{
            m.method_46416(cx,top-8,0);m.method_22905(nameScale,nameScale,1);
            int half=(font.method_1727(NAME)+1)/2;
            ctx.method_25294(-half-2,-1,half+2,9,0x91081015);
            ctx.method_25303(font,NAME,-half,0,0xffedf5f2);ctx.method_51452();
        }finally{m.method_22909();}
        if(sequence>.13 && sequence<2.1){
            float show=pop(sequence-.13),fade=1-smooth((sequence-1.69)/.39);
            if(fade>.015f)bubble(ctx,font,cx-size*.22f,top-13,show,fade);
        }
    }
    private void bubble(class_332 ctx,class_327 font,float tipX,float tipY,float show,float fade){
        float width=font.method_1727(LINE)+16, height=22;
        var m=ctx.method_51448();m.method_22903();
        try{
            m.method_46416(tipX,tipY,0);
            float scale=(.65f+.35f*show)*(.92f+.08f*fade);
            m.method_22905(scale,scale,1);
            var box=new GuideOutline.Box(-width+8,-height-4,width,height,7,7);
            GuideOutline shape=new GuideOutline(ctx);
            float opacity=Math.min(1,show)*fade;
            shape.speechTail(-2,-4,opacity);
            shape.panel(box,opacity);ctx.method_51452();
            if(opacity>.025f)ctx.method_51433(font,LINE,Math.round(box.x())+8,Math.round(box.y())+7,GuideOutline.opacity(0xfff4f8fa,opacity),false);
            ctx.method_51452();
        }finally{m.method_22909();}
    }
}
