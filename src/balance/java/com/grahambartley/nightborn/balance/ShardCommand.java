package com.grahambartley.nightborn.balance;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class ShardCommand {

  static final String SHARD = "nightborn.balance.shard";
  static final String SHARDS = "nightborn.balance.shards";
  static final String DEADLINE = "nightborn.balance.deadline";
  static final String PARENT = "nightborn.balance.parent";

  public record Launch(String java, List<String> jvmArgs, String classpath, String command) {}

  private ShardCommand() {}

  public static List<String> of(
      final Launch launch, final int shard, final long deadline, final long parent) {
    final List<String> out = new ArrayList<>();
    out.add(launch.java());
    for (final String arg : launch.jvmArgs()) {
      if (!ours(arg)) {
        out.add(arg);
      }
    }
    out.add(property(SHARD, shard));
    out.add(property(DEADLINE, deadline));
    out.add(property(PARENT, parent));
    out.add("-cp");
    out.add(launch.classpath());
    out.addAll(Arrays.asList(launch.command().trim().split("\\s+")));
    return out;
  }

  private static boolean ours(final String arg) {
    return arg.startsWith("-D" + SHARD + "=")
        || arg.startsWith("-D" + DEADLINE + "=")
        || arg.startsWith("-D" + PARENT + "=");
  }

  private static String property(final String key, final long value) {
    return "-D" + key + "=" + value;
  }
}
