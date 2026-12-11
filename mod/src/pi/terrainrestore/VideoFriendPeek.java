package pi.terrainrestore;

import com.google.gson.Gson;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.caffeinemc.mods.sodium.client.gui.prompt.ScreenPromptable;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.*;

/** Bundled developer credit in the free lower-left margin of Video Settings. */
public final class VideoFriendPeek implements ClientModInitializer {
    private static final String NAME = "ohsaynt";
    private static final String ASSETS = "/assets/pi_terrainrestore/";
    private static final class_2960 PORTRAIT = class_2960.method_60654("pi_terrainrestore:textures/gui/ohsaynt_peek.png");
    private static final class_2960 DEKU = class_2960.method_60654("pi_terrainrestore:textures/gui/deku_reply.png");
    private static final class_2960 SOUND = class_2960.method_60654("pi_terrainrestore:ohsaynt_peek");
    private static final Clip CLIP = loadClip();

    private enum Speaker { OHSAYNT, DEKU }
    private record Cue(double start, double end, Speaker speaker, String text) {}
    private record Accent(double peak, float strength) {}
    private record Clip(double duration, double dekuEntrance, List<Cue> cues, List<Accent> accents) {
        Cue active(double time) {
            for (Cue cue : cues) {
                if (time >= cue.start() && time < cue.end()) return cue;
            }
            return null;
        }

        // Each arc peaks on a syllable in the recording. The short negative
        // tail compresses the sprite on landing. Wall time makes it FPS-independent.
        float bounceAt(double time) {
            double displacement = 0;
            for (Accent accent : accents) {
                double offset = time - accent.peak();
                if (offset < -.095) break;
                if (offset > .22) continue;
                double phase = offset < 0 ? (offset + .095) / .095 : 1 - offset / .14;
                double arch;
                if (offset <= .14) {
                    double sine = Math.sin(Math.PI * .5 * phase);
                    arch = sine * sine;
                } else {
                    double sine = Math.sin(Math.PI * (offset - .14) / .08);
                    arch = -.22 * sine * sine;
                }
                displacement += arch * accent.strength();
            }
            return (float)Math.clamp(displacement, -.28, 1.12);
        }
    }

    private static Clip loadClip() {
        var caption = VideoFriendPeek.class.getResourceAsStream(ASSETS + "captions/ohsaynt.json");
        if (caption == null) return null;
        try (var reader = new InputStreamReader(caption, StandardCharsets.UTF_8)) {
            var clip = new Gson().fromJson(reader, Clip.class);
            if (clip == null || clip.duration() <= 0 || clip.cues() == null || clip.cues().isEmpty()
                    || clip.accents() == null || clip.accents().isEmpty()
                    || clip.dekuEntrance() <= 0 || clip.dekuEntrance() >= clip.duration()
                    || VideoFriendPeek.class.getResource(ASSETS + "sounds/ohsaynt_peek.ogg") == null) {
                throw new IllegalArgumentException("Incomplete Ohsaynt sound or captions");
            }
            return clip;
        } catch (RuntimeException | java.io.IOException e) {
            System.err.println("[PL Client] Video Settings credit: " + e.getMessage());
            return null;
        }
    }

    private final Map<class_437, Encounter> visits = new WeakHashMap<>();

    @Override public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            String name = screen.getClass().getName();
            if (!(screen instanceof class_446)
                    && !name.equals("net.caffeinemc.mods.sodium.client.gui.VideoSettingsScreen")
                    && !name.equals("me.flashyreese.mods.reeses_sodium_options.client.gui.SodiumVideoOptionsScreen")) return;

