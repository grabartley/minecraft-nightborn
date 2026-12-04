package com.grahambartley.nightborn.mob;

import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

public enum VampirePose {
  IDLE("idle", Play.LOOP),
  IDLE_LOOK("idle_look", Play.ONCE, Hold.HEAD),
  IDLE_LISTEN("idle_listen", Play.ONCE, Hold.HEAD),
  WALK("walk", Play.LOOP),
  RUN("run", Play.LOOP),
  ATTACK("attack", Play.HOLD),
  DOWNED("downed", "downed_rest", Hold.ARMS_AND_HEAD),
  DOWNED_HEADLESS("downed_headless", "downed_rest", Hold.ARMS_AND_HEAD),
  LEVITATE("levitate", Play.LOOP),
  LEVITATE_MOVE("levitate_move", Play.LOOP),
  LEVITATE_SPRINT("levitate_sprint", Play.LOOP),
  LAND("land", Play.ONCE),
  VOMIT("vomit", Play.ONCE, Hold.ARMS),
  USE_ITEM_RIGHT("use_item_right", Play.LOOP),
  USE_ITEM_LEFT("use_item_left", Play.LOOP),
  STAKE_THRUST_RIGHT("stake_thrust_right", Play.ONCE),
  STAKE_THRUST_LEFT("stake_thrust_left", Play.ONCE),
  KNIFE_STRIKE_RIGHT("knife_strike_right", Play.ONCE),
  KNIFE_STRIKE_LEFT("knife_strike_left", Play.ONCE),
  FEED("feed", Play.LOOP, Hold.ARMS_AND_HEAD),
  DRAIN("drain", Play.ONCE, Hold.ARMS_AND_HEAD),
  FINISHER_BITE("finisher_bite", Play.ONCE, Hold.ARMS_AND_HEAD),
  RISE("rise", Play.ONCE, Hold.ARMS_AND_HEAD),
  CRAWL("crawl_idle", Play.LOOP, Hold.ARMS_AND_HEAD),
  HOBBLE("hobble_idle_left_leg", Play.LOOP),
  HEADLESS("headless_idle", Play.LOOP),
  SMALL_FLINCH("idle_look", Play.ONCE, Hold.NOTHING, Gesture.YIELDING),
  RECOIL_GARLIC("recoil_garlic", Play.ONCE, Hold.HEAD, Gesture.YIELDING),
  RECOIL_CRUCIFIX("recoil_crucifix", Play.ONCE, Hold.HEAD, Gesture.YIELDING),
  WEAKENED("weakened", Play.LOOP),
  WEAKENED_WALK("weakened_walk", Play.LOOP),
  COFFIN_SLEEP("coffin_sleep", Play.HOLD, Hold.ARMS_HEAD_AND_HANDS),
  COFFIN_RISE("coffin_rise", Play.HOLD, Hold.ARMS_HEAD_AND_HANDS),
  COFFIN_STEP_OUT("coffin_step_out", Play.HOLD, Hold.ARMS_HEAD_AND_HANDS),
  SIT("sit", Play.LOOP),
  READ("read", Play.LOOP, Hold.ARMS_AND_HEAD),
  SUN_BURN("sun_burn", Play.LOOP, Hold.HEAD),
  STAKED_DEATH("staked_death", Play.HOLD, Hold.ARMS_AND_HEAD),
  BEHEADED_FALL("beheaded_fall", Play.HOLD, Hold.ARMS_AND_HEAD),
  ADJUST_CLOTHES("adjust_clothes", Play.ONCE, Hold.HEAD),
  WAKE_STRETCH("wake_stretch", Play.ONCE, Hold.HEAD, Gesture.SENT),
  LIGHT_CANDLE("light_candle", Play.ONCE, Hold.HEAD, Gesture.SENT),
  DOUSE_CANDLE("douse_candle", Play.ONCE, Hold.HEAD, Gesture.SENT),
  START_GRAMOPHONE("start_gramophone", Play.ONCE, Hold.HEAD, Gesture.SENT);

  public static final double WEAKENED_WALK_SPEED = 0.02;
  public static final String SPREAD_VARIABLE = "variable.levitate_spread";

  private enum Play {
    LOOP,
    HOLD,
    ONCE
  }

  private enum Gesture {
    NONE,
    SENT,
    YIELDING
  }

  private enum Hold {
    NOTHING,
    HEAD,
    ARMS,
    ARMS_AND_HEAD,
    ARMS_HEAD_AND_HANDS
  }

  public record Cue(
      Optional<VampirePose> coffin,
      boolean staked,
      boolean downed,
      boolean rising,
      boolean dying,
      boolean crawling,
      boolean hobbling,
      boolean headless,
      boolean groping,
      Optional<VampirePose> levitation,
      boolean landing,
      float limbSwing,
      boolean seated,
      boolean reading,
      boolean sunBurning) {}

