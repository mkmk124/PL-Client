package pi.terrainrestore;

import net.minecraft.*;
import java.io.InputStream;
import com.mojang.blaze3d.systems.RenderSystem;

/** Available during the initial resource reload as well as the no-world title. */
public final class MenuLandscape {
    private static class_2960 texture;
    private static int width, height;
    private static boolean attempted;

    private static class_2960 emblem;
    private static boolean triedEmblem;
    public static void mark(class_332 ctx, float alpha) {
        if (!triedEmblem) {
            triedEmblem = true;
            try (InputStream stream = MenuLandscape.class.getResourceAsStream("/assets/pi_terrainrestore/intro/logo.png")) {
                if (stream != null) {
                    var image = new class_1043(class_1011.method_4309(stream));
                    try {
                        emblem = class_310.method_1551().method_1531().method_4617("pl_loading_mark", image);
                        image.method_4527(true, false);
                    } catch (RuntimeException error) { image.close(); throw error; }
                }
            } catch (Exception error) { System.err.println("[PL Menu] Logo unavailable: " + error.getClass().getSimpleName()); }
        }
        if (emblem == null || alpha <= 0) return;
        int w = ctx.method_51421(), h = ctx.method_51443();
        int size = Math.max(1, Math.min(110, Math.round(Math.min(w,h)*.33f)));
        ctx.method_51452();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        ctx.method_51422(1,1,1,alpha);
        try {
            ctx.method_25293(emblem,(w-size)/2,(h-size)/2,size,size,0,0,256,256,256,256);
            ctx.method_51452();
        } finally { ctx.method_51422(1,1,1,1); }
    }

    public static void draw(class_332 ctx, float alpha) {
        if (!attempted) {
            attempted = true;
            try (InputStream stream = MenuLandscape.class.getResourceAsStream("/assets/pi_terrainrestore/textures/gui/alpine_lake.png")) {
                if (stream == null) throw new java.io.IOException("Missing landscape");
                var pixels = class_1011.method_4309(stream);
                width = pixels.method_4307(); height = pixels.method_4323();
                var art = new class_1043(pixels);
                try {
                    texture = class_310.method_1551().method_1531().method_4617("pl_alpine_lake", art);
                    art.method_4527(true, false);
                } catch (RuntimeException e) { art.close(); throw e; }
            } catch (Exception e) { System.err.println("[PL Menu] Landscape unavailable: " + e.getClass().getSimpleName()); }
        }
        int w=ctx.method_51421(), h=ctx.method_51443();
        if (w<=0 || h<=0) return;
        if (texture==null) {
            ctx.method_25296(0,0,w,h,DiscordProfile.alpha(0xff20344e,alpha),DiscordProfile.alpha(0xff0a242d,alpha));
            return;
        }
        float aspect=w/(float)h;
        int cw=Math.min(width,Math.max(1,Math.round(height*aspect)));
        int ch=Math.min(height,Math.max(1,Math.round(width/aspect)));
        ctx.method_51452();
        RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc();
        ctx.method_51422(1,1,1,alpha);
        try {
            ctx.method_25293(texture,0,0,w,h,(width-cw)*.5f,(height-ch)*.5f,cw,ch,width,height);
            ctx.method_51452();
        } finally {ctx.method_51422(1,1,1,1);}
    }
}