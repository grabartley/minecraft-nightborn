package com.grahambartley.nightborn.skill;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.nightborn.batform.BatForm;
import com.grahambartley.nightborn.batform.WingedForm;
import com.grahambartley.nightborn.blood.BloodAttachment;
import com.grahambartley.nightborn.dismember.Headless;
import com.grahambartley.nightborn.downed.Downed;
import com.grahambartley.nightborn.faith.Blessings;
import com.grahambartley.nightborn.faith.Kindling;
import com.grahambartley.nightborn.faith.Prayers;
import com.grahambartley.nightborn.faith.Rebukes;
import com.grahambartley.nightborn.faith.Wielders;
import com.grahambartley.nightborn.hold.HoldKind;
import com.grahambartley.nightborn.hold.HoldState;
import com.grahambartley.nightborn.hold.Holds;
import com.grahambartley.nightborn.lord.Rally;
import com.grahambartley.nightborn.lord.Summons;
import com.grahambartley.nightborn.mind.CommandAim;
import com.grahambartley.nightborn.mind.CommandOrder;
import com.grahambartley.nightborn.mind.Commands;
import com.grahambartley.nightborn.mind.Dreads;
import com.grahambartley.nightborn.mind.Gazes;
import com.grahambartley.nightborn.mind.Glamour;
import com.grahambartley.nightborn.mind.MassGaze;
import com.grahambartley.nightborn.mind.Mesmerise;
import com.grahambartley.nightborn.moment.Moments;
import com.grahambartley.nightborn.occult.Circles;
import com.grahambartley.nightborn.occult.FogClouds;
import com.grahambartley.nightborn.occult.GhostlyFamiliars;
import com.grahambartley.nightborn.occult.Hexes;
import com.grahambartley.nightborn.occult.MistForm;
import com.grahambartley.nightborn.occult.ShadowStep;
import com.grahambartley.nightborn.occult.Swarms;
import com.grahambartley.nightborn.seeker.Quarries;
import com.grahambartley.nightborn.seeker.Revelations;
import com.grahambartley.nightborn.seeker.Scene;
import com.grahambartley.nightborn.seeker.SceneReport;
import com.grahambartley.nightborn.seeker.Scenes;
import com.grahambartley.nightborn.seeker.TrueSights;
import com.grahambartley.nightborn.sight.Sights;
import com.grahambartley.nightborn.slayer.Charges;
import com.grahambartley.nightborn.slayer.Dashes;
import com.grahambartley.nightborn.slayer.Guards;
import com.grahambartley.nightborn.slayer.Lunges;
import com.grahambartley.nightborn.slayer.QuickShots;
import com.grahambartley.nightborn.slayer.StakeThrows;
import com.grahambartley.nightborn.sun.DirectSun;
import com.grahambartley.nightborn.trap.Baits;
import com.grahambartley.nightborn.trap.Grounding;
import com.grahambartley.nightborn.trap.MarkedGrounds;
import com.grahambartley.nightborn.trap.Nets;
import com.grahambartley.nightborn.trap.TrapSpots;
import com.grahambartley.nightborn.trap.Traps;
import com.grahambartley.nightborn.vanish.Vanish;
import com.grahambartley.nightborn.village.VampireSigns;
import com.grahambartley.nightborn.weakened.WeakenedPowers;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.AttributeContainer;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;

final class PowerStage implements AutoCloseable {

  static final Path SKILLS = Path.of("src/main/resources/data/nightborn/nightborn/skill");
  static final Identifier SKILL = Identifier.of("nightborn", "staged");

  private static final Vec3d LANDING = new Vec3d(5, 64, 5);
  private static final BlockPos GROUND = new BlockPos(3, 64, 3);
  private static final long NOW = 100L;

  private static final List<Class<?>> COLLABORATORS =
      List.of(
          BatForm.class,
          WingedForm.class,
          BloodAttachment.class,
          Headless.class,
          Downed.class,
          Blessings.class,
          Kindling.class,
          Prayers.class,
          Rebukes.class,
          Rally.class,
          Summons.class,
          Commands.class,
          Dreads.class,
          Gazes.class,
          Glamour.class,
          MassGaze.class,
          Mesmerise.class,
          Moments.class,
          Circles.class,
          FogClouds.class,
          GhostlyFamiliars.class,
          Hexes.class,
          MistForm.class,
          ShadowStep.class,
          Swarms.class,
          Quarries.class,
          Revelations.class,
          SceneReport.class,
          Scenes.class,
          TrueSights.class,
          Sights.class,
          Charges.class,
          Dashes.class,
          Guards.class,
          Lunges.class,
          QuickShots.class,
          StakeThrows.class,
          DirectSun.class,
          Baits.class,
          Grounding.class,
          MarkedGrounds.class,
          Nets.class,
          TrapSpots.class,
          Traps.class,
          Vanish.class,
          VampireSigns.class,
          WeakenedPowers.class,
          PowerSight.class,
          Pounces.class,
          Mending.class,
          FreePowers.class,
          Boosts.class,
          Tracking.class,
          ClipShow.class,
          SkillAttachment.class,
          Skills.class);

