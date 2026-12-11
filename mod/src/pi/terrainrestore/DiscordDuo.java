package pi.terrainrestore;

import com.google.gson.Gson;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import net.minecraft.*;

/** A one-shot transparent video for the Discord settings screen. */
final class DiscordDuo {
    private static final String DIR = "textures/gui/raise/";
    private static final class_2960 SOUND = class_2960.method_60654("pi_terrainrestore:raise_duo");
    private record Film(int fps, int width, int height, int columns, int rows, int[] frames) {}
    private static final Film FILM = load();
    private static final class_2960[] SHEETS = sheets();
    private static Film load() {
        try (var stream = DiscordDuo.class.getResourceAsStream("/assets/pi_terrainrestore/" + DIR + "clip.json")) {
            if (stream == null) throw new IllegalStateException("missing timeline");
            try (var input = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                Film film = new Gson().fromJson(input, Film.class);
                if (film.fps <= 0 || film.width <= 0 || film.height <= 0 || film.rows <= 0
                        || film.columns <= 0 || film.frames.length == 0) throw new IllegalStateException("invalid timeline");
                return film;
            }
        } catch (Exception e) {
            System.err.println("[PL Discord duo] " + e.getMessage());
            return null;
        }
    }
    private static class_2960[] sheets() {
        if (FILM == null) return new class_2960[0];
        int max = java.util.Arrays.stream(FILM.frames).max().orElse(0);
        var ids = new class_2960[1 + max / (FILM.columns * FILM.rows)];
        for (int i = 0; i < ids.length; ++i)
            ids[i] = class_2960.method_60654("pi_terrainrestore:" + DIR + "sheet_" + i + ".png");
        return ids;
    }

    private long opened = System.nanoTime(), started;
    private double left, top, right, bottom;
    private boolean ended;
    private int warmed;
    private class_1109 channel;
    private final HoverSpring hover = new HoverSpring();
    private long previous = opened;

    // On compact screens the glass panel moves up, leaving an unobstructed lower corner.
    static int compactDock(int width, int height, int panelWidth) {
        return (width - panelWidth) / 2 >= 65 ? 0 : Math.clamp(height / 6, 28, 54);
    }

    private boolean hit(double x, double y) {
        return right > left && x >= left && x < right && y >= top && y <= bottom;
    }

    boolean click(class_310 client, double x, double y, int button) {
        if (button != 0 || ended || FILM == null || !hit(x,y)) return false;
        if (started == 0) {
            channel = class_1109.method_4757(class_3414.method_47908(SOUND), 1f, 1f);
            client.method_1483().method_4873(channel);
            started = System.nanoTime();
            ProfileAchievements.award("raise_duo");
            System.out.println("[PL Discord duo] playback started");
        }
        return true;
    }

    void leave(class_310 client) {
        if (channel != null && client != null) client.method_1483().method_4870(channel);
        channel = null;
        opened = previous = System.nanoTime();
        started = 0;
        ended = false;
        right = left = 0;
    }

    void draw(class_332 ctx, class_310 client, int panelWidth, int mx, int my) {
        if (FILM == null || ended) return;
        // Warm one small sheet per idle frame, avoiding a single upload burst on click.
        if (warmed < SHEETS.length) client.method_1531().method_4619(SHEETS[warmed++]);
        long now = System.nanoTime();
        double age = (now - opened) * 1e-9;
        double time = started == 0 ? 0 : (now - started) * 1e-9;
        double duration = FILM.frames.length / (double) FILM.fps;
        if (started != 0 && time >= duration) {
            ended = true; left = right = 0;
            if (channel != null) client.method_1483().method_4870(channel);
            channel = null;
            System.out.println("[PL Discord duo] playback finished");
            return;
        }
        int width = ctx.method_51421(), height = ctx.method_51443();
        int dock = compactDock(width, height, panelWidth);
        float room = dock == 0 ? (width-panelWidth)/2f-4 : (dock-2)*FILM.width/(float)FILM.height;
        float max = Math.min(room,Math.min(135, height * .37f));
        hover.step(hit(mx,my) ? 1 : 0, (now-previous)*1e-9);
        previous = now;
        float peak = (float)(1 - Math.exp(-11*time)*(Math.cos(14*time)+.45*Math.sin(14*time)));
        float idle = .73f + .035f*(float)hover.value + .008f*(float)Math.sin(age*2.9);
        float size = max*(started == 0 ? idle : .73f+.27f*peak);
        float tall = size*FILM.height/FILM.width;
        float enter = (float)Math.min(1, age/.36);
        float hidden = started == 0 ? (1-enter)*(1-enter)*tall : 0;
        // The last opaque row of each frame is slightly above its transparent padding.
        float floor = height + tall * (5f/304) + hidden;
        float x = width-size+size*.055f, y = floor-tall;
        left=x+size*.10f; right=Math.min(width,x+size*.94f); top=y+tall*.04f; bottom=height;
        int index = Math.min(FILM.frames.length-1, (int)(time*FILM.fps));
        int cel = FILM.frames[index], count = FILM.rows*FILM.columns, slot = cel%count;
        var matrices = ctx.method_51448();
        ctx.method_51452();
        matrices.method_22903();
        try {
            matrices.method_46416(x,y,0);
            matrices.method_22905(size/FILM.width, tall/FILM.height,1);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            ctx.method_51422(1,1,1,1);
            ctx.method_25293(SHEETS[cel/count],0,0,FILM.width,FILM.height,
                    (slot%FILM.columns)*FILM.width,(slot/FILM.columns)*FILM.height,
                    FILM.width,FILM.height,FILM.columns*FILM.width,FILM.rows*FILM.height);
            ctx.method_51452();
        } finally { matrices.method_22909(); }
    }
}
