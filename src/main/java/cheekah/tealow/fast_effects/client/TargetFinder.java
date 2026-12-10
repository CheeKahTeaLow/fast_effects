package cheekah.tealow.fast_effects.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public final class TargetFinder {

    private static final double MAX_DISTANCE = 64.0;
    private static final long CACHE_MS = 50;
    private static final double AIM_TOLERANCE = Math.tan(Math.toRadians(1.5));

    private static long cachedAt;
    private static @Nullable UUID cached;

    private TargetFinder() {}

    public static @Nullable UUID findUuid() {
        long now = Util.getMillis();
        if(now - cachedAt < CACHE_MS) return cached;

        cachedAt = now;
        cached = compute();
        return cached;
    }

    private static @Nullable UUID compute() {
        Minecraft minecraft = Minecraft.getInstance();
        Entity camera = minecraft.getCameraEntity();
        ClientLevel level = minecraft.level;
        if(camera == null || level == null) return null;

        Vec3 start = camera.getEyePosition(1.0F);
        Vec3 look = camera.getViewVector(1.0F);
        AABB searchBox = camera.getBoundingBox().expandTowards(look.scale(MAX_DISTANCE)).inflate(1.0);

        record Candidate(Entity entity, double score, Vec3 center) {}
        List<Candidate> candidates = new ArrayList<>();

        for(Entity entity : level.getEntities(camera, searchBox, t -> t instanceof LivingEntity && !t.isSpectator())) {
            AABB box = entity.getBoundingBox();
            Vec3 center = box.getCenter();
            Vec3 toCenter = center.subtract(start);

            double along = toCenter.dot(look);
            if(along <= 0 || along > MAX_DISTANCE) continue;

            double offSq = toCenter.lengthSqr() - along * along;
            double size = Math.max(box.getXsize(), Math.max(box.getYsize(), box.getZsize())) / 2;
            double radius = size + along * AIM_TOLERANCE;
            if(offSq > radius * radius) continue;

            candidates.add(new Candidate(entity, offSq / (radius * radius), center));
        }

        candidates.sort(Comparator.comparingDouble(Candidate::score));


        for(Candidate candidate : candidates) {
            BlockHitResult wall = level.clip(new ClipContext(
                    start, candidate.center(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, camera
            ));
            if(wall.getType() == HitResult.Type.MISS) return candidate.entity().getUUID();
        }
        return null;
    }
}