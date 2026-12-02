package com.grahambartley.nightborn.mob;

import com.grahambartley.nightborn.dismember.BodyPart;
import com.grahambartley.nightborn.dismember.BodyRuleData;
import com.grahambartley.nightborn.dismember.BodyState;
import com.grahambartley.nightborn.dismember.CrawlRules;
import com.grahambartley.nightborn.dismember.Dismemberment;
import com.grahambartley.nightborn.dismember.LimbPenalties;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

public final class CrawlAnimator {

  private final StartingEdge fall = new StartingEdge();
  private final EndingEdge rise = new EndingEdge();
  private final StartingEdge strike = new StartingEdge();
  private Optional<CrawlClip> picked = Optional.empty();
  private boolean played;

  public record Body(
      boolean crawling,
      boolean standing,
      boolean alive,
      boolean aloft,
      boolean crawls,
      boolean riding,
      boolean hurt,
      float turn,
      boolean rightArm,
      boolean leftArm,
      boolean bites) {

    public static Body of(final LivingEntity entity) {
      final BodyState body = Dismemberment.state(entity);
      return new Body(
          entity.getPose() == EntityPose.SWIMMING,
          entity.getPose() == EntityPose.STANDING,
          entity.isAlive(),
          LimbPenalties.aloft(entity),
          CrawlRules.crawls(body, LimbPenalties.aloft(entity)),
          entity.hasVehicle(),
          entity.hurtTime > 0,
          MathHelper.wrapDegrees(entity.bodyYaw - entity.prevBodyYaw),
          !body.missing(BodyPart.RIGHT_ARM),
          !body.missing(BodyPart.LEFT_ARM),
          BodyRuleData.rule(entity.getWorld().getRegistryManager(), entity.getType())
              .bitesWithoutArms());
    }
  }

  public Optional<CrawlClip> pick(
      final Body body, final float limbSwing, final boolean swinging, final boolean feeding) {
    final boolean low = body.crawling() || body.crawls() && body.riding();
    fall.started(low);
    rise.ended(low);
    strike.started(swinging);
    picked =
        CrawlClip.of(
            new CrawlClip.Cue(
                body.crawling(),
                fall.starting(),
                rise.ending() && body.standing() && body.alive() && !body.aloft() && !body.riding(),
                !body.alive() && CrawlRules.diesLow(body.crawls(), body.riding()),
                body.hurt(),
                strike.starting(),
                feeding,
                limbSwing,
                body.turn(),
                body.rightArm(),
                body.leftArm(),
                body.bites()));
    return picked;
  }

  public void shown(final boolean shownNow, final boolean finished) {
    played = shownNow && picked.isPresent();
    final CrawlClip clip = played ? picked.get() : null;
    fall.shown(clip == CrawlClip.FALL, finished);
    rise.shown(clip == CrawlClip.RISE, finished);
    strike.shown(clip != null && clip.strike(), finished);
  }

  public boolean showing() {
    return played;
  }

  public <T extends LivingEntity & GeoAnimatable> PlayState play(
      final AnimationState<T> state,
      final T entity,
      final boolean feeding,
      final Supplier<RawAnimation> otherwise) {
    final Optional<CrawlClip> clip =
        pick(Body.of(entity), state.getLimbSwingAmount(), entity.handSwinging, feeding);
    final PlayState play = state.setAndContinue(clip.map(CrawlClip::clip).orElseGet(otherwise));
    shown(true, state.getController().hasAnimationFinished());
    return play;
  }
}
