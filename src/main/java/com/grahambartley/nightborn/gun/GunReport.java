package com.grahambartley.nightborn.gun;

import com.grahambartley.nightborn.raid.NoiseAct;

public record GunReport(NoiseAct noise, int smokePuffs, int flashSparks, double flashWidth) {}
