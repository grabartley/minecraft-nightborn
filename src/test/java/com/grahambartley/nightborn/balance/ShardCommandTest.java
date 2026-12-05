package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ShardCommandTest {

  @ParameterizedTest(name = "shard {0}, deadline {1}, parent {2}")
  @CsvSource({"1, 1000, 42", "9, 123456789, 7"})
  @DisplayName("a shard runs the same java, flags and main class with its own shard settings")
  void command(final int shard, final long deadline, final long parent) {
    final ShardCommand.Launch launch =
        new ShardCommand.Launch(
            "/jdk/bin/java",
            List.of(
                "-Xmx2G",
                "-Dnightborn.balance.shards=10",
                "-Dnightborn.balance.shard=0",
                "-Dnightborn.balance.deadline=5",
                "-Dnightborn.balance.parent=1"),
            "a.jar:b.jar",
            " net.fabricmc.devlaunchinjector.Main  --nogui ");
    assertEquals(
        List.of(
            "/jdk/bin/java",
            "-Xmx2G",
            "-Dnightborn.balance.shards=10",
            "-Dnightborn.balance.shard=" + shard,
            "-Dnightborn.balance.deadline=" + deadline,
            "-Dnightborn.balance.parent=" + parent,
            "-cp",
            "a.jar:b.jar",
            "net.fabricmc.devlaunchinjector.Main",
            "--nogui"),
        ShardCommand.of(launch, shard, deadline, parent));
  }
}
