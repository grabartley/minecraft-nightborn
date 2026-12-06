package com.grahambartley.nightborn.mob.brain;

import com.grahambartley.nightborn.trick.ChangeRules;
import com.grahambartley.nightborn.trick.TrickCast;
import com.grahambartley.nightborn.trick.TrickComponents;
import com.grahambartley.nightborn.trick.TrickForm;
import com.grahambartley.nightborn.trick.TrickForms;
import java.util.Optional;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class TrickReaches {

  private TrickReaches() {}

  static TrickReach read(final MobEntity mob, @Nullable final LivingEntity target) {
    final ItemStack held = mob.getMainHandStack();
    final Optional<TrickForms> forms = TrickComponents.stats(held);
    if (forms.isEmpty()) {
      return TrickReach.NONE;
    }
    final TrickForm form = TrickComponents.form(held);
    final double base =
        mob.getAttributes().hasAttribute(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE)
            ? mob.getAttributeValue(EntityAttributes.PLAYER_ENTITY_INTERACTION_RANGE)
                - forms.get().of(form).reach()
            : ChangeRules.PLAIN_REACH;
    return of(
        forms.get(),
        form,
        base,
        target == null
            ? Double.NaN
            : Math.sqrt(target.getBoundingBox().squaredMagnitude(mob.getEyePos())));
  }

  public static TrickReach of(
      final TrickForms forms, final TrickForm form, final double base, final double distance) {
    return new TrickReach(
        true,
        form == TrickForm.LONG,
        base + forms.shortForm().reach(),
        forms.cast().map(TrickCast::reach).orElse(base + forms.longForm().reach()),
        distance,
        forms.brace().isPresent());
  }
}
