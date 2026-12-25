package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.ammo.CrossbowAmmo;
import com.grahambartley.nightborn.censer.CenserComponents;
import com.grahambartley.nightborn.dismember.Dismemberment;
import com.grahambartley.nightborn.dismember.HandLimits;
import com.grahambartley.nightborn.dismember.HandRules;
import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.guild.raiding.RaidOrders;
import com.grahambartley.nightborn.holy.HolyWater;
import com.grahambartley.nightborn.mob.brain.ActionReadiness;
import com.grahambartley.nightborn.mob.brain.Mind;
import com.grahambartley.nightborn.mob.combat.MobFighting;
import com.grahambartley.nightborn.server.ServerConfigService;
import com.grahambartley.nightborn.trick.FormChanges;
import com.grahambartley.nightborn.trick.TrickCasts;
import com.grahambartley.nightborn.trick.TrickWeaponItem;
import com.grahambartley.nightborn.vampire.Vampires;
import com.grahambartley.nightborn.ward.CrucifixRaising;
import com.grahambartley.shared.guns.api.GunShooting;
import com.grahambartley.shared.guns.api.GunSupply;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ChargedProjectilesComponent;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.thrown.PotionEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

final class HunterTactics<T extends MobEntity & GuildFighter> implements MobFighting.Moves {

  static final float BOLT_SPEED = 1.6F;
  static final float BOLT_SPREAD = 6.0F;
  static final float THROW_SPEED = 0.75F;
  static final float THROW_SPREAD = 8.0F;

  private final T hunter;
  private final HunterActionTimer timer = new HunterActionTimer();
  private final DrawnWeapon drawn = new DrawnWeapon();
  private final CrucifixLowering lowering = new CrucifixLowering();
  private final CloseQuarters quarters = new CloseQuarters();
  private final Sidearm sidearm = new Sidearm();
  private final GunSidearm gunSidearm = new GunSidearm();
  private final Supplier<Mind> mind;
  private HunterKit.Grip grip = HunterKit.Grip.FIGHT;
  private HunterKit.Grip pending = HunterKit.Grip.FIGHT;

  HunterTactics(final T hunter, final Supplier<Mind> mind) {
    this.hunter = hunter;
    this.mind = mind;
  }

  boolean shoots() {
    final HunterKit kit = hunter.carriedKit();
    return kit != null
        && kit.ranged()
        && hunter.belt().bolts() > 0
        && grip == HunterKit.Grip.FIGHT
        && !quarters.close()
        && wields(kit, HunterKit.Grip.FIGHT);
  }

  boolean carriesStake() {
    final HunterKit kit = hunter.carriedKit();
    return kit != null && kit.stake().isPresent() && wields(kit, HunterKit.Grip.FINISH);
  }

  void drawStake() {
    final HunterKit kit = hunter.carriedKit();
    if (kit == null || kit.stake().isEmpty()) {
      return;
    }
    grip = HunterKit.Grip.FINISH;
    pending = HunterKit.Grip.FINISH;
    hunter.equipStack(EquipmentSlot.MAINHAND, weapon(kit, HunterKit.Grip.FINISH));
    hunter.show(HunterAction.DRAW_WEAPON);
  }

  private boolean wields(final HunterKit kit, final HunterKit.Grip wanted) {
    return GuildData.item(kit.main(wanted, hunter.carriedRare()))
        .map(item -> HandLimits.wields(hunter, item))
        .orElse(true);
  }

  private ItemStack weapon(final HunterKit kit, final HunterKit.Grip wanted) {
    final ItemStack weapon = stack(Optional.of(kit.main(wanted, hunter.carriedRare())));
    CenserComponents.fullCharge(hunter.getRegistryManager(), weapon)
        .ifPresent(full -> weapon.set(CenserComponents.INCENSE, hunter.belt().incense(full)));
    if (wanted == HunterKit.Grip.FIGHT && kit.ranged() && hunter.belt().bolts() > 0) {
      kit.bolt()
          .ifPresent(
              bolt ->
                  weapon.set(
                      DataComponentTypes.CHARGED_PROJECTILES,
                      ChargedProjectilesComponent.of(stack(Optional.of(bolt)))));
    }
    return weapon;
  }

  GunSupply gunSupply() {
    final HunterKit kit = hunter.carriedKit();
    return kit == null
        ? new BeltGunSupply(hunter.belt(), Optional.empty())
        : GunSidearm.supply(hunter.belt(), kit, silverRaid());
  }