  private final Set<String> wrong;
  private int blood = 20;
  private final List<String> calls = new ArrayList<>();
  private final Map<String, List<Object>> asked = new HashMap<>();
  private final AttributeContainer attributes = mock(AttributeContainer.class);
  private final List<MockedStatic<?>> mocks = new ArrayList<>();
  private final Map<Object, Object> attached = new HashMap<>();
  private final LivingEntity foe = mock(LivingEntity.class, "foe");
  private final ServerPlayerEntity caster;

  PowerStage(final Set<String> wrong, final String skills) throws IOException {
    this.wrong = wrong;
    final Skill skill = skill(skills);
    final ItemStack held = mock(ItemStack.class);
    when(held.isIn(any(TagKey.class))).thenAnswer(call -> !wrong("NO_WEAPON"));
    final World world = mock(World.class);
    when(world.getTime()).thenReturn(NOW);
    when(world.getRegistryManager()).thenReturn(DynamicRegistryManager.EMPTY);
    caster = mock(ServerPlayerEntity.class, this::attachment);
    Mockito.doReturn(world).when(caster).getWorld();
    Mockito.doReturn(held).when(caster).getMainHandStack();
    Mockito.doReturn(attributes).when(caster).getAttributes();
    Mockito.doReturn(new Vec3d(0, 64, 0)).when(caster).getPos();
    Mockito.doReturn(Vec3d.ZERO).when(caster).getVelocity();
    Mockito.doReturn(new Vec3d(0, 0, 1)).when(caster).getRotationVector();
    Mockito.doReturn(new Vec3d(0, 0, 1)).when(caster).getRotationVec(anyFloat());
    Mockito.doReturn(Random.create(0L)).when(caster).getRandom();
    Mockito.doAnswer(call -> called("caster.swingHand"))
        .when(caster)
        .swingHand(any(Hand.class), Mockito.anyBoolean());
    Mockito.doAnswer(call -> called("caster.setVelocity"))
        .when(caster)
        .setVelocity(any(Vec3d.class));
    final Map<String, Supplier<Object>> answers = answers(skill);
    COLLABORATORS.forEach(type -> mocks.add(mockStatic(type, call -> answer(answers, type, call))));
    mocks.add(
        mockStatic(
            Wielders.class,
            call -> {
              asked.put(
                  "Wielders." + call.getMethod().getName(), Arrays.asList(call.getArguments()));
              return call.callRealMethod();
            }));
  }

  ServerPlayerEntity caster() {
    return caster;
  }

  void blood(final int held) {
    blood = held;
  }

  void gift(final RegistryEntry<EntityAttribute> attribute, final double value) {
    when(attributes.hasAttribute(attribute)).thenReturn(true);
    Mockito.doReturn(value).when(caster).getAttributeValue(attribute);
  }

  List<String> calls() {
    return List.copyOf(calls);
  }

  List<Object> asked(final String question) {
    return asked.get(question);
  }

  LivingEntity foe() {
    return foe;
  }

  static Skill skill(final String skills) throws IOException {
    JsonObject merged = null;
    for (final String name : skills.split("\\+")) {
      final JsonObject read =
          JsonParser.parseString(Files.readString(SKILLS.resolve(name + ".json")))
              .getAsJsonObject();
      if (merged == null) {
        merged = read;
      } else {
        for (final var block : read.getAsJsonObject("power").entrySet()) {
          merged.getAsJsonObject("power").add(block.getKey(), block.getValue());
        }
      }
    }
    return Skill.CODEC.parse(JsonOps.INSTANCE, merged).getOrThrow();
  }

  private boolean wrong(final String fact) {
    return wrong.contains(fact);
  }