  private final String animation;
  private final RawAnimation clip;
  private final Hold hold;
  private final Gesture gesture;

  VampirePose(final String animation, final Play play) {
    this(animation, play, Hold.NOTHING);
  }

  VampirePose(final String animation, final Play play, final Hold hold) {
    this(animation, play, hold, Gesture.NONE);
  }

  VampirePose(final String animation, final Play play, final Hold hold, final Gesture gesture) {
    this.animation = animation;
    this.hold = hold;
    this.gesture = gesture;
    this.clip =
        switch (play) {
          case LOOP -> RawAnimation.begin().thenLoop(animation);
          case HOLD -> RawAnimation.begin().thenPlayAndHold(animation);
          case ONCE -> RawAnimation.begin().thenPlay(animation);
        };
  }

  VampirePose(final String animation, final String rest, final Hold hold) {
    this.animation = animation;
    this.hold = hold;
    this.gesture = Gesture.NONE;
    this.clip = RawAnimation.begin().then(animation, Animation.LoopType.PLAY_ONCE).thenLoop(rest);
  }

  public static VampirePose of(final Cue cue) {
    if (cue.coffin().isPresent()) {
      return cue.coffin().get();
    }
    if (cue.staked() && cue.dying()) {
      return STAKED_DEATH;
    }
    if (cue.downed()) {
      return cue.headless() ? DOWNED_HEADLESS : DOWNED;
    }
    if (cue.crawling()) {
      return CRAWL;
    }
    if (cue.rising() && !cue.dying()) {
      return RISE;
    }
    if (cue.levitation().isPresent()) {
      return cue.levitation().get();
    }
    if (cue.landing()) {
      return LAND;
    }
    if (cue.seated()) {
      return SIT;
    }
    final Gait gait = Gait.of(cue.limbSwing());
    if (gait != Gait.RUN && cue.sunBurning()) {
      return SUN_BURN;
    }
    if (cue.hobbling()) {
      return HOBBLE;
    }
    if (cue.groping()) {
      return HEADLESS;
    }
    return switch (gait) {
      case RUN -> RUN;
      case WALK -> WALK;
      case STILL -> cue.reading() ? READ : IDLE;
    };
  }

  public boolean gesture() {
    return gesture != Gesture.NONE;
  }

  public boolean yields() {
    return gesture == Gesture.YIELDING;
  }

  public static boolean yields(final String clip) {
    return Arrays.stream(values()).anyMatch(pose -> pose.yields() && pose.animation.equals(clip));
  }

  public static Set<String> gestureClips() {
    return Arrays.stream(values())
        .filter(VampirePose::gesture)
        .map(VampirePose::animation)
        .collect(Collectors.toUnmodifiableSet());
  }

  public boolean still() {
    return this == IDLE || this == IDLE_LOOK || this == IDLE_LISTEN || this == ADJUST_CLOTHES;
  }

  public static VampirePose coffin(final boolean rising, final boolean standingCoffin) {
    if (!rising) {
      return COFFIN_SLEEP;
    }
    return standingCoffin ? COFFIN_STEP_OUT : COFFIN_RISE;
  }

  public static VampirePose weakened(final double horizontalSpeed) {
    return horizontalSpeed > WEAKENED_WALK_SPEED ? WEAKENED_WALK : WEAKENED;
  }

  public static Optional<VampirePose> action(
      final boolean swinging, final boolean using, final boolean rightArm) {
    if (using) {
      return Optional.of(rightArm ? USE_ITEM_RIGHT : USE_ITEM_LEFT);
    }
    return swinging ? Optional.of(ATTACK) : Optional.empty();
  }

  public boolean showsSwing(final boolean swinging) {
    return swinging && this != HEADLESS;
  }

  public static VampirePose thrust(final boolean rightArm) {
    return rightArm ? STAKE_THRUST_RIGHT : STAKE_THRUST_LEFT;
  }

  public static VampirePose slash(final boolean rightArm) {
    return rightArm ? KNIFE_STRIKE_RIGHT : KNIFE_STRIKE_LEFT;
  }

  public static <T extends GeoAnimatable> PlayState playOrStop(
      final AnimationState<T> state, final Optional<VampirePose> pose) {
    if (pose.isEmpty()) {
      state.getController().forceAnimationReset();
      return PlayState.STOP;
    }
    return state.setAndContinue(pose.get().clip());
  }

  public boolean allowsActions() {
    return hold == Hold.NOTHING || hold == Hold.HEAD;
  }

  public boolean holdsHead() {
    return hold == Hold.HEAD || hold == Hold.ARMS_AND_HEAD || hold == Hold.ARMS_HEAD_AND_HANDS;
  }

  public boolean showsHeldItems() {
    return hold != Hold.ARMS_HEAD_AND_HANDS;
  }

  public String animation() {
    return animation;
  }

  public RawAnimation clip() {
    return clip;
  }
}
