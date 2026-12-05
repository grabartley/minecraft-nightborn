package com.grahambartley.nightborn.balance;

import com.grahambartley.nightborn.Nightborn;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

final class ShardGroup {

  static final String RESULTS = "balance-results.jsonl";
  private static final List<String> COPIED = List.of("eula.txt", "server.properties");

  private final List<Process> children = new ArrayList<>();
  private final List<Path> dirs = new ArrayList<>();

  static ShardGroup start(final Path runDir, final int shards, final long deadline) {
    final ShardGroup group = new ShardGroup();
    final ShardCommand.Launch launch =
        new ShardCommand.Launch(
            ProcessHandle.current().info().command().orElseThrow(),
            ManagementFactory.getRuntimeMXBean().getInputArguments(),
            System.getProperty("java.class.path"),
            System.getProperty("sun.java.command"));
    for (int shard = 1; shard < shards; shard++) {
      group.launch(runDir, launch, shard, deadline);
    }
    Runtime.getRuntime().addShutdownHook(new Thread(group::stop));
    return group;
  }

  static void followParent(final long parent) {
    ProcessHandle.of(parent)
        .ifPresentOrElse(
            handle -> handle.onExit().thenRun(() -> Runtime.getRuntime().halt(1)),
            () -> Runtime.getRuntime().halt(1));
  }

  Optional<String> await(final long deadline) {
    for (int i = 0; i < children.size(); i++) {
      final Process child = children.get(i);
      try {
        final long wait = Math.max(0L, deadline - System.currentTimeMillis());
        if (!child.waitFor(wait, TimeUnit.MILLISECONDS)) {
          return Optional.of("shard " + (i + 1) + " did not finish before the run's time limit");
        }
      } catch (final InterruptedException e) {
        Thread.currentThread().interrupt();
        return Optional.of("interrupted while waiting for shard " + (i + 1));
      }
      if (child.exitValue() != 0) {
        return Optional.of(
            "shard "
                + (i + 1)
                + " stopped with an error. Its log is "
                + dirs.get(i).resolve("logs/latest.log"));
      }
    }
    return Optional.empty();
  }

  List<RoundResult> results() {
    final List<RoundResult> results = new ArrayList<>();
    for (final Path dir : dirs) {
      try {
        Files.readAllLines(dir.resolve(RESULTS), StandardCharsets.UTF_8).stream()
            .filter(line -> !line.isBlank())
            .map(RoundJson::read)
            .forEach(results::add);
      } catch (final IOException e) {
        throw new IllegalStateException("Could not read the results in " + dir, e);
      }
    }
    return results;
  }

  void stop() {
    children.forEach(Process::destroyForcibly);
  }

  private void launch(
      final Path runDir, final ShardCommand.Launch launch, final int shard, final long deadline) {
    final Path dir = runDir.resolve("shard-" + shard).toAbsolutePath();
    try {
      Files.createDirectories(dir);
      for (final String file : COPIED) {
        Files.copy(runDir.resolve(file), dir.resolve(file), StandardCopyOption.REPLACE_EXISTING);
      }
      final Process child =
          new ProcessBuilder(
                  ShardCommand.of(launch, shard, deadline, ProcessHandle.current().pid()))
              .directory(dir.toFile())
              .redirectErrorStream(true)
              .redirectOutput(dir.resolve("console.log").toFile())
              .start();
      children.add(child);
      dirs.add(dir);
      Nightborn.LOGGER.info("[balance] started shard {} in {}", shard, dir);
    } catch (final IOException e) {
      stop();
      throw new IllegalStateException("Could not start balance shard " + shard, e);
    }
  }
}
