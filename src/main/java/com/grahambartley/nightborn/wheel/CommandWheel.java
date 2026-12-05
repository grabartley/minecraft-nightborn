package com.grahambartley.nightborn.wheel;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.moment.Moments;
import com.grahambartley.nightborn.network.ChooseWheelPayload;
import com.grahambartley.nightborn.network.CloseWheelPayload;
import com.grahambartley.nightborn.network.OpenWheelPayload;
import com.grahambartley.nightborn.skill.SkillTree;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public final class CommandWheel {

  public static final TagKey<Item> KEEPS_OWN_USE =
      TagKey.of(RegistryKeys.ITEM, Identifier.of(Nightborn.MOD_ID, "keeps_own_use"));

  public static final double REACH_SLACK = 1.0;

  private static final List<WheelSubject<?>> SUBJECTS = new CopyOnWriteArrayList<>();
  private static final Map<UUID, WheelMenu> MENUS = new ConcurrentHashMap<>();
  private static final BareHandTargets BARE_HAND = new BareHandTargets();

  private CommandWheel() {}

  public static void register() {
    ServerPlayNetworking.registerGlobalReceiver(
        ChooseWheelPayload.ID, (payload, context) -> choose(context.player(), payload));
    ServerPlayNetworking.registerGlobalReceiver(
        CloseWheelPayload.ID, (payload, context) -> close(context.player(), payload.entityId()));
    ServerPlayConnectionEvents.DISCONNECT.register(
        (handler, server) -> MENUS.remove(handler.getPlayer().getUuid()));
    UseEntityCallback.EVENT.register(CommandWheel::useBareHanded);
  }

  public static void bareHand(final Class<? extends Entity> type) {
    BARE_HAND.declare(type);
  }

  static boolean opensBareHanded(final Class<?> type) {
    return BARE_HAND.serves(type);
  }

  @SuppressWarnings("unchecked")
  public static <T extends Entity> WheelSubject<T> subject(
      final Class<T> type, final SkillTree theme) {
    final Optional<WheelSubject<?>> known =
        SUBJECTS.stream().filter(subject -> subject.serves(type, theme)).findFirst();
    if (known.isPresent()) {
      return (WheelSubject<T>) known.get();
    }
    final WheelSubject<T> subject = new WheelSubject<>(type, theme);
    SUBJECTS.add(subject);
    return subject;
  }

  public static ActionResult use(final PlayerEntity player, final Hand hand, final Entity target) {
    if (!WheelGate.opens(
        hand == Hand.MAIN_HAND,
        player.getStackInHand(hand).isIn(KEEPS_OWN_USE),
        player.isSpectator())) {
      return ActionResult.PASS;
    }
    if (!(player instanceof ServerPlayerEntity server)) {
      return ActionResult.SUCCESS;
    }
    return open(server, target) ? ActionResult.CONSUME : ActionResult.PASS;
  }

  static ActionResult useBareHanded(
      final PlayerEntity player,
      final World world,
      final Hand hand,
      final Entity target,
      @Nullable final EntityHitResult hit) {
    if (!opensBareHanded(target.getClass())
        || !WheelGate.opensBareHanded(
            hand == Hand.MAIN_HAND,
            player.getMainHandStack().isEmpty(),
            player.isSneaking(),
            player.isSpectator())
        || !(player instanceof ServerPlayerEntity server)) {
      return ActionResult.PASS;
    }
    return open(server, target) ? ActionResult.SUCCESS : ActionResult.PASS;
  }

  public static boolean open(final ServerPlayerEntity player, final Entity target) {
    return SUBJECTS.stream()
        .map(subject -> openWith(subject, player, target))
        .filter(Boolean::booleanValue)
        .findFirst()
        .orElse(false);
  }

  private static <T extends Entity> boolean openWith(
      final WheelSubject<T> subject, final ServerPlayerEntity player, final Entity target) {
    final Optional<T> cast = subject.cast(target);
    if (cast.isEmpty()) {
      return false;
    }
    final List<WheelEntry> entries = subject.entries(player, cast.get());
    if (entries.isEmpty()) {
      return false;
    }
    show(player, target, subject.theme(), subject.title(cast.get()), entries);
    return true;
  }

  public static void show(
      final ServerPlayerEntity player,
      final Entity target,
      final SkillTree theme,
      final Text title,
      final List<WheelEntry> entries) {
    final List<WheelEntry> shown =
        entries.subList(0, Math.min(entries.size(), OpenWheelPayload.MOST_ENTRIES));
    MENUS.put(
        player.getUuid(), new WheelMenu(target.getId(), shown, player.getServerWorld().getTime()));
    ServerPlayNetworking.send(player, new OpenWheelPayload(target.getId(), theme, title, shown));
  }

  public static boolean choose(final ServerPlayerEntity player, final ChooseWheelPayload payload) {
    final WheelMenu menu = MENUS.remove(player.getUuid());
    if (menu == null || Moments.locked(player)) {
      return false;
    }
    final Optional<WheelEntry> chosen =
        menu.find(payload.entityId(), payload.action(), payload.argument());
    final Entity target = player.getServerWorld().getEntityById(payload.entityId());
    final WheelChoice choice =
        WheelChoice.of(
            chosen.isPresent(),
            target != null,
            target != null && target.isAlive(),
            target != null && player.canInteractWithEntity(target, REACH_SLACK));
    if (choice != WheelChoice.ACCEPTED) {
      tell(player, choice, target);
      return false;
    }
    final boolean performed =
        SUBJECTS.stream()
            .filter(subject -> subject.has(chosen.get().action()))
            .anyMatch(subject -> performWith(subject, player, target, chosen.get()));
    if (!performed) {
      tell(player, WheelChoice.BUSY, target);
    }
    return performed;
  }

  public static void close(final ServerPlayerEntity player, final int entityId) {
    MENUS.computeIfPresent(player.getUuid(), (uuid, menu) -> menu.on(entityId) ? null : menu);
  }

  public record Holder(ServerPlayerEntity player, WheelMenu menu) {}

  public static Optional<Holder> holder(final Entity target) {
    if (MENUS.isEmpty() || !(target.getWorld() instanceof ServerWorld world)) {
      return Optional.empty();
    }
    return MENUS.entrySet().stream()
        .filter(open -> open.getValue().on(target.getId()))
        .flatMap(
            open ->
                world.getPlayerByUuid(open.getKey()) instanceof ServerPlayerEntity player
                    ? Stream.of(new Holder(player, open.getValue()))
                    : Stream.empty())
        .findFirst();
  }

  private static void tell(
      final ServerPlayerEntity player, final WheelChoice choice, final Entity target) {
    choice
        .line(target == null ? Text.empty() : target.getDisplayName())
        .ifPresent(line -> player.sendMessage(line, false));
  }

  private static <T extends Entity> boolean performWith(
      final WheelSubject<T> subject,
      final ServerPlayerEntity player,
      final Entity target,
      final WheelEntry chosen) {
    return subject.cast(target).filter(t -> subject.perform(player, t, chosen)).isPresent();
  }
}
