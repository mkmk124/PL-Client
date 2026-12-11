package pi.terrainrestore;

import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.*;


/** Rendered over the normal startup splash. The underlying loader owns all timing. */
final class DeveloperIntro {
    private static final String[] ART = {"backdrop", "logo", "title", "developer", "credit"};
    private static final class_2960[] textures = new class_2960[ART.length];
    private static long start, previous, skippedAt;
    private static int frames;
    private static double maxGap;
    private static boolean done;
    private static IntroMusic music;

    private static void load(class_310 client) throws IOException {
        for (int i=0; i<ART.length; i++) {
            try (InputStream in=DeveloperIntro.class.getResourceAsStream("/assets/pi_terrainrestore/intro/"+ART[i]+".png")) {
                if (in==null) throw new IOException("Missing intro artwork: "+ART[i]);
                class_1043 texture=new class_1043(class_1011.method_4309(in));
                try {
                    textures[i]=client.method_1531().method_4617("pl_intro_"+ART[i],texture);
                    texture.method_4527(true,false);
                } catch (RuntimeException error) {texture.close();throw error;}
            }
        }
    }

    private static double smooth(double t) {
        t=Math.max(0,Math.min(1,t));
        return t*t*(3-2*t);
    }

    // Closed-form damped spring, sampled using elapsed wall time.
    private static double spring(double t) {
        t=Math.max(0,t);
        return 1-Math.exp(-7*t)*(Math.cos(10*t)+.7*Math.sin(10*t));
    }

    private static void layer(class_332 ctx,int index,double x,double y,double w,double h,double opacity) {
        if (opacity<=.003 || w<=0 || h<=0) return;
        var matrices=ctx.method_51448();
        matrices.method_22903();
        try {
            matrices.method_22904(x,y,0);
            matrices.method_22905((float)(w/256),(float)(h/256),1);
            ctx.method_51422(1,1,1,(float)opacity);
            ctx.method_25293(textures[index],0,0,256,256,0,0,1,1,1,1);
            ctx.method_51452();
        } finally {matrices.method_22909();}
    }

    static void draw(class_332 ctx,class_310 client,float parentAlpha) {
        if(done) return;
        try {
            if(start==0) {
                load(client);
                float volume = client.field_1690.method_1630(class_3419.field_15250)
                        * client.field_1690.method_1630(class_3419.field_15253);
                music=IntroMusic.prepare(volume);
                start=previous=System.nanoTime();
                music.start();
                System.out.println("[PL Intro] developer introduction started");
            }
            long now=System.nanoTime();
            double t=(now-start)*1e-9;
            maxGap=Math.max(maxGap,(now-previous)*1e-6);previous=now;frames++;
            if(skippedAt==0 && class_3675.method_15987(client.method_22683().method_4490(),256)) skippedAt=now;
            double played=music.playbackTime(now,t);
            double duration=music.duration();
            double fade=Math.min(.56,duration);
            double opacity=(1-smooth((played-duration+fade)/fade))*parentAlpha;
            if(skippedAt!=0) opacity*=1-smooth((now-skippedAt)/150_000_000.0);
            if(played>=duration || parentAlpha<=.003f || (skippedAt!=0 && now-skippedAt>=150_000_000L)) {
                finish(client);return;
            }
            int w=ctx.method_51421(),h=ctx.method_51443();
            double unit=Math.min(1.7,Math.min(w/360.0,h/226.0)),cx=w*.5,cy=h*.5;
            RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
            layer(ctx,0,0,0,w,h,opacity);
            double logoSpring=spring(t),side=64*unit*(.76+.24*logoSpring);
            layer(ctx,1,cx-side/2,cy-26*unit-side/2+12*unit*(1-logoSpring),side,side,opacity*smooth(t/.32));
            double title=smooth((t-.24)/.48);
            layer(ctx,2,cx-72*unit,cy+(9+6*(1-title))*unit,144*unit,31.68*unit,opacity*title);
            double avatar=spring(t-.65),d=23*unit*(.80+.20*avatar);
            layer(ctx,3,cx-55*unit-d/2,cy+(57+5*(1-avatar))*unit-d/2,d,d,opacity*smooth((t-.65)/.36));
            double credit=smooth((t-.86)/.48);
            layer(ctx,4,cx+(-43+5*(1-credit))*unit,cy+49.8*unit,108*unit,14.4*unit,opacity*credit);
        } catch (IOException|RuntimeException error) {
            System.err.println("[PL Intro] artwork unavailable: "+error.getClass().getSimpleName());
            finish(client);
        } finally {ctx.method_51422(1,1,1,1);}
    }

    static boolean needsPresentation() {return !done && start!=0;}
    static void finish(class_310 client) {
        if(done)return;
        done=true;
        if(music!=null) {
            try { music.close(); }
            finally { music=null; }
        }
        for(int i=0;i<textures.length;i++) if(textures[i]!=null) {
            client.method_1531().method_4615(textures[i]);textures[i]=null;
        }
        if(start!=0)System.out.println(String.format(java.util.Locale.ROOT,
            "[PL Intro] %s after %.2f s, %d draws, longest frame gap %.0f ms",
            skippedAt!=0?"skipped":"finished",(System.nanoTime()-start)*1e-9,frames,maxGap));
    }
}