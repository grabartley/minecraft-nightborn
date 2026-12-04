package com.grahambartley.nightborn.balance;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

final class Census {

  private Census() {}

  static List<String> top(final Map<String, Integer> byType, final int limit) {
    return byType.entrySet().stream()
        .sorted(
            Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder())
                .thenComparing(Map.Entry.comparingByKey()))
        .limit(limit)
        .map(entry -> entry.getKey() + "=" + entry.getValue())
        .toList();
  }

  static int total(final Map<String, Integer> byType) {
    return byType.values().stream().mapToInt(Integer::intValue).sum();
  }
}
