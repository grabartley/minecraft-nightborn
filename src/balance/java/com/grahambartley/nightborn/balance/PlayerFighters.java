package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.guild.GuildData;
import com.grahambartley.nightborn.guild.HunterKit;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.skill.Skill;
import com.grahambartley.nightborn.skill.SkillAttachment;
import com.grahambartley.nightborn.skill.SkillBranch;
import com.grahambartley.nightborn.skill.SkillPurchase;
import com.grahambartley.nightborn.skill.SkillShop;
import com.grahambartley.nightborn.skill.SkillTree;
import com.grahambartley.nightborn.skill.Skills;
import com.grahambartley.nightborn.skill.TreeProgress;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public final class PlayerFighters {

  public static final int SPARE_WEAPONS = 4;

  private static final AtomicInteger NAMES = new AtomicInteger();

  private PlayerFighters() {}

  public record Build(List<Identifier> lines, Optional<Identifier> kit) {}

  public static BalancePlayer spawn(
      final ServerWorld world, final Roster roster, final Vec3d at, final float yaw) {
    final BalancePlayer player = enter(world, at, yaw);
    final Build build = roll(player, roster);
    become(player, roster, build);
    build.kit().ifPresent(kit -> player.setKit(kit.toString()));
    return player;
  }

  public static BalancePlayer enter(final ServerWorld world, final Vec3d at, final float yaw) {
    final BalancePlayer player = new BalancePlayer(world, "Fighter" + NAMES.incrementAndGet());
    player.refreshPositionAndAngles(at.x, at.y, at.z, yaw, 0.0F);
    player.setHeadYaw(yaw);
    world.getServer().getPlayerManager().getPlayerList().add(player);
    world.onPlayerConnected(player);
    return player;
  }

  public static Build roll(final ServerPlayerEntity player, final Roster roster) {
    final SkillTree tree = tree(roster);
    final List<Identifier> lines = new ArrayList<>();
    Skills.allBranches(player.getRegistryManager())
        .forEach(
            (id, branch) -> {
              if (branch.tree() == tree && branch.line() && branch.learnable()) {
                lines.add(id);
              }
            });
    return new Build(
        SkillPlan.lines(lines, player.getRandom()::nextDouble),
        roster.vampire() ? Optional.empty() : meleeKit(player));
  }

  public static void become(
      final ServerPlayerEntity player, final Roster roster, final Build build) {
    final int tier = roster.tier().orElse(0);
    final String id = roster.id().orElseThrow();
    final SkillTree tree = tree(roster);
    final int points =
        roster.vampire()
            ? TierPoints.vampire(tier)
            : TierPoints.hunter(ServerConfigService.current().skills().rankNeeds(), tier);
    if (roster.vampire()) {
      run(player, "turn");
      run(player, "stage " + id);
    } else {
      run(player, "swear");
      run(player, "rank " + id);
    }
    run(player, "skills " + tree.asString() + " points " + points);
    buySkills(player, tree, new HashSet<>(build.lines()));
    build.kit().flatMap(kit -> kitOf(player, kit)).ifPresent(kit -> arm(player, kit));
  }

  public static void ready(final ServerPlayerEntity player) {
    player.setHealth(player.getMaxHealth());
  }

  public static void rearm(final ServerPlayerEntity player) {
    if (!player.getMainHandStack().isEmpty()) {
      return;
    }
    final PlayerInventory inventory = player.getInventory();
    Spares.next(inventory.main, inventory.selectedSlot)
        .ifPresent(
            slot -> {
              final ItemStack spare = inventory.main.get(slot);
              inventory.main.set(slot, ItemStack.EMPTY);
              player.setStackInHand(Hand.MAIN_HAND, spare);
            });
  }

  private static void arm(final ServerPlayerEntity player, final HunterKit kit) {
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Registries.ITEM.get(kit.weapon())));
    for (int spare = 0; spare < SPARE_WEAPONS; spare++) {
      player.getInventory().insertStack(new ItemStack(Registries.ITEM.get(kit.weapon())));
    }
    kit.finisher()
        .ifPresent(
            finisher ->
                player.getInventory().insertStack(new ItemStack(Registries.ITEM.get(finisher))));
    if (player instanceof BalancePlayer fighter) {
      fighter.carry(kit);
    }
  }

  public static void grip(final BalancePlayer player, final boolean finishing) {
    player
        .carried()
        .ifPresent(
            kit -> {
              final PlayerInventory inventory = player.getInventory();
              Finishers.slot(
                      inventory.main.stream()
                          .map(stack -> Registries.ITEM.getId(stack.getItem()))
                          .toList(),
                      inventory.selectedSlot,
                      kit.hand(finishing))
                  .ifPresent(
                      slot -> {
                        final ItemStack held = player.getMainHandStack();
                        player.setStackInHand(Hand.MAIN_HAND, inventory.main.get(slot));
                        inventory.main.set(slot, held);
                      });
            });
  }

  private static SkillTree tree(final Roster roster) {
    return roster.vampire() ? SkillTree.VAMPIRE : SkillTree.HUNTER;
  }

  public static void leave(final ServerPlayerEntity player) {
    final MinecraftServer server = player.getServer();
    if (server != null) {
      server.getPlayerManager().remove(player);
    }
  }

  private static void run(final ServerPlayerEntity player, final String order) {
    final ServerCommandSource source = player.getCommandSource().withLevel(4).withSilent();
    player
        .getServer()
        .getCommandManager()
        .executeWithPrefix(source, "nightborn player @s " + order);
  }

  private static void buySkills(
      final ServerPlayerEntity player, final SkillTree tree, final Set<Identifier> lines) {
    final DynamicRegistryManager registries = player.getRegistryManager();
    final Map<Identifier, Skill> skills = Skills.allSkills(registries);
    final Map<Identifier, SkillBranch> branches = Skills.allBranches(registries);
    boolean bought = true;
    while (bought) {
      bought = false;
      final List<Identifier> order =
          SkillPlan.order(
              options(skills, branches, tree, SkillAttachment.get(player, tree)), lines);
      for (final Identifier skill : order) {
        if (SkillShop.buy(player, skill) == SkillPurchase.Verdict.ALLOWED) {
          bought = true;
          break;
        }
      }
    }
  }

  private static List<SkillPlan.Option> options(
      final Map<Identifier, Skill> skills,
      final Map<Identifier, SkillBranch> branches,
      final SkillTree tree,
      final TreeProgress progress) {
    final List<SkillPlan.Option> options = new ArrayList<>();
    skills.forEach(
        (id, skill) -> {
          final SkillBranch branch = branches.get(skill.branch());
          final int rank = progress.rank(id);
          if (branch != null
              && branch.tree() == tree
              && branch.learnable()
              && rank < skill.ranks().size()) {
            options.add(
                new SkillPlan.Option(
                    id, skill.branch(), !branch.line(), skill.ranks().get(rank).cost()));
          }
        });
    return options;
  }

  private static Map<Identifier, HunterKit> meleeKits(final ServerPlayerEntity player) {
    final Map<Identifier, HunterKit> melee = new TreeMap<>();
    player
        .getRegistryManager()
        .getOptional(GuildData.KIT)
        .ifPresent(
            kits ->
                kits.getIds()
                    .forEach(
                        id -> {
                          final HunterKit kit = kits.get(id);
                          if (kit != null && !kit.ranged()) {
                            melee.put(id, kit);
                          }
                        }));
    return melee;
  }

  private static Optional<Identifier> meleeKit(final ServerPlayerEntity player) {
    return HunterKit.pick(meleeKits(player), player.getRandom().nextDouble());
  }

  private static Optional<HunterKit> kitOf(final ServerPlayerEntity player, final Identifier id) {
    return Optional.ofNullable(meleeKits(player).get(id));
  }
}
