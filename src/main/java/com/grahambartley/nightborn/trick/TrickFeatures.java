package com.grahambartley.nightborn.trick;

import com.grahambartley.nightborn.network.CastPayload;
import com.grahambartley.nightborn.network.ChangeFormPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class TrickFeatures {

  private TrickFeatures() {}

  public static void register() {
    TrickComponents.register();
    TrickItems.register();
    CountedSmithingRecipe.register();
    TrickStamp.register();
    TrickBlows.register();
    FormChanges.register();
    TrickEntities.register();
    TrickCasts.register();
    ServerPlayNetworking.registerGlobalReceiver(
        ChangeFormPayload.ID, (payload, context) -> FormChanges.press(context.player()));
    ServerPlayNetworking.registerGlobalReceiver(
        CastPayload.ID, (payload, context) -> TrickCasts.start(context.player()));
  }
}
