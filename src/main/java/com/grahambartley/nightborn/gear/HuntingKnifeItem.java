package com.grahambartley.nightborn.gear;

import com.grahambartley.nightborn.config.GearSettings;
import com.grahambartley.nightborn.server.ServerConfigService;
import net.minecraft.block.BlockState;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public class HuntingKnifeItem extends ToolItem implements GeoItem {

  private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

  public HuntingKnifeItem(final Settings settings) {
    super(
        ToolMaterials.IRON,
        settings.attributeModifiers(
            modifiers(
                GearSettings.HUNTING_KNIFE_DAMAGE.defaultValue(),
                GearSettings.HUNTING_KNIFE_BLOW_TICKS.defaultValue())));
  }

  public static AttributeModifiersComponent modifiers(final int damage, final int blowTicks) {
    return AttributeModifiersComponent.builder()
        .add(
            EntityAttributes.GENERIC_ATTACK_DAMAGE,
            new EntityAttributeModifier(
                BASE_ATTACK_DAMAGE_MODIFIER_ID,
                WeaponStats.damageModifier(damage),
                EntityAttributeModifier.Operation.ADD_VALUE),
            AttributeModifierSlot.MAINHAND)
        .add(
            EntityAttributes.GENERIC_ATTACK_SPEED,
            new EntityAttributeModifier(
                BASE_ATTACK_SPEED_MODIFIER_ID,
                WeaponStats.speedModifier(blowTicks),
                EntityAttributeModifier.Operation.ADD_VALUE),
            AttributeModifierSlot.MAINHAND)
        .build();
  }

  @Override
  public void inventoryTick(
      final ItemStack stack,
      final World world,
      final Entity entity,
      final int slot,
      final boolean selected) {
    if (!world.isClient()) {
      KnifeStamp.stamp(stack, ServerConfigService.current().gear());
    }
  }

  @Override
  public boolean canMine(
      final BlockState state, final World world, final BlockPos pos, final PlayerEntity miner) {
    return !miner.isCreative();
  }

  @Override
  public boolean postHit(
      final ItemStack stack, final LivingEntity target, final LivingEntity attacker) {
    return true;
  }

  @Override
  public void postDamageEntity(
      final ItemStack stack, final LivingEntity target, final LivingEntity attacker) {
    stack.damage(1, attacker, EquipmentSlot.MAINHAND);
  }

  @Override
  public void registerControllers(final AnimatableManager.ControllerRegistrar controllers) {}

  @Override
  public AnimatableInstanceCache getAnimatableInstanceCache() {
    return cache;
  }
}
