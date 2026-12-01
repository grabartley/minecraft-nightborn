package com.grahambartley.nightborn.dismember;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.damage.DamageRecord;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.registry.entry.RegistryEntry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LastBlowTest {

  private static DamageSource source() {
    return new DamageSource(RegistryEntry.of(new DamageType("test", 0.1F)));
  }

  @ParameterizedTest(name = "records {0}, last from this blow {1}: {2}")
  @CsvSource({"0, false, 10", "1, true, 6", "2, true, 6", "1, false, 10", "2, false, 10"})
  @DisplayName(
      "a blow counts what the body took after armour when the last record is this blow, else what"
          + " was dealt")
  void taken(final int records, final boolean lastIsThisBlow, final float taken) {
    final DamageSource blow = source();
    final List<DamageRecord> recent = new ArrayList<>();
    for (int i = 0; i < records; i++) {
      final boolean last = i == records - 1;
      recent.add(
          new DamageRecord(
              last && lastIsThisBlow ? blow : source(), last ? 6.0F : 2.0F, null, 0.0F));
    }
    assertEquals(taken, LastBlow.taken(recent, blow, 10.0F));
  }
}
