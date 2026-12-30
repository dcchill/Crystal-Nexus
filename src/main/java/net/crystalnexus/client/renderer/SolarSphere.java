package net.crystalnexus.client.renderer;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Nebula backdrop. Sample the cloud field in 3D so neither pole nor the seam splits. */
final class SolarSphere {
    private final int rows, columns;
    private final float[] x, y, z;
    private final int[] colors;

    SolarSphere(int rows) {
        this.rows = rows;
        columns = rows * 2;
        int size = columns * (rows + 1);
        x = new float[size];
        y = new float[size];
        z = new float[size];
        colors = new int[size];
        for (int i = 0; i < size; i++) {
            float latitude = (i / columns) * Mth.PI / rows - Mth.HALF_PI;
            float longitude = (i % columns) * Mth.TWO_PI / columns;
            x[i] = Mth.cos(longitude) * Mth.cos(latitude);
            y[i] = Mth.sin(latitude);
            z[i] = Mth.sin(longitude) * Mth.cos(latitude);
            colors[i] = nebula(x[i], y[i], z[i], clouds(x[i], y[i], z[i]));
        }
    }

    private static float clouds(float x, float y, float z) {
        float field = 0;
        for (float frequency = 5; frequency <= 40; frequency *= 2) {
            float warp = Mth.sin(frequency * (x - z) + field);
            field += 5 / frequency * Mth.sin(frequency * (y + x) + 2 * warp)
                * Mth.cos(frequency * (z - y) + warp);
        }
        return field;
    }

    private static int nebula(float x, float y, float z, float cloud) {
        float latitude = y + 0.36F * x + 0.18F * Mth.sin(4 * z) + cloud * 0.16F;
        float band = 1 / (1 + 22 * latitude * latitude);
        float dust = Math.abs(cloud + 0.2F * Mth.sin(x * 18));
        int gas = FastColor.ARGB32.lerp(Mth.clamp(0.5F + cloud, 0, 1), 0xFF237AA9, 0xFFA441AD);
        return FastColor.ARGB32.lerp(band * Mth.clamp(0.12F + dust, 0, 0.9F), 0xFF03051A, gas);
    }

    void sky(Matrix4f matrix, VertexConsumer out, float radius, Vec3 eye) {
        for (int i = 0; i < rows * columns; i++) {
            int next = (i + 1) % columns == 0 ? i + 1 - columns : i + 1;
            // Open the near side of the sky so the system is visible from outside.
            if ((x[i] + x[next + columns]) * eye.x + (y[i] + y[next + columns]) * eye.y
                + (z[i] + z[next + columns]) * eye.z >= 2 * radius) continue;
            vertex(matrix, out, radius, i);
            vertex(matrix, out, radius, i + columns);
            vertex(matrix, out, radius, next + columns);
            vertex(matrix, out, radius, next);
        }
    }

    private void vertex(Matrix4f matrix, VertexConsumer out, float radius, int i) {
        out.addVertex(matrix, x[i] * radius, y[i] * radius, z[i] * radius).setColor(colors[i] | 0xFF000000);
    }
}
