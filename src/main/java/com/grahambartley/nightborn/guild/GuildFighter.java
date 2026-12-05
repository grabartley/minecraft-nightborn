package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.gear.StakeDrawer;
import java.util.Optional;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public interface GuildFighter extends StakeDrawer {

  boolean armed();

  void setArmed(boolean armed);

  void show(HunterAction action);

  void speak(HunterVoice voice);

  boolean foeOf(LivingEntity target);

  Optional<GuildMasterEntity> master();

  @Nullable
  HunterKit carriedKit();

  KitBelt belt();

  Optional<Identifier> crucifix();

  Finishing finishing();
}
