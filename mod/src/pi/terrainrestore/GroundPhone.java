package pi.terrainrestore;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.*;

/** Location and clock live in the player's save. The visible handset is rebuilt from that location. */
final class GroundPhone {
    static final int WAIT_TICKS = 20 * 60 * 20;
    private static final int[] HEIGHTS = {0, 1, -1, 2, -2, 3, -3};
    private static final int[] RADII = {11, 14, 8};
    private static final int[] STEPS = {0, 1, -1};
    private static final int[] REST_HEIGHTS = {0, -1, 1, -2, 2, -3, 3};
    private static final int[][] INSIDE_RING = {{0,0},{1,0},{-1,0},{0,1},{0,-1},{1,1},{-1,1},{1,-1},{-1,-1}};
    private static final int[][] RING = {{0,-2},{2,-2},{2,0},{2,2},{0,2},{-2,2},{-2,0},{-2,-2}};
    private static final class_2680 TORCH = class_2246.field_10523.method_9564();

    private record Site(class_2338 center, class_2338[] torches) {}

    private static final class Handset extends class_8113.class_8122 {
        Handset(class_3218 world, double x, double y, double z) {
            super(class_1299.field_42456, world);
            method_32318(0).method_32332(StrangerPhone.makePhone());
            method_5814(x,y,z);
            method_36457(84);
            method_5684(true);
        }
        // Only the site is serialized; an unload or a save cannot leave a second collectible.
        @Override public boolean method_31746() { return false; }
    }

    static boolean collect(class_3222 player, DuoSave state, DuoSave.Progress p) {
        var world = player.method_51469();
        if (p.phoneSite == null) {
            if (p.phoneWait < WAIT_TICKS) {
                ++p.phoneWait;
                state.method_80();
                if (p.phoneWait < WAIT_TICKS) return false;
            }
            if (p.phoneRetry > 0) { --p.phoneRetry; return false; }
            var site = findSite(player);
            if (site == null || !place(world, site)) { p.phoneRetry = 79; return false; }
            p.phoneSite = site.center;
            p.phoneDimension = world.method_27983().method_29177().toString();
            state.method_80();
        }
        if (!world.method_27983().method_29177().toString().equals(p.phoneDimension)) return false;
        var center = p.phoneSite;
        if (player.method_5649(center.method_10263()+.5, center.method_10264()+.2, center.method_10260()+.5) > 48*48
                || !world.method_22340(center)) return false;
        if (p.phoneRetry > 0) { --p.phoneRetry; return false; }
        var pos = restingBlock(world,center);
        if (pos == null) {
            if (p.phoneDisplay != null) {
                p.phoneDisplay.method_31472();
                p.phoneDisplay = null;
            }
            p.phoneRetry = 19;
            return false;
        }
        double x = pos.method_10263()+.5, z = pos.method_10260()+.5;
        double y = pos.method_10264()+.088+(thinSnow(world.method_8320(pos)) ? .125 : 0);
        if (p.phoneDisplay == null || p.phoneDisplay.method_31481()) {
            var handset = new Handset(world,x,y,z);
            if (!world.method_8649(handset)) return false;
            p.phoneDisplay = handset;
        } else if (p.phoneDisplay.method_5649(x,y,z) > .000001) {
            p.phoneDisplay.method_5814(x,y,z);
        }
        if (player.method_5649(x,y,z) > 1.45*1.45 || !visible(player,pos) || !StrangerPhone.give(player.method_31548())) return false;
        p.phoneDisplay.method_31472();
        p.phoneDisplay = null;
        p.phoneSite = null;
        p.phoneDimension = "";
        state.method_80();
        return true;
    }

    // Keep the saved ring as the anchor. Only the handset moves if the terrain changes.
    private static class_2338 restingBlock(class_3218 world,class_2338 center) {
        for (int[] offset : INSIDE_RING) for (int dy : REST_HEIGHTS) {
            var at = center.method_10069(offset[0],dy,offset[1]);
            if (ground(world,at)) return at;
        }
        return null;
    }