  void showGunwork(final String clip, final String action) {
    gunSidearm.gunwork(clip, action);
    final HunterAction pose = HunterAction.byAnimation(clip);
    if (pose.timed()) {
      timer.cancel();
      timer.begin(pose);
      hunter.show(pose);
    }
  }

  private boolean silverRaid() {
    return hunter instanceof HunterEntity enlisted
        && enlisted.raid().map(RaidOrders::silver).orElse(false);
  }

  private ItemStack resting(final HunterKit kit) {
    if (hunter.belt().carriesGun()) {
      return gunSidearm.resting(hunter, kit, silverRaid());
    }
    final Optional<Identifier> off = kit.off(grip, hunter.crucifix(), hunter.carriedRare());
    return off.filter(HunterKit.HAND_CROSSBOW::equals).isPresent()
        ? sidearm.stack(hunter, kit.bolt())
        : stack(off);
  }

  private void draw(final HunterKit kit) {
    hunter.equipStack(
        EquipmentSlot.MAINHAND, wields(kit, grip) ? weapon(kit, grip) : ItemStack.EMPTY);
    hold(resting(kit));
    hunter.playSound(SoundEvents.ITEM_ARMOR_EQUIP_LEATHER.value(), 1.0F, 1.0F);
    hunter.speak(HunterVoice.ALERT);
  }

  private void grip(final HunterKit kit, final HunterKit.Grip wanted) {
    final ItemStack held = hunter.getMainHandStack();
    switch (HandRules.grip(
        hunter.armed(),
        !held.isEmpty(),
        !held.isEmpty() && HandLimits.wields(hunter, held),
        wields(kit, wanted))) {
      case DRAW -> {
        grip = wanted;
        hunter.equipStack(EquipmentSlot.MAINHAND, weapon(kit, wanted));
      }
      case EMPTY -> hunter.equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
      case KEEP -> {
        if (hunter.armed()
            && wields(kit, wanted)
            && !timer.busy()
            && kit.swaps(
                held.isEmpty()
                    ? Optional.empty()
                    : Optional.of(Registries.ITEM.getId(held.getItem())),
                wanted,
                hunter.carriedRare())) {
          pending = wanted;
          timer.begin(HunterAction.SHEATHE_WEAPON);
        }
      }
    }
  }

  private void finishSwap(final HunterKit kit) {
    if (!hunter.armed()) {
      pending = HunterKit.Grip.FIGHT;
      return;
    }
    grip = pending;
    hunter.equipStack(EquipmentSlot.MAINHAND, weapon(kit, grip));
    if (!CrucifixRaising.raised(hunter)) {
      hold(resting(kit));
    }
    timer.begin(HunterAction.DRAW_WEAPON);
  }

  void sheathe() {
    drawn.sheathe();
    lowering.stop();
    timer.cancel();
    grip = HunterKit.Grip.FIGHT;
    pending = HunterKit.Grip.FIGHT;
    hunter.setArmed(false);
    hunter.equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
    hold(ItemStack.EMPTY);
    hunter.show(HunterAction.NONE);
  }

  void shoot() {
    if (hunter.belt().bolts() > 0 && timer.begin(HunterAction.CROSSBOW_SHOT)) {
      hunter.playSound(SoundEvents.ITEM_CROSSBOW_LOADING_END.value(), 1.0F, 1.0F);
    }
  }

  private void ready(final HunterKit kit, final boolean hunting) {
    final boolean armed = drawn.tick(hunting);
    if (armed == hunter.armed()) {
      return;
    }
    hunter.setArmed(armed);
    grip = HunterKit.Grip.FIGHT;
    pending = HunterKit.Grip.FIGHT;
    if (armed) {
      draw(kit);
    } else {
      timer.cancel();
      hunter.equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
      hold(ItemStack.EMPTY);
    }
  }

  private boolean finishes(final HunterKit kit, final LivingEntity target) {
    return kit.stake().isPresent()
        && Vampires.isVampire(target)
        && Downed.helpless(target)
        && hunter.finishing().on(target.getUuid());
  }

