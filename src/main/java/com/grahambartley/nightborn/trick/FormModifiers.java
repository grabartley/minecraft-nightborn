package com.grahambartley.nightborn.trick;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.gear.WeaponStats;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;

public final class FormModifiers {

  public static final Identifier REACH_ID = Identifier.of(Nightborn.MOD_ID, "trick_reach");

  private FormModifiers() {}

  public static AttributeModifiersComponent of(final FormStats stats) {
    final AttributeModifiersComponent.Builder builder =
        AttributeModifiersComponent.builder()
            .add(
                EntityAttributes.GENERIC_ATTACK_DAMAGE,
                new EntityAttributeModifier(
                    Item.BASE_ATTACK_DAMAGE_MODIFIER_ID,
                    WeaponStats.damageModifier(stats.damage()),
                    EntityAttributeModifier.Operation.ADD_VALUE),
                AttributeModifierSlot.MAINHAND)
            .add(
                EntityAttributes.GENERIC_ATTACK_SPEED,
                new EntityAttributeModifier(
                    Item.BASE_ATTACK_SPEED_MODIFIER_ID,
                    WeaponStats.speedModifier(stats.attackTicks()),
                    EntityAttributeModifier.Operation.ADD_VALUE),
                AttributeModifierSlot.MAINHAND);
    if (stats.reach() > 0.0) {
      builder.add(
          EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE,
          new EntityAttributeModifier(
              REACH_ID, stats.reach(), EntityAttributeModifier.Operation.ADD_VALUE),
          AttributeModifierSlot.MAINHAND);
    }
    return builder.build().withShowInTooltip(false);
  }
}
