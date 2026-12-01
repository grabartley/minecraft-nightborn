package com.grahambartley.nightborn.mob.court;

import com.grahambartley.nightborn.blood.BloodAttachment;
import com.grahambartley.nightborn.mob.VampireEntity;
import com.grahambartley.nightborn.mob.home.NightRoutine;
import com.grahambartley.nightborn.server.ServerConfigService;
import java.util.EnumSet;
import java.util.Optional;
import net.minecraft.entity.ai.goal.Goal;

public class BringBloodToHeadGoal extends Goal {

  static final double SPEED = 1.0;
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
    return member.getTarget() == null
        && !member.isSleeping()
        && Tribute.brings(
            member.householdLife().carriesTribute(tonight()),
            member.homeLife().out(member, member.hungry()),
            member
                .homeLife()
                .withinRoam(member, ServerConfigService.current().mobs().vampireHomeRadius()))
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
              final double reach = court.court().tributeReach();
              if (member.squaredDistanceTo(head) <= reach * reach) {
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
                member.householdLife().deliveredTribute();
                return;
              }
              if (--repath <= 0) {
                repath = getTickCount(REPATH_TICKS);
                member.getNavigation().startMovingTo(head, SPEED);
              }
            });
  }

  private long tonight() {
    return NightRoutine.night(member.getWorld().getTimeOfDay());
  }

  private Optional<CourtHead> hungryHead() {
    return CourtHead.over(member).filter(court -> court.head().hungry());
  }
}
