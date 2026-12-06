package com.grahambartley.nightborn.trick;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.gear.WeaponStats;
import java.util.Optional;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;

public final class FormModifiers {

  public static final Identifier REACH_ID = Identifier.of(Nightborn.MOD_ID, "trick_reach");
  public static final Identifier BRACE_SPEED_ID =
      Identifier.of(Nightborn.MOD_ID, "trick_brace_speed");
  public static final Identifier BRACE_JUMP_ID =
      Identifier.of(Nightborn.MOD_ID, "trick_brace_jump");

  private FormModifiers() {}

  public static AttributeModifiersComponent of(final FormStats stats) {
    return of(stats, Optional.empty());
  }

  public static AttributeModifiersComponent of(
      final FormStats stats, final Optional<TrickBrace> brace) {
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
    brace.ifPresent(
        braced ->
            builder
                .add(
                    EntityAttributes.GENERIC_MOVEMENT_SPEED,
                    new EntityAttributeModifier(
                        BRACE_SPEED_ID,
                        braced.speedModifier(),
                        EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL),
                    AttributeModifierSlot.MAINHAND)
                .add(
                    EntityAttributes.GENERIC_JUMP_STRENGTH,
                    new EntityAttributeModifier(
                        BRACE_JUMP_ID,
                        braced.jumpModifier(),
                        EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL),
                    AttributeModifierSlot.MAINHAND));
    return builder.build().withShowInTooltip(false);
  }
}
