package com.grahambartley.nightborn;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import org.junit.jupiter.api.extension.DynamicTestInvocationContext;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.InvocationInterceptor;
import org.junit.jupiter.api.extension.ReflectiveInvocationContext;

public final class GameClassLoaderExtension implements InvocationInterceptor {

  @Override
  public <T> T interceptTestClassConstructor(
      final Invocation<T> invocation,
      final ReflectiveInvocationContext<Constructor<T>> invocationContext,
      final ExtensionContext extensionContext)
      throws Throwable {
    return proceedInGameClassLoader(invocation, extensionContext);
  }

  @Override
  public void interceptBeforeAllMethod(
      final Invocation<Void> invocation,
      final ReflectiveInvocationContext<Method> invocationContext,
      final ExtensionContext extensionContext)
      throws Throwable {
    proceedInGameClassLoader(invocation, extensionContext);
  }

  @Override
  public void interceptBeforeEachMethod(
      final Invocation<Void> invocation,
      final ReflectiveInvocationContext<Method> invocationContext,
      final ExtensionContext extensionContext)
      throws Throwable {
    proceedInGameClassLoader(invocation, extensionContext);
  }

  @Override
  public void interceptTestMethod(
      final Invocation<Void> invocation,
      final ReflectiveInvocationContext<Method> invocationContext,
      final ExtensionContext extensionContext)
      throws Throwable {
    proceedInGameClassLoader(invocation, extensionContext);
  }

  @Override
  public <T> T interceptTestFactoryMethod(
      final Invocation<T> invocation,
      final ReflectiveInvocationContext<Method> invocationContext,
      final ExtensionContext extensionContext)
      throws Throwable {
    return proceedInGameClassLoader(invocation, extensionContext);
  }

  @Override
  public void interceptTestTemplateMethod(
      final Invocation<Void> invocation,
      final ReflectiveInvocationContext<Method> invocationContext,
      final ExtensionContext extensionContext)
      throws Throwable {
    proceedInGameClassLoader(invocation, extensionContext);
  }

  @Override
  public void interceptDynamicTest(
      final Invocation<Void> invocation,
      final DynamicTestInvocationContext invocationContext,
      final ExtensionContext extensionContext)
      throws Throwable {
    proceedInGameClassLoader(invocation, extensionContext);
  }

  @Override
  public void interceptAfterEachMethod(
      final Invocation<Void> invocation,
      final ReflectiveInvocationContext<Method> invocationContext,
      final ExtensionContext extensionContext)
      throws Throwable {
    proceedInGameClassLoader(invocation, extensionContext);
  }

  @Override
  public void interceptAfterAllMethod(
      final Invocation<Void> invocation,
      final ReflectiveInvocationContext<Method> invocationContext,
      final ExtensionContext extensionContext)
      throws Throwable {
    proceedInGameClassLoader(invocation, extensionContext);
  }

  private static <T> T proceedInGameClassLoader(
      final Invocation<T> invocation, final ExtensionContext extensionContext) throws Throwable {
    final Thread thread = Thread.currentThread();
    final ClassLoader previous = thread.getContextClassLoader();
    thread.setContextClassLoader(extensionContext.getRequiredTestClass().getClassLoader());
    try {
      return invocation.proceed();
    } finally {
      thread.setContextClassLoader(previous);
    }
  }
}
