package com.grahambartley.nightborn.gun;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

public record GunState(int powder, ItemStack round, int steps, int fouling, int sparks) {

  public static final int STEPS = 3;
  public static final int PRIMED = 1;
  public static final int SEATED = 2;
  static final int SPARK_WRAP = 255;

  public static final GunState EMPTY = new GunState(0, ItemStack.EMPTY, 0, 0, 0);

  public static final Codec<GunState> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.intRange(0, Integer.MAX_VALUE)
                          .optionalFieldOf("powder", 0)
                          .forGetter(GunState::powder),
                      ItemStack.OPTIONAL_CODEC
                          .optionalFieldOf("round", ItemStack.EMPTY)
                          .forGetter(GunState::round),
                      Codec.intRange(0, STEPS)
                          .optionalFieldOf("steps", 0)
                          .forGetter(GunState::steps),
                      Codec.intRange(0, Integer.MAX_VALUE)
                          .optionalFieldOf("fouling", 0)
                          .forGetter(GunState::fouling),
                      Codec.intRange(0, SPARK_WRAP)
                          .optionalFieldOf("sparks", 0)
                          .forGetter(GunState::sparks))
                  .apply(instance, GunState::new));

  public static final PacketCodec<RegistryByteBuf, GunState> PACKET_CODEC =
      PacketCodec.tuple(
          PacketCodecs.VAR_INT,
          GunState::powder,
          ItemStack.OPTIONAL_PACKET_CODEC,
          GunState::round,
          PacketCodecs.VAR_INT,
          GunState::steps,
          PacketCodecs.VAR_INT,
          GunState::fouling,
          PacketCodecs.VAR_INT,
          GunState::sparks,
          GunState::new);

  public GunState {
    powder = Math.max(0, powder);
    round = round.copy();
    steps = Math.clamp(steps, 0, STEPS);
    fouling = Math.max(0, fouling);
    sparks = Math.floorMod(sparks, SPARK_WRAP + 1);
  }

  public boolean loaded() {
    return steps == STEPS && !round.isEmpty();
  }

  public boolean dry() {
    return powder <= 0;
  }

  public boolean takesPowder() {
    return dry() && steps == 0;
  }

  public GunState filled(final int shots) {
    return new GunState(shots, round, steps, fouling, sparks);
  }

  public GunState primed() {
    return new GunState(powder - 1, round, PRIMED, fouling, sparks);
  }

  public GunState seated(final ItemStack ball) {
    return new GunState(powder, ball.copyWithCount(1), SEATED, fouling, sparks);
  }

  public GunState rammed() {
    return new GunState(powder, round, STEPS, fouling, sparks);
  }

  public GunState fired() {
    return new GunState(powder, ItemStack.EMPTY, 0, fouling + 1, sparks + 1);
  }

  public GunState drowned() {
    return new GunState(powder, ItemStack.EMPTY, 0, fouling, sparks);
  }

  public GunState misfired() {
    return new GunState(powder, round, steps, fouling, sparks + 1);
  }

  public GunState cleaned() {
    return new GunState(powder, round, steps, 0, sparks);
  }

  @Override
  public boolean equals(final Object other) {
    return other instanceof GunState state
        && powder == state.powder
        && steps == state.steps
        && fouling == state.fouling
        && sparks == state.sparks
        && ItemStack.areEqual(round, state.round);
  }

  @Override
  public int hashCode() {
    return (((powder * 31 + steps) * 31 + fouling) * 31 + sparks) * 31 + ItemStack.hashCode(round);
  }
}