    private static Site findSite(class_3222 player) {
        var world = player.method_51469();
        var origin = player.method_24515();
        double bearing = ThreadLocalRandom.current().nextDouble(Math.PI*2);
        for (int radius : RADII) for (int i=0; i<12; ++i) {
            double angle = bearing + i*Math.PI/6;
            int x = (int)Math.round(radius*Math.cos(angle)), z = (int)Math.round(radius*Math.sin(angle));
            for (int dy : HEIGHTS) {
                var center = origin.method_10069(x,dy,z);
                if (!ground(world,center) || !visible(player,center)) continue;
                var torches = new class_2338[RING.length];
                int found = 0;
                for (int[] offset : RING) {
                    var anchor = center.method_10069(offset[0],0,offset[1]);
                    for (int step : STEPS) {
                        var at = anchor.method_10069(0,step,0);
                        if (ground(world,at) && TORCH.method_26184(world,at) && safeForTorch(world,at)) {
                            torches[found++] = at;
                            break;
                        }
                    }
                }
                if (found == RING.length) return new Site(center,torches);
            }
        }
        return null;
    }
    private static boolean visible(class_3222 player, class_2338 pos) {
        var point = new class_243(pos.method_10263()+.5,pos.method_10264()+.36,pos.method_10260()+.5);
        var ray = new class_3959(player.method_33571(),point,class_3959.class_3960.field_17558,class_3959.class_242.field_1348,player);
        return player.method_51469().method_17742(ray).method_17783() == class_239.class_240.field_1333;
    }
    private static boolean thinSnow(class_2680 block) {
        return block.method_27852(class_2246.field_10477) && block.method_11654(class_2488.field_11518) == 1;
    }
    private static boolean ground(class_3218 w, class_2338 pos) {
        if (!w.method_24794(pos.method_10084()) || !w.method_24794(pos.method_10074()) ||
            !w.method_22340(pos) || !w.method_8621().method_11952(pos)) return false;
        var block = w.method_8320(pos);
        if ((!block.method_26215() && !thinSnow(block)) || !w.method_8320(pos.method_10084()).method_26215()) return false;
        var below = pos.method_10074();
        var floor = w.method_8320(below);
        return floor.method_26206(w,below,class_2350.field_11036) && !floor.method_31709()
            && !floor.method_26219() && !floor.method_27852(class_2246.field_10375)
            && !floor.method_27852(class_2246.field_10092) && !floor.method_27852(class_2246.field_27879);
    }
    private static boolean safeForTorch(class_3218 w, class_2338 pos) {
        if (w.method_49803(pos.method_10074())) return false;
        for (var dir : class_2350.values()) {
            var adjacent = pos.method_10093(dir);
            if (!w.method_22340(adjacent)) return false;
            var state = w.method_8320(adjacent);
            // Receivers such as lamps and pistons do not themselves emit redstone power.
            if (state.method_31709() || state.method_26219() || state.method_27852(class_2246.field_10375)
                    || state.method_28498(class_2741.field_12548) || state.method_28498(class_2741.field_12484)
                    || state.method_28498(class_2741.field_12522) || state.method_28498(class_2741.field_12552)
                    || state.method_28498(class_2741.field_12537) || state.method_28498(class_2741.field_12515)) return false;
        }
        return true;
    }
    private static boolean place(class_3218 w, Site site) {
        var previous = new class_2680[site.torches.length];
        int placed = 0;
        for (var at : site.torches) {
            previous[placed] = w.method_8320(at);
            if (!ground(w,at) || !w.method_8501(at,TORCH)) {
                for (int i=placed-1; i>=0; --i) w.method_8501(site.torches[i],previous[i]);
                return false;
            }
            placed++;
        }
        return true;
    }
}
