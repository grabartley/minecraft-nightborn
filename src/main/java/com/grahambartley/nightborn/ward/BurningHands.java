package com.grahambartley.nightborn.ward;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.censer.CenserComponents;
import com.grahambartley.nightborn.coating.Coatings;
import com.grahambartley.nightborn.holy.HolyWater;
import com.grahambartley.shared.guns.api.GunContents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public final class BurningHands {

  public static final TagKey<Item> BURNS_VAMPIRE_HANDS =
      TagKey.of(RegistryKeys.ITEM, Identifier.of(Nightborn.MOD_ID, "burns_vampire_hands"));

  private BurningHands() {}

  public static boolean burns(final boolean tagged, final boolean coated, final boolean holyWater) {
    return tagged || coated || holyWater;
  }

  public static boolean burns(final ItemStack stack) {
    return !stack.isEmpty()
        && (burns(
                stack.isIn(BURNS_VAMPIRE_HANDS),
                stack.contains(Coatings.COAT),
                HolyWater.isHolyWater(stack))
            || burnsLoaded(GunContents.of(stack))
            || CenserComponents.burning(stack));
  }

  private static boolean burnsLoaded(final GunContents gun) {
    return burns(gun.chamber()) || gun.rounds().stream().anyMatch(BurningHands::burns);
  }

  public static boolean burnsHands(final LivingEntity entity) {
    return entity.isHolding(BurningHands::burns);
  }
}