            var visit = visits.computeIfAbsent(screen, key -> new Encounter());
            ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) -> {
                if (available(client, s)) visit.draw(ctx, mx, my);
            });
            ScreenMouseEvents.allowMouseClick(screen).register((s, x, y, button) ->
                button != 0 || !available(client, s) || !visit.click(client, x, y));
            ScreenEvents.remove(screen).register(s -> {
                visit.stop(client);
                visits.remove(s);
            });
        });
    }

    private static boolean available(class_310 client, class_437 screen) {
        return client.field_1755 == screen && client.method_18506() == null
                && (!(screen instanceof ScreenPromptable modal) || modal.getPrompt() == null);
    }

    private static final class Encounter {
        private final long appeared = System.nanoTime();
        private final HoverSpring hover = new HoverSpring();
        private long previous = appeared;
        private long pressed;
        private boolean showedDeku;
        private float centerX, centerY, radius;
        private class_1109 sound;
        private Cue displayed;
        private int wrapWidth;
        private List<class_5481> lines = List.of();
        private int longest;

        private boolean hit(double x, double y) {
            double dx = x - centerX, dy = y - centerY;
            return radius > 0 && dx * dx + dy * dy <= radius * radius;
        }

        boolean click(class_310 client, double x, double y) {
            if (!hit(x, y)) return false;
            if (pressed != 0) return true;
            pressed = System.nanoTime();
            ProfileAchievements.award("ohsaynt");
            if (CLIP != null) {
                sound = class_1109.method_4757(class_3414.method_47908(SOUND), 1f, 1f);
                client.method_1483().method_4873(sound);
            }
            return true;
        }

        void stop(class_310 client) {
            if (sound != null) client.method_1483().method_4870(sound);
            sound = null;
            radius = 0;
        }

        void draw(class_332 ctx, int mx, int my) {
            long now = System.nanoTime();
            double age = (now - appeared) * 1e-9;
            double elapsed = pressed == 0 ? -1 : (now - pressed) * 1e-9;
            double end = CLIP == null ? .35 : CLIP.duration();
            float hide = elapsed < 0 ? 0 : smooth((elapsed - end - .35) / .42);
            if (hide >= 1) { radius = 0; return; }
            hover.step(hit(mx, my) ? 1 : 0, (now - previous) * 1e-9);
            previous = now;
            int width = ctx.method_51421(), height = ctx.method_51443();
            var font = class_310.method_1551().field_1772;
            float size = Math.clamp(height / 11f, 19, 30);
            radius = size * .5f;
            centerX = 4 + radius;
            float tap = elapsed < 0 ? 0 : (float)(Math.sin(24 * elapsed) * Math.exp(-9 * elapsed));
            float entrance = smooth(age / .55);
            float talk = CLIP == null || elapsed < 0 ? 0 : CLIP.bounceAt(elapsed);
            boolean dekuTurn = CLIP != null && elapsed >= CLIP.dekuEntrance();
            float handoff = dekuTurn ? smooth((elapsed - CLIP.dekuEntrance()) / .40) : 0;
            float lift = smooth(elapsed / .24) * (1 - .70f * handoff);
            float idle = (float)Math.sin(age * 2.1) * .75f;
            float restY = height + size * .02f - (float)hover.value * 2.8f - size * .30f * lift
                    + (hide + 1 - entrance) * (size + 18);
            float firstBounce = dekuTurn ? 0 : talk;
            centerY = restY + idle - size * .24f * firstBounce;
            portrait(ctx, PORTRAIT, 120, centerX, centerY, size, tap, firstBounce);
            name(ctx, font, NAME, centerX, centerY - radius - 7);

            float dekuX = centerX + size * 1.45f;
            float dekuSize = size * 1.42f;
            float dekuRest = height - dekuSize * .30f + hide * (dekuSize + 26);
            if (dekuTurn) {
                if (!showedDeku) { showedDeku = true; ProfileAchievements.award("deku_handoff"); }
                double since = elapsed - CLIP.dekuEntrance();
                float pop = (float)(1 - Math.exp(-9 * since) * (Math.cos(14 * since) + 9.0/14 * Math.sin(14 * since)));
                float y = dekuRest + (1 - pop) * (dekuSize + 20) - dekuSize * .19f * talk;
                portrait(ctx, DEKU, 256, dekuX, y, dekuSize, 0, talk);
                name(ctx, font, "Deku", dekuX, y - dekuSize * .5f - 7);
            }

            Cue cue = CLIP == null ? null : CLIP.active(elapsed);
            if (cue != null) {
                boolean second = cue.speaker() == Speaker.DEKU;
                // Hold the panel steady while the portrait acts out the words.
                float anchorX = second ? dekuX : centerX;
                float anchorY = second ? dekuRest - dekuSize * .5f - 19 : restY - radius - 19;
                bubble(ctx, font, cue, width, elapsed, anchorX, anchorY);
            }
        }

        private void portrait(class_332 ctx, class_2960 texture, int pixels, float x, float y,
                              float size, float tap, float talk) {
            var matrix = ctx.method_51448();
            matrix.method_22903();
            try {
                matrix.method_46416(x, y, 0);
                matrix.method_22905(1 + .08f * tap - .075f * talk, 1 - .09f * tap + .13f * talk, 1);
                matrix.method_46416(-size / 2, -size / 2, 0);
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                ctx.method_51422(1,1,1,1);
                int side = Math.round(size);
                ctx.method_25293(texture, 0, 0, side, side, 0, 0, pixels, pixels, pixels, pixels);
                ctx.method_51452();
            } finally { matrix.method_22909(); }
        }

        private void name(class_332 ctx, class_327 font, String text, float x, float y) {
            var matrix = ctx.method_51448();
            matrix.method_22903();
            try {
                float scale = .65f;
                int width = font.method_1727(text) + 4;
                matrix.method_46416(Math.max(2, x - width * scale / 2), y, 0);
                matrix.method_22905(scale, scale, 1);
                ctx.method_25294(0, -1, width, 9, 0x94080e16);
                ctx.method_25303(font, text, 2, 0, 0xffedf5f2);
                ctx.method_51452();
            } finally { matrix.method_22909(); }
        }

        private void bubble(class_332 ctx, class_327 font, Cue cue, int width, double elapsed,
                            float anchorX, float anchorY) {
            int maxText = Math.max(50, Math.min(196, width - 25));
            if (displayed != cue || wrapWidth != maxText) {
                displayed = cue;
                wrapWidth = maxText;
                lines = font.method_1728(class_2561.method_43470(cue.text()), maxText);
                longest = 0;
                for (var line : lines) longest = Math.max(longest, font.method_30880(line));
            }
            double since = elapsed - cue.start();
            float opacity = Math.min(smooth(since / .055), smooth((cue.end() - elapsed) / .065));
            if (opacity < .025f) return;
            float scale = 1 - (float)(.18 * Math.exp(-12 * since) * Math.cos(17 * since));
            float height = 12 + 10 * lines.size();
            var matrix = ctx.method_51448();
            matrix.method_22903();
            try {
                float panelX = Math.clamp(anchorX - 13, 3, Math.max(3, width - longest - 19));
                matrix.method_46416(panelX, anchorY, 0);
                matrix.method_22905(scale, scale, 1);
                var shape = new GuideOutline(ctx);
                shape.speechTail((anchorX - panelX) / scale, 0, opacity);
                shape.panel(new GuideOutline.Box(0, -height, longest + 16, height, 7, 7), opacity);
                ctx.method_51452();
                int y = Math.round(6 - height);
                for (var line : lines) {
                    ctx.method_51430(font, line, 8, y, GuideOutline.opacity(0xfff4f8fa, opacity), false);
                    y += 10;
                }
                ctx.method_51452();
            } finally { matrix.method_22909(); }
        }

        private static float smooth(double t) {
            float value = (float)Math.clamp(t, 0, 1);
            return value * value * (3 - 2 * value);
        }
    }
}
