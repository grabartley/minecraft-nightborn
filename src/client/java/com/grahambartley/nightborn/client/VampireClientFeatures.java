package com.grahambartley.nightborn.client;

import com.grahambartley.nightborn.Nightborn;
import com.grahambartley.nightborn.blood.BloodItems;
import com.grahambartley.nightborn.client.accessory.InsightReadout;
import com.grahambartley.nightborn.client.anim.HeldKicks;
import com.grahambartley.nightborn.client.anim.PlayerClips;
import com.grahambartley.nightborn.client.anim.RigClipWatch;
import com.grahambartley.nightborn.client.gear.ChangeFormKey;
import com.grahambartley.nightborn.client.gear.FireOffHandKey;
import com.grahambartley.nightborn.client.gear.GunTooltip;
import com.grahambartley.nightborn.client.gear.HandCrossbowModel;
import com.grahambartley.nightborn.client.gear.HuntingKnifeModel;
import com.grahambartley.nightborn.client.gear.PistolModel;
import com.grahambartley.nightborn.client.gear.TrickWeaponModel;
import com.grahambartley.nightborn.client.gore.BloodFx;
import com.grahambartley.nightborn.client.limb.TakeOffLimbKey;
import com.grahambartley.nightborn.client.mirror.MirrorScreen;
import com.grahambartley.nightborn.client.moment.CeremonyFx;
import com.grahambartley.nightborn.client.moment.CeremonyView;
import com.grahambartley.nightborn.client.name.StageNameView;
import com.grahambartley.nightborn.client.particle.FlatDecalParticle;
import com.grahambartley.nightborn.client.sight.RevealView;
import com.grahambartley.nightborn.client.smoke.SmokeFx;
import com.grahambartley.nightborn.client.sun.ParasolModel;
import com.grahambartley.nightborn.client.sun.ParasolScorch;
import com.grahambartley.nightborn.client.vomit.VomitFx;
import com.grahambartley.nightborn.client.wound.PlayerLimbFeature;
import com.grahambartley.nightborn.client.wound.PlayerWoundFeature;
import com.grahambartley.nightborn.gear.GearItems;
import com.grahambartley.nightborn.gear.HandCrossbowItem;
import com.grahambartley.nightborn.gun.GunItems;
import com.grahambartley.nightborn.network.ToggleLevitationPayload;
import com.grahambartley.nightborn.network.ToggleTurningBitePayload;
import com.grahambartley.nightborn.render.HeldGeoItemRenderer;
import com.grahambartley.nightborn.render.HeldItemModels;
import com.grahambartley.nightborn.sun.ParasolItems;
import com.grahambartley.nightborn.trick.PatternItem;
import com.grahambartley.nightborn.trick.TrickComponents;
import com.grahambartley.nightborn.trick.TrickForm;
import com.grahambartley.nightborn.trick.TrickItems;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;
import org.lwjgl.glfw.GLFW;

public final class VampireClientFeatures {

  static final int BLOOD_TINT = 0xFF6E0A14;

  private VampireClientFeatures() {}

