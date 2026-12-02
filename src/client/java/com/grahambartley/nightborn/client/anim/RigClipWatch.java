package com.grahambartley.nightborn.client.anim;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.guild.HunterRig;
import com.grahambartley.nightborn.skill.MobClipCheck;
import com.grahambartley.nightborn.skill.SkillTree;
import com.grahambartley.nightborn.skill.Skills;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.registry.DynamicRegistryManager;
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.loading.object.BakedAnimations;

public final class RigClipWatch {

  private RigClipWatch() {}

  public static void register() {
    ClientPlayConnectionEvents.JOIN.register(
        (handler, sender, client) -> check(handler.getRegistryManager()));
  }

  private static void check(final DynamicRegistryManager registries) {
    final BakedAnimations hunter = GeckoLibCache.getBakedAnimations().get(HunterRig.ANIMATION);
    if (hunter == null) {
      return;
    }
    MobClipCheck.problems(
            Skills.allSkills(registries),
            Skills.allBranches(registries),
            SkillTree.HUNTER,
            "hunter",
            hunter.animations().keySet())
        .forEach(problem -> Nightborn.LOGGER.error("Bad rig clips: {}", problem));
  }
}
