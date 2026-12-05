package com.grahambartley.nightborn.client.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CastChainRendererTest {

  @ParameterizedTest(name = "{0}")
  @CsvSource({
    "nightborn:silver_chain, nightborn:textures/entity/silver_chain.png, nightborn:textures/entity/silver_chain_links.png",
    "nightborn:ashen_silver_chain, nightborn:textures/entity/ashen_silver_chain.png, nightborn:textures/entity/ashen_silver_chain_links.png"
  })
  @DisplayName("a cast draws its hook and links in the grade of the chain that threw it")
  void textures(final String weapon, final String hook, final String links) {
    assertEquals(Identifier.of(hook), CastChainRenderer.texture(Identifier.of(weapon)));
    assertEquals(Identifier.of(links), CastChainRenderer.links(Identifier.of(weapon)));
  }
}
