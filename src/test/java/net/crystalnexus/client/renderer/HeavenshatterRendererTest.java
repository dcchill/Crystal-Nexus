package net.crystalnexus.client.renderer;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class HeavenshatterRendererTest {
    @Test void skywardViewIncludesFlightEscapeRingsAndRemoteEmitters() {
        BlockPos controller = new BlockPos(100, 64, -21);
        BlockPos base = new BlockPos(93, 84, -17);
        BlockPos emitter = new BlockPos(89, 71, -10);
        var bounds = HeavenshatterRenderer.flightBounds(controller, base, 15, 320, List.of(emitter));
        assertTrue(bounds.contains(100.5, 336 + 48 + 15, -9.5));
        assertTrue(bounds.contains(100.5 + 9, 200, -9.5));
        assertTrue(bounds.contains(emitter.getCenter()));
        assertTrue(bounds.contains(controller.getCenter()));
    }

    @Test void highAltitudeLaunchUsesArrivalRelativeHeight() {
        var bounds = HeavenshatterRenderer.flightBounds(new BlockPos(0, 265, 0),
            new BlockPos(-4, 285, -4), 9, 320, List.of());
        assertTrue(bounds.contains(0, 285 + 128 + 48 + 9, 0));
    }
}
