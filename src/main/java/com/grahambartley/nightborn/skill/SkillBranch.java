package com.grahambartley.nightborn.skill;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.util.Identifier;

public record SkillBranch(
    SkillTree tree, boolean line, int order, boolean learnable, List<Identifier> rigs) {

  public SkillBranch {
    rigs = List.copyOf(rigs);
  }

  public SkillBranch(final SkillTree tree, final boolean line, final int order) {
    this(tree, line, order, true);
  }

  public SkillBranch(
      final SkillTree tree, final boolean line, final int order, final boolean learnable) {
    this(tree, line, order, learnable, List.of());
  }

  public static final Codec<SkillBranch> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      SkillTree.CODEC.fieldOf("tree").forGetter(SkillBranch::tree),
                      Codec.BOOL.optionalFieldOf("line", false).forGetter(SkillBranch::line),
                      Codec.intRange(0, 15)
                          .optionalFieldOf("order", 0)
                          .forGetter(SkillBranch::order),
                      Codec.BOOL
                          .optionalFieldOf("learnable", true)
                          .forGetter(SkillBranch::learnable),
                      Identifier.CODEC
                          .listOf()
                          .optionalFieldOf("rigs", List.of())
                          .forGetter(SkillBranch::rigs))
                  .apply(instance, SkillBranch::new));
}
