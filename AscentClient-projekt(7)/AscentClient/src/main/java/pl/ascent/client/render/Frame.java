package pl.ascent.client.render;

import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec3d;

/** Dane jednej klatki. */
public record Frame(Camera camera, float delta) {
    public Vec3d cam() { return camera.getPos(); }
}
