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
      final boolean censer, final TrickForm form, final boolean lit, final HitResult.Type aimed) {
    return censer && form == TrickForm.LONG && lit && aimed == HitResult.Type.MISS;
  }

  public static void swing(final ClientPlayerEntity player, @Nullable final HitResult aimed) {
    final ItemStack held = player.getMainHandStack();
    if (!player.isSpectator()
        && held.getItem() instanceof CenserFlailItem censer
        && sends(
            true,
            TrickComponents.form(held),
            censer.lit(held),
            aimed == null ? HitResult.Type.MISS : aimed.getType())
        && ClientPlayNetworking.canSend(CenserSwingPayload.ID)) {
      ClientPlayNetworking.send(CenserSwingPayload.INSTANCE);
    }
  }
}