  private Map<String, Supplier<Object>> answers(final Skill skill) {
    final Registry<Skill> registry = mock(Registry.class);
    when(registry.get(any(Identifier.class))).thenReturn(skill);
    final Function<String, Supplier<Object>> is = fact -> () -> wrong(fact);
    final Function<String, Supplier<Object>> isNot = fact -> () -> !wrong(fact);
    final Supplier<Object> landing =
        () -> wrong("NOWHERE") ? Optional.empty() : Optional.of(LANDING);
    final Supplier<Object> seen = () -> wrong("UNSEEN") ? null : foe;
    return Map.ofEntries(
        Map.entry("Skills.skills", () -> Optional.of(registry)),
        Map.entry(
            "SkillAttachment.owned",
            () ->
                wrong("NO_POWER")
                    ? TreeProgress.EMPTY
                    : TreeProgress.EMPTY.withEarned(9).buy(SKILL, 1, null)),
        Map.entry("Downed.helpless", is.apply("HELPLESS")),
        Map.entry("Downed.state", () -> null),
        Map.entry("Moments.locked", () -> false),
        Map.entry("Headless.on", is.apply("HEADLESS")),
        Map.entry("Rebukes.silenced", is.apply("REBUKED")),
        Map.entry("MarkedGrounds.bars", is.apply("BARRED")),
        Map.entry("Revelations.bars", is.apply("REVEALED")),
        Map.entry("TrueSights.bars", is.apply("REVEALED")),
        Map.entry("Grounding.on", is.apply("GROUNDED")),
        Map.entry("WingedForm.on", is.apply("IN_WINGED_FORM")),
        Map.entry("BatForm.isBat", is.apply("AS_A_BAT")),
        Map.entry("WeakenedPowers.stopped", is.apply("WEAKENED")),
        Map.entry("DirectSun.reaches", is.apply("SUNLIT")),
        Map.entry("FreePowers.free", () -> false),
        Map.entry("BloodAttachment.get", () -> wrong("THIRSTY") ? 0 : blood),
        Map.entry("StakeThrows.armed", isNot.apply("NO_STAKE")),
        Map.entry("Lunges.armed", isNot.apply("NO_STAKE")),
        Map.entry(
            "QuickShots.loaded",
            () -> wrong("UNLOADED") ? Optional.empty() : Optional.of(Hand.MAIN_HAND)),
        Map.entry("Mesmerise.target", seen),
        Map.entry("PowerSight.aimed", seen),
        Map.entry("PowerSight.looked", () -> null),
        Map.entry("ShadowStep.destination", landing),
        Map.entry("Vanish.destination", landing),
        Map.entry("Dashes.destination", landing),
        Map.entry("Lunges.destination", landing),
        Map.entry(
            "TrapSpots.spot", () -> wrong("NO_GROUND") ? Optional.empty() : Optional.of(GROUND)),
        Map.entry(
            "Commands.aim",
            () ->
                wrong("NO_SUBJECT")
                    ? Optional.empty()
                    : Optional.of(
                        new CommandAim(
                            foe, CommandOrder.values()[0], Optional.empty(), Optional.empty()))),
        Map.entry(
            "Scenes.read",
            () -> wrong("NO_SCENE") ? Optional.empty() : Optional.of(mock(Scene.class))),
        Map.entry("Rebukes.armed", isNot.apply("NO_CRUCIFIX")),
        Map.entry("Kindling.affords", isNot.apply("TOO_HURT")),
        Map.entry("Circles.stopsPrayers", is.apply("SMOTHERED")));
  }

  private Object answer(
      final Map<String, Supplier<Object>> answers, final Class<?> type, final InvocationOnMock call)
      throws Throwable {
    final String name = type.getSimpleName() + "." + call.getMethod().getName();
    if (answers.containsKey(name)) {
      asked.put(name, Arrays.asList(call.getArguments()));
      return answers.get(name).get();
    }
    calls.add(
        name
            + Arrays.stream(call.getArguments())
                .map(this::named)
                .collect(Collectors.joining(" ", "(", ")")));
    return name.equals("BatForm.leave") ? !wrong("CRAMPED") : Mockito.RETURNS_DEFAULTS.answer(call);
  }

  private Object called(final String name) {
    calls.add(name);
    return null;
  }

  private String named(final Object argument) {
    if (argument == caster) {
      return "caster";
    }
    if (argument == foe) {
      return "foe";
    }
    if (argument == null) {
      return "nothing";
    }
    if (argument.equals(LANDING)) {
      return "landing";
    }
    if (argument.equals(GROUND)) {
      return "ground";
    }
    if (argument.equals(SKILL)) {
      return "skill";
    }
    return argument instanceof Record
        ? argument.getClass().getSimpleName().replaceAll("\\$.*", "")
        : argument.toString();
  }

  private Object attachment(final InvocationOnMock call) throws Throwable {
    final Object key = call.getArguments().length == 0 ? null : call.getArgument(0);
    if (key instanceof AttachmentType<?>) {
      switch (call.getMethod().getName()) {
        case "getAttached":
          return stored(key);
        case "getAttachedOrElse":
          return stored(key) == null ? call.getArgument(1) : stored(key);
        case "setAttached":
          return attached.put(key, call.getArgument(1));
        default:
          break;
      }
    }
    return Mockito.RETURNS_DEFAULTS.answer(call);
  }

  private Object stored(final Object key) {
    if (key == Holds.TYPE && (wrong("HELD") || wrong("PINNED"))) {
      return new HoldState(
          Optional.of(wrong("HELD") ? HoldKind.STAGGER : HoldKind.PIN), NOW + 1, NOW + 1, false);
    }
    return key == PowerCooldownAttachment.TYPE && wrong("COOLING")
        ? PowerCooldowns.NONE.start(SKILL, NOW, 40)
        : attached.get(key);
  }

  @Override
  public void close() {
    mocks.forEach(MockedStatic::close);
  }
}
