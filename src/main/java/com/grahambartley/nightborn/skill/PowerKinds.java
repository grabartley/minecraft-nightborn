package com.grahambartley.nightborn.skill;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public final class PowerKinds {

  private record Block<P extends PowerKind>(String name, Codec<P> codec) {

    <T> void encode(final PowerKind kind, final DynamicOps<T> ops, final RecordBuilder<T> into) {
      @SuppressWarnings("unchecked")
      final P own = (P) kind;
      into.add(name, own, codec);
    }
  }

  private static final Map<String, Block<?>> BY_NAME = new HashMap<>();
  private static final Map<Class<? extends PowerKind>, Block<?>> BY_TYPE = new HashMap<>();

  static final MapCodec<List<PowerKind>> CODEC =
      new MapCodec<>() {
        @Override
        public <T> Stream<T> keys(final DynamicOps<T> ops) {
          return BY_NAME.keySet().stream().map(ops::createString);
        }

        @Override
        public <T> DataResult<List<PowerKind>> decode(
            final DynamicOps<T> ops, final MapLike<T> input) {
          DataResult<List<PowerKind>> kinds = DataResult.success(List.of());
          for (final Pair<T, T> entry : input.entries().toList()) {
            final Block<?> block = BY_NAME.get(ops.getStringValue(entry.getFirst()).getOrThrow());
            final T data = input.get(entry.getFirst());
            if (block != null && data != null) {
              kinds = kinds.apply2(PowerKinds::with, block.codec().parse(ops, data));
            }
          }
          return kinds;
        }

        @Override
        public <T> RecordBuilder<T> encode(
            final List<PowerKind> kinds, final DynamicOps<T> ops, final RecordBuilder<T> into) {
          kinds.forEach(kind -> BY_TYPE.get(kind.getClass()).encode(kind, ops, into));
          return into;
        }
      };

  private PowerKinds() {}

  private static List<PowerKind> with(final List<PowerKind> kinds, final PowerKind next) {
    return Stream.concat(kinds.stream(), Stream.of(next)).toList();
  }

  public static <P extends PowerKind> void register(
      final String name, final Class<P> type, final Codec<P> codec) {
    if (BY_NAME.containsKey(name) || BY_TYPE.containsKey(type)) {
      throw new IllegalArgumentException("Power kind registered twice: " + name);
    }
    final Block<P> block = new Block<>(name, codec);
    BY_NAME.put(name, block);
    BY_TYPE.put(type, block);
  }
}
