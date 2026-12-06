package com.grahambartley.nightborn.guild;

import com.grahambartley.nightborn.fight.Sides;
import com.grahambartley.nightborn.gear.StakeDrawer;
import com.grahambartley.nightborn.rank.RankBearer;
import java.util.Optional;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public interface GuildFighter extends StakeDrawer, Sides {

  boolean armed();

  void setArmed(boolean armed);

  void show(HunterAction action);

  void speak(HunterVoice voice);

  Optional<GuildMasterEntity> master();

  @Nullable
  HunterKit carriedKit();

  KitBelt belt();

  Optional<Identifier> crucifix();

  Finishing finishing();

  default Optional<Identifier> carriedRare() {
    final HunterKit kit = carriedKit();
    return kit == null
        ? Optional.empty()
        : kit.rare(
            belt().carriesRare(),
            this instanceof RankBearer bearer ? bearer.shownRank() : Optional.empty());
  }

  default Optional<Identifier> carriedGun() {
    final HunterKit kit = carriedKit();
    return kit == null || !belt().carriesGun()
        ? Optional.empty()
        : kit.gun(belt().carriesMusketoon()).map(KitGun::item);
  }
}
