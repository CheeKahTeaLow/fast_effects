package cheekah.tealow.fast_effects.mode;

import cheekah.tealow.fast_effects.effect.EffectPreset;
import cheekah.tealow.fast_effects.effect.Effects;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.*;

public class AutoApply {

    private record Key(UUID target, Identifier effect) {}
    private record Job(int duration, int amplifier, boolean infinite) {}

    private static final Map<Key, Job> jobs = new HashMap<>();
    private static final int CHECK_INTERVAL = 20;
    private static final int REFRESH_BELOW_TICKS = 100;
    private static int counter;

    public static void toggle(UUID target, EffectPreset preset) {
        Key key = new Key(target, preset.effectId());
        Job job = new Job(preset.duration(), preset.amplifier(), preset.infiniteDuration());

        if(job.equals(jobs.get(key))) {
            jobs.remove(key);
        } else {
            jobs.put(key, job);
        }
    }

    public static void clear() {jobs.clear();}

    public static void tick(Minecraft client) {
        if(client.level == null || client.player == null || jobs.isEmpty()) return;
        if(++counter < CHECK_INTERVAL) return;
        counter = 0;

        Map<UUID, LivingEntity> found = new HashMap<>();
        Set<UUID> wanted = new HashSet<>();
        jobs.keySet().forEach(key -> wanted.add(key.target()));

        for(Entity entity : client.level.entitiesForRendering()) {
            if(entity instanceof LivingEntity livingEntity && wanted.contains(livingEntity.getUUID())) {
                found.put(livingEntity.getUUID(), livingEntity);
            }
        }

        Iterator<Map.Entry<Key, Job>> it = jobs.entrySet().iterator();
        while(it.hasNext()) {
            Map.Entry<Key, Job> entry = it.next();
            Key key = entry.getKey();
            Job job = entry.getValue();

            LivingEntity entity = found.get(key.target());
            if(entity == null || !entity.isAlive()) {
                it.remove();
                continue;
            }

            var holder = BuiltInRegistries.MOB_EFFECT.get(key.effect());
            if(holder.isEmpty()) {
                it.remove();
                continue;
            }

            MobEffectInstance active = entity.getEffect(holder.get());
            boolean needs = active == null || (!active.isInfiniteDuration() && active.getDuration() < REFRESH_BELOW_TICKS);
            if(needs) {
                Effects.apply(key.effect(), job.duration(), job.amplifier(), job.infinite(), key.target());
            }
        }
    }
}