  @Override
  public void tick() {
    final HunterKit kit = hunter.carriedKit();
    if (kit == null) {
      return;
    }
    final boolean lowered = CrucifixRaising.tick(hunter, ServerConfigService.current().wards());
    final LivingEntity target = hunter.getTarget();
    final boolean hunting = target != null && target.isAlive();
    ready(kit, hunting);
    grip(
        kit,
        hunting
            ? quarters.grip(
                kit,
                hunter.belt().bolts() > 0,
                hunter.distanceTo(target),
                CloseQuarters.reachable(target.getY() - hunter.getY(), target.isOnGround()),
                finishes(kit, target))
            : HunterKit.Grip.FIGHT);
    final HunterAction before = timer.action();
    final HunterActionTimer.Step step = timer.tick();
    if (step == HunterActionTimer.Step.RELEASE && hunting) {
      release(kit, target);
    }
    if (step == HunterActionTimer.Step.DONE && before == HunterAction.SHEATHE_WEAPON) {
      finishSwap(kit);
    }
    sidearm.tick(hunter, kit.bolt(), hunting ? target : null);
    gunSidearm.tick(hunter, hunting ? target : null);
    if (timer.busy()) {
      hunter.show(timer.action());
      return;
    }
    if (Sidearm.reloading(hunter)) {
      hunter.show(Sidearm.reload(hunter.getMainArm()));
      return;
    }
    if (GunShooting.reloading(hunter)) {
      hunter.show(gunSidearm.reloadPose());
      return;
    }
    final HunterAction pose = lowering.tick(CrucifixRaising.raised(hunter), lowered);
    if (pose == HunterAction.NONE) {
      hold(hunter.armed() ? resting(kit) : ItemStack.EMPTY);
    }
    hunter.show(pose);
  }

  @Override
  public List<ActionReadiness> actions() {
    final HunterKit kit = hunter.carriedKit();
    final LivingEntity target = hunter.getTarget();
    if (kit == null || target == null || !target.isAlive()) {
      return List.of();
    }
    final HunterSupport.Moment moment =
        new HunterSupport.Moment(
            hunter.foeOf(target),
            hunter.distanceTo(target),
            timer.busy(),
            timer.canThrow(),
            CrucifixRaising.raised(hunter),
            CrucifixRaising.resting(hunter));
    final List<ActionReadiness> actions =
        new ArrayList<>(
            HunterSupport.actions(
                hunter.belt().holyWater() > 0,
                kit.raisesCrucifix()
                    && hunter.crucifix().isPresent()
                    && !hunter.belt().carriesGun(),
                kit.handCrossbow().map(carried -> Sidearm.ready(hunter)),
                hunter.belt().carriesPistol()
                    ? Optional.of(GunSidearm.ready(hunter, hunter.getOffHandStack()))
                    : Optional.empty(),
                hunter.belt().carriesMusketoon()
                    ? Optional.of(
                        GunSidearm.ready(hunter, hunter.belt().gun())
                            && MusketoonAim.clear(hunter, target))
                    : Optional.empty(),
                moment,
                ServerConfigService.current().wards().crucifixRange()));
    HunterSupport.changeForm(
            hunter.getMainHandStack().getItem() instanceof TrickWeaponItem,
            FormChanges.busy(hunter),
            TrickCasts.opensLong(hunter),
            moment)
        .ifPresent(actions::add);
    HunterSupport.cast(
            TrickCasts.castsNow(hunter),
            TrickCasts.casting(hunter),
            TrickCasts.cooling(hunter),
            moment)
        .ifPresent(actions::add);
    return actions;
  }

