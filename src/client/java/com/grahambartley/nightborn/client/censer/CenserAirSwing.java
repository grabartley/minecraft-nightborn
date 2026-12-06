package com.grahambartley.nightborn.client.censer;

import com.grahambartley.nightborn.censer.CenserFlailItem;
import com.grahambartley.nightborn.network.CenserSwingPayload;
import com.grahambartley.nightborn.trick.TrickComponents;
import com.grahambartley.nightborn.trick.TrickForm;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.HitResult;
import org.jetbrains.annotations.Nullable;

public final class CenserAirSwing {

  private CenserAirSwing() {}

  public static boolean sends(
      final TrickForm form, final boolean lit, @Nullable final HitResult aimed) {
    return form == TrickForm.LONG && lit && aimed != null && aimed.getType() == HitResult.Type.MISS;
  }

  public static void swing(final ClientPlayerEntity player, @Nullable final HitResult aimed) {
    final ItemStack held = player.getMainHandStack();
    if (!player.isSpectator()
        && held.getItem() instanceof CenserFlailItem censer
        && sends(TrickComponents.form(held), censer.lit(held), aimed)
        && ClientPlayNetworking.canSend(CenserSwingPayload.ID)) {
      ClientPlayNetworking.send(CenserSwingPayload.INSTANCE);
    }
  }
}
