package com.grahambartley.nightborn.guild;

import com.mojang.serialization.DynamicOps;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;
import org.jetbrains.annotations.Nullable;

public final class CarriedKit {

  static final String KIT_KEY = "Kit";

  private final KitBelt belt = new KitBelt();
  private final Random random;
  private String id = "";
  @Nullable private HunterKit kit;
  private boolean sought;

  public CarriedKit(final Random random) {
    this.random = random;
  }

  public void carry(final String carriedId, @Nullable final HunterKit carried) {
    final boolean changed = !carriedId.equals(id);
    id = carriedId;
    kit = carried;
    sought = carried != null;
    if (carried != null && changed) {
      belt.fill(carried, random.nextFloat(), random.nextFloat(), random.nextFloat());
    }
  }

  public void arm(final Map<Identifier, HunterKit> kits, final String wanted) {
    final Optional<Identifier> known =
        Optional.ofNullable(Identifier.tryParse(wanted)).filter(kits::containsKey);
    carry(known.map(Identifier::toString).orElse(""), known.map(kits::get).orElse(null));
  }

  public boolean seeks() {
    return kit == null && !sought;
  }

  public void sought() {
    sought = true;
  }

  public String idString() {
    return id;
  }

  public Optional<Identifier> id() {
    return id.isEmpty() ? Optional.empty() : Optional.ofNullable(Identifier.tryParse(id));
  }

  @Nullable
  public HunterKit kit() {
    return kit;
  }

  public KitBelt belt() {
    return belt;
  }

  public void write(final NbtCompound nbt, final DynamicOps<NbtElement> ops) {
    nbt.putString(KIT_KEY, id);
    belt.write(nbt, ops);
  }

  public void read(
      final NbtCompound nbt, final Consumer<String> arming, final DynamicOps<NbtElement> ops) {
    arming.accept(nbt.getString(KIT_KEY));
    if (kit != null) {
      belt.read(nbt, kit, ops);
    }
  }
}
