package com.grahambartley.nightborn.client.anim;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.mob.look.RigClipFiles;
import com.grahambartley.nightborn.skill.MobClipCheck;
import com.grahambartley.nightborn.skill.Skills;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.loading.object.BakedAnimations;

public final class RigClipWatch {

  private RigClipWatch() {}

  public static void register() {
    ClientPlayConnectionEvents.JOIN.register(
        (handler, sender, client) -> check(handler.getRegistryManager()));
  }

  private static void check(final DynamicRegistryManager registries) {
    MobClipCheck.problems(
            Skills.allSkills(registries),
            Skills.allBranches(registries),
            rig -> RigClipFiles.clips(rig, RigClipWatch::baked))
        .forEach(problem -> Nightborn.LOGGER.error("Bad rig clips: {}", problem));
  }

  private static Optional<Set<String>> baked(final Identifier file) {
    return Optional.ofNullable(GeckoLibCache.getBakedAnimations().get(file))
        .map(BakedAnimations::animations)
        .map(Map::keySet);
  }
}
