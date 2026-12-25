package com.grahambartley.nightborn.gun;

import com.grahambartley.shared.guns.api.GunContents;
import com.grahambartley.shared.guns.api.GunItem;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class WheellockItem extends GunItem implements GeoItem {

  static final String CONTROLLER = "lock";

  private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

  public WheellockItem(final Identifier gun, final Settings settings) {
    super(gun, settings);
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
  public void registerControllers(final AnimatableManager.ControllerRegistrar controllers) {
    final int[] seenSparks = {-1};
    controllers.add(
        new AnimationController<>(
            this,
            CONTROLLER,
            0,
            state -> {
              final ItemStack stack = state.getData(DataTickets.ITEMSTACK);
              final GunContents gun = GunContents.of(stack == null ? ItemStack.EMPTY : stack);
              final boolean sparked = PistolClips.sparked(seenSparks[0], gun.sparks());
              seenSparks[0] = gun.sparks();
              return state.setAndContinue(
                  PistolClips.next(
                      state.getController().getCurrentRawAnimation(),
                      !gun.chamber().isEmpty(),
                      sparked));
            }));
  }

  @Override
  public AnimatableInstanceCache getAnimatableInstanceCache() {
    return cache;
  }
}
