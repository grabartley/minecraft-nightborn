package com.grahambartley.nightborn.balance;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;

public final class RoundJson {

  private static final Gson GSON = new Gson();
  private static final String DRAW = "DRAW";
  private static final Type BLOWS = new TypeToken<Map<Side, Tally.Blows>>() {}.getType();
  private static final Type TAGS = new TypeToken<Map<Side, Set<String>>>() {}.getType();
  private static final Type STATS = new TypeToken<Map<Side, SideStats>>() {}.getType();

  private RoundJson() {}

  public static String write(final RoundResult result) {
    final Map<String, Object> out = new LinkedHashMap<>();
    out.put("matchup", result.matchup());
    out.put("winner", result.winner().map(Side::name).orElse(DRAW));
    out.put("ticks", result.ticks());
    out.put("blows", result.blows());
    out.put("tags", result.tags());
    out.put("downed", result.downs().downed());
    out.put("staked", result.downs().staked());
    out.put("rose", result.downs().rose());
    result.downs().secondsToStake().ifPresent(seconds -> out.put("secondsToStake", seconds));
    result.winnerHealth().ifPresent(health -> out.put("winnerHealth", health));
    out.put("measures", result.stats());
    return GSON.toJson(out);
  }

  public static RoundResult read(final String line) {
    final JsonObject json = JsonParser.parseString(line).getAsJsonObject();
    final String winner = json.get("winner").getAsString();
    return new RoundResult(
        json.get("matchup").getAsString(),
        DRAW.equals(winner) ? Optional.empty() : Optional.of(Side.valueOf(winner)),
        json.get("ticks").getAsInt(),
        bySide(GSON.<Map<Side, Tally.Blows>>fromJson(json.get("blows"), BLOWS)),
        bySide(GSON.<Map<Side, Set<String>>>fromJson(json.get("tags"), TAGS)),
        new DownLog.Summary(
            json.get("downed").getAsInt(),
            json.get("staked").getAsInt(),
            json.get("rose").getAsInt(),
            optional(json, "secondsToStake")),
        bySide(GSON.<Map<Side, SideStats>>fromJson(json.get("measures"), STATS)),
        optional(json, "winnerHealth"));
  }

  private static <T> Map<Side, T> bySide(final Map<Side, T> read) {
    final Map<Side, T> out = new EnumMap<>(Side.class);
    out.putAll(read);
    return out;
  }

  private static OptionalDouble optional(final JsonObject json, final String key) {
    return json.has(key) ? OptionalDouble.of(json.get(key).getAsDouble()) : OptionalDouble.empty();
  }
}
