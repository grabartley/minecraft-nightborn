package com.grahambartley.nightborn.balance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Set;
import net.minecraft.util.Identifier;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SkillPlanTest {

  private static final Identifier CORE = Identifier.of("nightborn", "core");
  private static final Identifier BEAST = Identifier.of("nightborn", "beast");
  private static final Identifier NOBLE = Identifier.of("nightborn", "noble");
  private static final Identifier OCCULT = Identifier.of("nightborn", "occult");

  private static SkillPlan.Option option(
      final String skill, final Identifier branch, final int cost) {
    return new SkillPlan.Option(Identifier.of("nightborn", skill), branch, branch == CORE, cost);
  }

  @ParameterizedTest(name = "lines {0} give the order {1}")
  @CsvSource(
      delimiter = ';',
      value = {"beast,noble;b,a,d,e,c", "noble;b,a,e", "'';b,a", "occult;b,a,f"})
  void coreFirstThenLinesCheapestFirst(final String lines, final String order) {
    final List<SkillPlan.Option> options =
        List.of(
            option("a", CORE, 3),
            option("b", CORE, 1),
            option("c", BEAST, 2),
            option("d", BEAST, 1),
            option("e", NOBLE, 1),
            option("f", OCCULT, 9));
    final Set<Identifier> chosen =
        lines.isBlank()
            ? Set.of()
            : Set.of(lines.split(",")).stream()
                .map(line -> Identifier.of("nightborn", line))
                .collect(java.util.stream.Collectors.toSet());
    assertEquals(
        order,
        String.join(
            ",", SkillPlan.order(options, chosen).stream().map(Identifier::getPath).toList()));
  }

  @ParameterizedTest(name = "rolls {0} and {1} choose {2}")
  @CsvSource({
    "0.0, 0.0, beast+noble",
    "0.99, 0.99, occult+noble",
    "0.5, 0.0, noble+beast",
    "0.34, 0.6, noble+occult"
  })
  void twoDistinctLines(final double first, final double second, final String want) {
    final double[] rolls = {first, second};
    final int[] next = {0};
    final List<Identifier> chosen =
        SkillPlan.lines(List.of(OCCULT, NOBLE, BEAST), () -> rolls[next[0]++]);
    assertEquals(want, String.join("+", chosen.stream().map(Identifier::getPath).toList()));
  }

  @ParameterizedTest(name = "with {0} lines available it picks {1}")
  @CsvSource({"0, 0", "1, 1", "3, 2"})
  void neverMoreThanTwo(final int available, final int picked) {
    final List<Identifier> lines = List.of(BEAST, NOBLE, OCCULT).subList(0, available);
    assertEquals(picked, SkillPlan.lines(lines, () -> 0.0).size());
  }
}
