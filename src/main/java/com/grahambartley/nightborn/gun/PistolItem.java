package com.grahambartley.nightborn.gun;

import com.grahambartley.nightborn.config.GunSettings;
import com.grahambartley.nightborn.sound.NightbornSounds;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.util.GeckoLibUtil;

public class PistolItem extends GunItem implements GeoItem {

  public static final int DURABILITY = 200;
  static final String CONTROLLER = "lock";
  static final String CLIPS = "pistol";

  static final GunSounds SOUNDS =
      new GunSounds(
          NightbornSounds.PISTOL_SHOT,
          NightbornSounds.PISTOL_PRIME,
          NightbornSounds.PISTOL_PRIME_FOULED,
          NightbornSounds.PISTOL_SEAT,
          NightbornSounds.PISTOL_SEAT_FOULED,
          NightbornSounds.PISTOL_RAM,
          NightbornSounds.PISTOL_RAM_FOULED,
          NightbornSounds.GUN_POWDER,
          NightbornSounds.HAND_CROSSBOW_INTERRUPT);

  private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

  public PistolItem(final Settings settings) {
    super(settings);
  }

  @Override
  public GunProfile profile(final GunSettings settings) {
    return new GunProfile(
        settings.pistolDamage(),
        settings.pistolTrueBlocks(),
        settings.pistolSpentBlocks(),
        settings.pistolStaggerTicks(),
        settings.pistolReloadTicks(),
        settings.pistolShotsPerPowder(),
        settings.pistolSteadySpread(),
        settings.pistolShakenSpread(),
        settings.pistolSettleTicks(),
        settings.pistolShakenTicks(),
        GunTags.PISTOL_ROUNDS,
        CLIPS,
        SOUNDS);
  }

  @Override
  public void inventoryTick(
      final ItemStack stack,
      final World world,
      final Entity entity,
      final int slot,
      final boolean selected) {
    if (world instanceof ServerWorld server) {
      GeoItem.getOrAssignId(stack, server);
    }
    super.inventoryTick(stack, world, entity, slot, selected);
  }

  @Override
  public boolean canRepair(final ItemStack stack, final ItemStack ingredient) {
    return ingredient.isOf(Items.IRON_INGOT);
  }

  @Override
  public void registerControllers(final AnimatableManager.ControllerRegistrar controllers) {
    final int[] seenSparks = {-1};
    controllers.add(
        new AnimationController<>(
            this,
            CONTROLLER,
            0,
            state -> {
              final ItemStack stack = state.getData(DataTickets.ITEMSTACK);
              final GunState gun = stack == null ? GunState.EMPTY : GunComponents.state(stack);
              final boolean sparked = PistolClips.sparked(seenSparks[0], gun.sparks());
              seenSparks[0] = gun.sparks();
              return state.setAndContinue(
                  PistolClips.next(
                      state.getController().getCurrentRawAnimation(), gun.loaded(), sparked));
            }));
  }

  @Override
  public AnimatableInstanceCache getAnimatableInstanceCache() {
    return cache;
  }
}
