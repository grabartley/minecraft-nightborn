package com.grahambartley.nightborn.client.censer;

import com.grahambartley.nightborn.censer.CenserEntities;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public final class CenserClientFeatures {

  private CenserClientFeatures() {}

  public static void register() {
    EntityRendererRegistry.register(CenserEntities.CENSER_SMOKE, CenserSmokeRenderer::new);
  }
}
