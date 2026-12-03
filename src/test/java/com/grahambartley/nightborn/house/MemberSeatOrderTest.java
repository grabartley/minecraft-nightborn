package com.grahambartley.nightborn.house;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.nightborn.network.OpenWheelPayload;
import com.grahambartley.nightborn.wheel.WheelEntry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class MemberSeatOrderTest {

  @ParameterizedTest(name = "page {0}")
  @ValueSource(ints = {0, 1, 2, 7, 40})
  @DisplayName("a page of structures is named by an argument no structure can have")
  void pageArgument(final int page) {
    final int argument = MemberSeatOrder.pageArgument(page);
    assertEquals(true, argument < WheelEntry.NO_ARGUMENT);
    assertEquals(page, MemberSeatOrder.pageOf(argument));
  }

  @ParameterizedTest(name = "argument {0} -> page {1}")
  @CsvSource({"-1, 0", "-2, 0", "-3, 1", "-10, 8"})
  @DisplayName("choosing Live Elsewhere opens the first page")
  void pageOf(final int argument, final int page) {
    assertEquals(page, MemberSeatOrder.pageOf(argument));
  }

  @ParameterizedTest(name = "{index}")
  @ValueSource(ints = {0})
  @DisplayName("a page of structures is small enough to read and fits the wheel")
  void pageSlots(final int unused) {
    assertEquals(8, MemberSeatOrder.PAGE_SLOTS);
    assertEquals(true, MemberSeatOrder.PAGE_SLOTS <= OpenWheelPayload.MOST_ENTRIES);
  }
}
