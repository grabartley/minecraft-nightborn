package com.grahambartley.nightborn.mob.court;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OrdersTest {

  @ParameterizedTest(name = "free {0}, household {1}, {2} away, keep {3}: sends {4}")
  @CsvSource(
      delimiter = '|',
      value = {
        "1:5:true 2:15:false 3:2:true 4:18:false | 4 | 0 | 2 | 3 1",
        "1:5:true 2:15:false 3:2:true 4:18:false | 4 | 0 | 3 | 3",
        "1:5:true 2:4:true | 4 | 2 | 2 | ''",
        "1:5:true 2:4:true 3:9:true | 4 | 1 | 2 | 2",
        "1:5:true 2:4:true | 6 | 0 | 2 | 2 1",
        "1:5:true | 3 | 1 | 2 | ''",
        "1:5:true 2:15:false | 2 | 0 | 2 | 1",
        "1:5:true | 2 | 1 | 2 | ''",
        "1:9:false 2:15:false 3:12:false | 3 | 0 | 0 | ''",
        "1:4:true 2:4:true 3:4:true | 3 | 0 | 0 | 1 2 3",
        "1:4:true | 1 | 0 | 5 | 1",
        "1:4:false | 1 | 0 | 5 | ''",
        "'' | 0 | 0 | 2 | ''"
      })
  @DisplayName(
      "the head sends the hungriest free housemates out, counts the whole house and those away, keeps some home, and lets one hunt from a small house")
  void sendOut(
      final String home,
      final int household,
      final int away,
      final int keepHome,
      final String sent) {
    final List<Orders.Member> members =
        Arrays.stream(home.isEmpty() ? new String[0] : home.split(" "))
            .map(entry -> entry.split(":"))
            .map(
                part ->
                    new Orders.Member(
                        new UUID(0L, Long.parseLong(part[0])),
                        Integer.parseInt(part[1]),
                        Boolean.parseBoolean(part[2])))
            .toList();
    assertEquals(
        sent.isEmpty()
            ? List.of()
            : Arrays.stream(sent.split(" ")).map(id -> new UUID(0L, Long.parseLong(id))).toList(),
        Orders.sendOut(members, household, away, keepHome));
  }

  @ParameterizedTest(name = "{0} free, {1} wanted on night {2}: {3} go")
  @CsvSource({"4, 2, 3, 2", "4, 1, 9, 1", "1, 2, 3, 1", "0, 2, 3, 0", "3, 0, 3, 0"})
  @DisplayName("a head that goes hunting takes as many escorts as he wants and has free")
  void escorts(final int free, final int wanted, final long night, final int going) {
    final Set<UUID> available =
        Set.copyOf(IntStream.range(0, free).mapToObj(i -> new UUID(7L, i)).toList());
    final List<UUID> escorts = Orders.escorts(available, wanted, night);
    assertEquals(going, escorts.size());
    assertTrue(available.containsAll(escorts));
    assertEquals(escorts, Orders.escorts(available, wanted, night));
  }
}
