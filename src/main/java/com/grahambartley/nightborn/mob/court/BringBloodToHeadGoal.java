package com.grahambartley.nightborn.mob.court;

import com.grahambartley.nightborn.blood.BloodAttachment;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.server.ServerConfigService;
import java.util.EnumSet;
import java.util.Optional;
import net.minecraft.entity.ai.goal.Goal;

public class BringBloodToHeadGoal extends Goal {

  static final double SPEED = 1.0;
  static final double REACH = 2.0;
  static final int REPATH_TICKS = 20;
  static final String HAND_OVER_CLIP = "use_item_right";
  static final String TAKE_CLIP = "use_item_left";

  private final VampireEntity member;
  private int repath;

  public BringBloodToHeadGoal(final VampireEntity member) {
    this.member = member;
    setControls(EnumSet.of(Control.MOVE, Control.LOOK));
  }

  @Override
  public boolean canStart() {
    return member.householdTie().carried().isPresent()
        && member.householdTie().lord().isEmpty()
        && member.getTarget() == null
        && !member.isSleeping()
        && !member.homeLife().out(member, member.hungry())
        && hungryHead().isPresent();
  }

  @Override
  public boolean shouldContinue() {
    return canStart();
  }

  @Override
  public void start() {
    repath = 0;
  }

  @Override
  public void stop() {
    member.getNavigation().stop();
  }

  @Override
  public void tick() {
    hungryHead()
        .ifPresent(
            court -> {
              final VampireEntity head = court.head();
              member.getLookControl().lookAt(head);
              if (member.squaredDistanceTo(head) <= REACH * REACH) {
                final Tribute.Split split =
                    Tribute.split(
                        BloodAttachment.get(member),
                        BloodAttachment.get(head),
                        court.court().tribute(),
                        BloodAttachment.FULL);
                BloodAttachment.set(member, split.giver());
                BloodAttachment.set(head, split.leader());
                member.showAction(HAND_OVER_CLIP);
                head.showAction(TAKE_CLIP);
                member.householdTie().delivered();
                return;
              }
              if (--repath <= 0) {
                repath = getTickCount(REPATH_TICKS);
                member.getNavigation().startMovingTo(head, SPEED);
              }
            });
  }

  private Optional<CourtHead> hungryHead() {
    final Optional<CourtHead> court = CourtHead.over(member);
    final boolean atHome =
        member
            .homeLife()
            .withinRoam(member, ServerConfigService.current().mobs().vampireHomeRadius());
    if (Tribute.drops(
        atHome, court.isPresent(), court.filter(found -> found.head().hungry()).isPresent())) {
      member.householdTie().delivered();
      return Optional.empty();
    }
    return court.filter(found -> found.head().hungry());
  }
}
