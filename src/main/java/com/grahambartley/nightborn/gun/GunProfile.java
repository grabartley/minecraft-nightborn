package com.grahambartley.nightborn.gun;

import net.minecraft.item.Item;
import net.minecraft.registry.tag.TagKey;

public record GunProfile(
    int damage,
    int trueBlocks,
    int spentBlocks,
    int staggerTicks,
    int reloadTicks,
    int shotsPerPowder,
    int steadySpread,
    int shakenSpread,
    int settleTicks,
    int shakenTicks,
    Fouling fouling,
    TagKey<Item> rounds,
    String clips,
    GunSounds sounds,
    GunReport report) {}
