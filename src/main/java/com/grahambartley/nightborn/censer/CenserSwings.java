package com.grahambartley.nightborn.censer;

import com.grahambartley.nightborn.gear.HunterWeapons;
import com.grahambartley.nightborn.gear.SmokeRule;
import com.grahambartley.nightborn.guild.GuildFighter;
import com.grahambartley.nightborn.mixin.LivingEntityAccessor;
import com.grahambartley.nightborn.trick.ChangeRules;
import com.grahambartley.nightborn.trick.TrickComponents;
import com.grahambartley.nightborn.trick.TrickForm;
import com.grahambartley.nightborn.trick.TrickForms;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import org.jetbrains.annotations.Nullable;

public final class CenserSwings {

  private static final Map<LivingEntity, Long> LAST = new WeakHashMap<>();

  private CenserSwings() {}

  public static void airSwing(final ServerPlayerEntity player) {
    if (player.isAlive() && !player.isSpectator()) {
      player.swingHand(Hand.MAIN_HAND, true);
      blow(player, null);
    }
  }

  public static void blow(final LivingEntity holder, @Nullable final Entity struck) {
    if (!(holder.getWorld() instanceof ServerWorld world)) {
      return;
    }
    final ItemStack censer = holder.getMainHandStack();
    if (!(censer.getItem() instanceof CenserFlailItem)
        || TrickComponents.form(censer) != TrickForm.LONG
        || !CenserComponents.burning(censer)) {
      return;
    }
    final TrickForms forms = TrickComponents.stats(censer).orElse(null);
    final SmokeRule rule =
        HunterWeapons.of(world.getRegistryManager(), censer).smoke().orElse(null);
    if (forms == null || rule == null) {
      return;
    }
    final long now = world.getTime();
    if (!SwingPace.counts(LAST.get(holder), now, forms.longForm().attackTicks())) {
      return;
    }
    LAST.put(holder, now);
    burn(holder, censer, rule);
    lay(world, holder, struck == null ? reachEnd(holder, forms) : struck.getPos(), rule);
  }

  static Vec3d reachEnd(final LivingEntity holder, final TrickForms forms) {
    final double reach =
        holder.getAttributes().hasAttribute(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE)
            ? holder.getAttributeValue(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE)
            : ChangeRules.PLAIN_REACH + forms.longForm().reach();
    return holder.getPos().add(Vec3d.fromPolar(0.0F, holder.getYaw()).multiply(reach));
  }

  static void burn(final LivingEntity holder, final ItemStack censer, final SmokeRule rule) {
    final Incense left = CenserComponents.incense(censer).burn();
    censer.set(CenserComponents.INCENSE, left);
    if (holder instanceof GuildFighter fighter && fighter.belt().burned(left)) {
      censer.set(CenserComponents.INCENSE, Incense.full(rule.incenseSwings()));
    }
  }

  private static void lay(
      final ServerWorld world, final LivingEntity holder, final Vec3d at, final SmokeRule rule) {
    final CenserSmokeEntity cloud =
        new CenserSmokeEntity(
            world, holder, rule, ((LivingEntityAccessor) holder).nightborn$handSwingDuration());
    cloud.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
    final List<CenserSmokeEntity> clouds =
        new ArrayList<>(
            world.getEntitiesByType(CenserEntities.CENSER_SMOKE, other -> other.ownedBy(holder)));
    clouds.add(cloud);
    SmokeCloud.overLimit(
            clouds,
            Comparator.comparingInt((CenserSmokeEntity other) -> other.age).reversed(),
            rule.limit())
        .forEach(CenserSmokeEntity::discard);
    world.spawnEntity(cloud);
  }
}
