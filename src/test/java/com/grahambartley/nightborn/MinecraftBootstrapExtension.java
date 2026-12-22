package com.grahambartley.nightborn;

import com.grahambartley.nightborn.accessory.AccessoryFeatures;
import com.grahambartley.nightborn.ammo.AmmoItems;
import com.grahambartley.nightborn.ammo.GarlicFumesEffect;
import com.grahambartley.nightborn.batform.BatFormPowers;
import com.grahambartley.nightborn.blood.BloodItems;
import com.grahambartley.nightborn.clothing.ClothingFeatures;
import com.grahambartley.nightborn.coffin.Coffins;
import com.grahambartley.nightborn.coffin.RestedEffect;
import com.grahambartley.nightborn.decor.DecorBlockEntities;
import com.grahambartley.nightborn.decor.DecorBlocks;
import com.grahambartley.nightborn.decor.DecorEntities;
import com.grahambartley.nightborn.eldest.EldestSpoils;
import com.grahambartley.nightborn.enchant.EnchantFeatures;
import com.grahambartley.nightborn.faith.FaithPowers;
import com.grahambartley.nightborn.gear.GearBlocks;
import com.grahambartley.nightborn.gear.GearItems;
import com.grahambartley.nightborn.guild.ContractItems;
import com.grahambartley.nightborn.guild.GuildMobs;
import com.grahambartley.nightborn.guild.party.TentBlocks;
import com.grahambartley.nightborn.guild.rite.SanctuaryEffect;
import com.grahambartley.nightborn.gun.GunFeatures;
import com.grahambartley.nightborn.holy.HolyWater;
import com.grahambartley.nightborn.hunter.HunterAttributes;
import com.grahambartley.nightborn.journal.JournalItems;
import com.grahambartley.nightborn.lord.LordPowers;
import com.grahambartley.nightborn.mind.MindAttributes;
import com.grahambartley.nightborn.mind.MindEffect;
import com.grahambartley.nightborn.mind.MindPowers;
import com.grahambartley.nightborn.mob.NightbornMobs;
import com.grahambartley.nightborn.occult.OccultAttributes;
import com.grahambartley.nightborn.occult.OccultPowers;
import com.grahambartley.nightborn.occult.RestlessDead;
import com.grahambartley.nightborn.seeker.SeekerPowers;
import com.grahambartley.nightborn.sight.SightPowers;
import com.grahambartley.nightborn.skill.CommonPowers;
import com.grahambartley.nightborn.slayer.SlayerPowers;
import com.grahambartley.nightborn.sun.ParasolItems;
import com.grahambartley.nightborn.trap.TrapPowers;
import com.grahambartley.nightborn.trick.CountedSmithingRecipe;
import com.grahambartley.nightborn.trick.TrickComponents;
import com.grahambartley.nightborn.trick.TrickItems;
import com.grahambartley.nightborn.vampire.VampireAttributes;
import com.grahambartley.nightborn.vanish.VanishPowers;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.Bootstrap;
import net.minecraft.SharedConstants;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

public final class MinecraftBootstrapExtension implements BeforeAllCallback {

  private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);

  @Override
  public void beforeAll(final ExtensionContext context) {
    if (!INITIALIZED.compareAndSet(false, true)) {
      return;
    }
    SharedConstants.createGameVersion();
    Bootstrap.initialize();
    DecorBlocks.initialize();
    DecorBlockEntities.initialize();
    Coffins.initialize();
    DecorEntities.initialize();
    HunterAttributes.register();
    MindAttributes.register();
    OccultAttributes.register();
    VampireAttributes.register();
    MindEffect.register();
    GearBlocks.initialize();
    GearItems.register();
    EnchantFeatures.register();
    ClothingFeatures.register();
    AccessoryFeatures.register();
    AmmoItems.register();
    GunFeatures.register();
    TentBlocks.register();
    BatFormPowers.register();
    FaithPowers.register();
    LordPowers.register();
    MindPowers.register();
    OccultPowers.register();
    SeekerPowers.register();
    SightPowers.register();
    CommonPowers.register();
    SlayerPowers.register();
    TrapPowers.register();
    VanishPowers.register();
    Objects.requireNonNull(HolyWater.POTION);
    Objects.requireNonNull(BloodItems.BLOOD_BOTTLE);
    Objects.requireNonNull(EldestSpoils.ASHEN_SILVER_STAKE);
    Objects.requireNonNull(ContractItems.HUNTER_CONTRACT);
    Objects.requireNonNull(JournalItems.HUNTER_JOURNAL);
    Objects.requireNonNull(NightbornMobs.VAMPIRE_BAT);
    Objects.requireNonNull(GuildMobs.HUNTER);
    Objects.requireNonNull(RestlessDead.TYPE);
    Objects.requireNonNull(GarlicFumesEffect.ENTRY);
    Objects.requireNonNull(ParasolItems.PARASOL);
    Objects.requireNonNull(RestedEffect.ENTRY);
    Objects.requireNonNull(SanctuaryEffect.ENTRY);
    Objects.requireNonNull(TrickComponents.FORM);
    Objects.requireNonNull(TrickItems.SAW_BLADE);
    Objects.requireNonNull(CountedSmithingRecipe.SERIALIZER);
  }
}
