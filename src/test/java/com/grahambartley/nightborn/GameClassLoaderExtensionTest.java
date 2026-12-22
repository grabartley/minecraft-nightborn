package com.grahambartley.nightborn;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

import java.net.URL;
import java.net.URLClassLoader;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.InvocationInterceptor.Invocation;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GameClassLoaderExtensionTest {

  private static final GameClassLoaderExtension EXTENSION = new GameClassLoaderExtension();

  @FunctionalInterface
  private interface Interception {
    Object run(Invocation<Object> invocation, ExtensionContext context) throws Throwable;
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  enum Kind {
    CONSTRUCTOR((i, c) -> EXTENSION.interceptTestClassConstructor(i, null, c)),
    BEFORE_ALL((i, c) -> run(() -> EXTENSION.interceptBeforeAllMethod((Invocation) i, null, c))),
    BEFORE_EACH((i, c) -> run(() -> EXTENSION.interceptBeforeEachMethod((Invocation) i, null, c))),
    TEST((i, c) -> run(() -> EXTENSION.interceptTestMethod((Invocation) i, null, c))),
    TEST_FACTORY((i, c) -> EXTENSION.interceptTestFactoryMethod(i, null, c)),
    TEST_TEMPLATE(
        (i, c) -> run(() -> EXTENSION.interceptTestTemplateMethod((Invocation) i, null, c))),
    DYNAMIC_TEST((i, c) -> run(() -> EXTENSION.interceptDynamicTest((Invocation) i, null, c))),
    AFTER_EACH((i, c) -> run(() -> EXTENSION.interceptAfterEachMethod((Invocation) i, null, c))),
    AFTER_ALL((i, c) -> run(() -> EXTENSION.interceptAfterAllMethod((Invocation) i, null, c)));

    private final Interception interception;

    Kind(final Interception interception) {
      this.interception = interception;
    }

    private static Object run(final VoidInterception body) throws Throwable {
      body.run();
      return null;
    }
  }

  @FunctionalInterface
  private interface VoidInterception {
    void run() throws Throwable;
  }

  @ParameterizedTest
  @EnumSource(Kind.class)
  void runsTheInvocationInTheTestClassLoaderAndRestoresTheCallers(final Kind kind)
      throws Throwable {
    final ClassLoader caller = new URLClassLoader(new URL[0], null);
    final AtomicReference<ClassLoader> seen = new AtomicReference<>();
    final Invocation<Object> invocation =
        () -> {
          seen.set(Thread.currentThread().getContextClassLoader());
          return null;
        };

    inCaller(caller, () -> kind.interception.run(invocation, contextFor(StubTest.class)));

    assertSame(StubTest.class.getClassLoader(), seen.get());
  }

  @ParameterizedTest
  @EnumSource(Kind.class)
  void restoresTheCallersLoaderWhenTheInvocationThrows(final Kind kind) throws Throwable {
    final ClassLoader caller = new URLClassLoader(new URL[0], null);
    final IllegalStateException failure = new IllegalStateException("boom");
    final Invocation<Object> invocation =
        () -> {
          throw failure;
        };

    inCaller(
        caller,
        () ->
            assertSame(
                failure,
                assertThrows(
                    IllegalStateException.class,
                    () -> kind.interception.run(invocation, contextFor(StubTest.class)))));
  }

  @ParameterizedTest
  @CsvSource({"1, 1, 0", "16, 4, 12", "64, 63, 1"})
  void stackSplitsWorkInEveryTestWithoutOptingIn(final int count, final int taken, final int left) {
    final ItemStack stack = new ItemStack(Items.BREAD, count);

    final ItemStack split = stack.split(taken);

    assertEquals(taken, split.getCount());
    assertEquals(left, stack.getCount());
  }

  private static ExtensionContext contextFor(final Class<?> testClass) {
    final ExtensionContext context = mock(ExtensionContext.class);
    doReturn(testClass).when(context).getRequiredTestClass();
    return context;
  }

  private static void inCaller(final ClassLoader caller, final VoidInterception body)
      throws Throwable {
    final Thread thread = Thread.currentThread();
    final ClassLoader original = thread.getContextClassLoader();
    thread.setContextClassLoader(caller);
    try {
      body.run();
      assertSame(caller, thread.getContextClassLoader());
    } finally {
      thread.setContextClassLoader(original);
    }
  }

  private static final class StubTest {}
}