  public static void register() {
    SyncedServerConfig.register();
    ColorProviderRegistry.ITEM.register(
        (stack, tintIndex) -> tintIndex == 0 ? BLOOD_TINT : -1, BloodItems.BLOOD_BOTTLE);
    LivingEntityFeatureRendererRegistrationCallback.EVENT.register(
        (entityType, renderer, helper, context) -> {
          if (renderer instanceof PlayerEntityRenderer players) {
            helper.register(new VampireEyesFeatureRenderer(players));
            helper.register(new PlayerWoundFeature(players));
            helper.register(new PlayerLimbFeature(players));
          }
        });
    HeldGrips.register();
    HeldKicks.register();
    HudRenderCallback.EVENT.register(VampireHud::render);
    HudRenderCallback.EVENT.register(InsightReadout::render);
    HudRenderCallback.EVENT.register(PowerBarHud::render);
    HudRenderCallback.EVENT.register(StruggleHud::render);
    SkillKeys.register();
    PayloadKey.register(
        "key.nightborn.levitate", GLFW.GLFW_KEY_H, ToggleLevitationPayload.INSTANCE);
    PayloadKey.register(
        "key.nightborn.turning_bite", GLFW.GLFW_KEY_J, ToggleTurningBitePayload.INSTANCE);
    TakeOffLimbKey.register();
    FireOffHandKey.register();
    BatHangInput.register();
    StruggleInput.register();
    BatHangView.register();
    CeremonyView.register();
    CeremonyFx.register();
    PlayerClips.register();
    RigClipWatch.register();
    StageNameView.register();
    MirrorScreen.register();
    BuiltinItemRendererRegistry.INSTANCE.register(
        ParasolItems.PARASOL, new HeldGeoItemRenderer<>(ParasolModel::new, ParasolScorch::texture));
    HeldItemModels.register(
        ParasolItems.PARASOL, Identifier.of(Nightborn.MOD_ID, "item/parasol_in_hand"));
    BuiltinItemRendererRegistry.INSTANCE.register(
        GearItems.HUNTING_KNIFE, new HeldGeoItemRenderer<>(HuntingKnifeModel::new));
    HeldItemModels.register(
        GearItems.HUNTING_KNIFE, Identifier.of(Nightborn.MOD_ID, "item/hunting_knife_in_hand"));
    BuiltinItemRendererRegistry.INSTANCE.register(
        GearItems.HAND_CROSSBOW, new HeldGeoItemRenderer<>(HandCrossbowModel::new));
    HeldItemModels.register(
        GearItems.HAND_CROSSBOW, Identifier.of(Nightborn.MOD_ID, "item/hand_crossbow_in_hand"));
    BuiltinItemRendererRegistry.INSTANCE.register(
        GunItems.WHEELLOCK_PISTOL, new HeldGeoItemRenderer<>(PistolModel::new));
    HeldItemModels.register(
        GunItems.WHEELLOCK_PISTOL,
        Identifier.of(Nightborn.MOD_ID, "item/wheellock_pistol_in_hand"));
    GunTooltip.register();
    ChangeFormKey.register();
    for (final Item trick :
        List.of(
            TrickItems.SAW_BLADE, TrickItems.SILVER_SAW_BLADE, TrickItems.ASHEN_SILVER_SAW_BLADE)) {
      final Identifier id = Registries.ITEM.getId(trick);
      BuiltinItemRendererRegistry.INSTANCE.register(
          trick, new HeldGeoItemRenderer<>(() -> new TrickWeaponModel("saw_blade")));
      HeldItemModels.register(trick, id.withPath(path -> "item/" + path + "_in_hand"));
      ModelPredicateProviderRegistry.register(
          trick,
          Identifier.of(Nightborn.MOD_ID, "trick_long"),
          (stack, world, entity, seed) ->
              TrickComponents.form(stack) == TrickForm.LONG ? 1.0F : 0.0F);
    }
    ColorProviderRegistry.ITEM.register(
        (stack, layer) ->
            layer == 1 && stack.getItem() instanceof PatternItem pattern
                ? ColorHelper.Argb.fullAlpha(pattern.seal())
                : -1,
        TrickItems.SAW_BLADE_PATTERN);
    ModelPredicateProviderRegistry.register(
        GearItems.HAND_CROSSBOW,
        Identifier.ofVanilla("charged"),
        (stack, world, entity, seed) -> HandCrossbowItem.loaded(stack) ? 1.0F : 0.0F);
    RevealView.register();
    FlatDecalParticle.register();
    VomitFx.register();
    BloodFx.register();
    SmokeFx.register();
    WorldRenderEvents.AFTER_ENTITIES.register(WeakenedSignRenderer::render);
  }
}