  @Override
  public boolean act(final Identifier action) {
    final HunterKit kit = hunter.carriedKit();
    if (kit == null) {
      return false;
    }
    if (HunterSupport.HAND_CROSSBOW_ACTION.equals(action)) {
      final LivingEntity target = hunter.getTarget();
      if (target == null
          || timer.busy()
          || !Sidearm.fire(hunter, target, mind.get().sharpness().blur())) {
        return false;
      }
      lowering.stop();
      timer.begin(Sidearm.shot(hunter.getMainArm()));
      hunter.show(timer.action());
      return true;
    }
    if (HunterSupport.PISTOL_ACTION.equals(action)) {
      if (hunter.getTarget() == null
          || !GunSidearm.ready(hunter, hunter.getOffHandStack())
          || !timer.begin(GunSidearm.aim(hunter.getOffHandStack(), hunter.getMainArm()))) {
        return false;
      }
      lowering.stop();
      hunter.show(timer.action());
      return true;
    }
    if (HunterSupport.MUSKETOON_ACTION.equals(action)) {
      final ItemStack gun = hunter.belt().gun();
      if (hunter.getTarget() == null
          || !hunter.belt().carriesMusketoon()
          || !GunSidearm.ready(hunter, gun)
          || !MusketoonAim.clear(hunter, hunter.getTarget())
          || timer.busy()) {
        return false;
      }
      hold(gun);
      if (!timer.begin(GunSidearm.aim(gun, hunter.getMainArm()))) {
        return false;
      }
      lowering.stop();
      hunter.show(timer.action());
      return true;
    }
    if (HunterSupport.CHANGE_FORM.equals(action)) {
      if (!(hunter.getMainHandStack().getItem() instanceof TrickWeaponItem)
          || FormChanges.busy(hunter)) {
        return false;
      }
      FormChanges.press(hunter);
      return FormChanges.busy(hunter);
    }
    if (HunterSupport.TRICK_CAST.equals(action)) {
      return TrickCasts.start(hunter);
    }
    if (HunterSupport.HOLY_WATER.equals(action)) {
      if (hunter.belt().holyWater() <= 0 || !timer.begin(HunterAction.THROW_HOLY_WATER)) {
        return false;
      }
      lowering.stop();
      hold(splash());
      hunter.show(timer.action());
      return true;
    }
    if (HunterSupport.CRUCIFIX.equals(action) && kit.raisesCrucifix()) {
      if (CrucifixRaising.raised(hunter)) {
        return true;
      }
      hold(stack(hunter.crucifix()));
      if (!CrucifixRaising.raise(hunter, Hand.OFF_HAND, ServerConfigService.current().wards())) {
        hold(resting(kit));
        return false;
      }
      hunter.show(HunterAction.RAISE_CRUCIFIX);
      return true;
    }
    return false;
  }

  private void release(final HunterKit kit, final LivingEntity target) {
    if (timer.action() == GunSidearm.aim(hunter.getOffHandStack(), hunter.getMainArm())) {
      timer.cancel();
      if (!hunter.belt().carriesMusketoon() || MusketoonAim.clear(hunter, target)) {
        GunSidearm.fire(hunter, target, mind.get().sharpness().blur());
      }
      return;
    }
    if (timer.action() == HunterAction.CROSSBOW_SHOT) {
      final ItemStack bolt = stack(kit.bolt());
      if (bolt.getItem() instanceof CrossbowAmmo ammo && hunter.belt().takeBolt()) {
        launch(
            ammo.createProjectile(
                hunter.getWorld(), hunter, bolt, hunter.getMainHandStack(), false),
            target,
            target.getBodyY(1.0 / 3.0),
            BOLT_SPEED,
            BOLT_SPREAD);
        hunter.playSound(SoundEvents.ITEM_CROSSBOW_SHOOT, 1.0F, 1.0F);
      }
      return;
    }
    if (timer.action() == HunterAction.THROW_HOLY_WATER && hunter.belt().takeHolyWater()) {
      final PotionEntity potion = new PotionEntity(hunter.getWorld(), hunter);
      potion.setItem(splash());
      launch(potion, target, target.getEyeY(), THROW_SPEED, THROW_SPREAD);
      hunter.playSound(SoundEvents.ENTITY_SPLASH_POTION_THROW, 1.0F, 1.0F);
      hold(resting(kit));
    }
  }

  private void launch(
      final ProjectileEntity projectile,
      final LivingEntity target,
      final double aimY,
      final float speed,
      final float spread) {
    final double dx = target.getX() - hunter.getX();
    final double dz = target.getZ() - hunter.getZ();
    projectile.setVelocity(dx, Aim.rise(aimY, projectile.getY(), dx, dz), dz, speed, spread);
    hunter.getWorld().spawnEntity(projectile);
  }

  private boolean hold(final ItemStack stack) {
    if (ItemStack.areEqual(hunter.getOffHandStack(), stack)
        || !HandRules.holdsOffHand(Dismemberment.state(hunter), stack.isEmpty())) {
      return false;
    }
    hunter.equipStack(EquipmentSlot.OFFHAND, stack);
    return true;
  }

  private static ItemStack splash() {
    return PotionContentsComponent.createStack(Items.SPLASH_POTION, HolyWater.POTION);
  }

  private static ItemStack stack(final Optional<Identifier> id) {
    return id.flatMap(GuildData::item).map(ItemStack::new).orElse(ItemStack.EMPTY);
  }
}
