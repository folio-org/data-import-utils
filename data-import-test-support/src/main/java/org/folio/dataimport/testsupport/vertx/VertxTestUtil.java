package org.folio.dataimport.testsupport.vertx;

import static java.util.concurrent.TimeUnit.SECONDS;

import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.locks.LockSupport;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Utility methods for blocking on Vert.x {@link Future} completion in JUnit 5 tests.
 */
public final class VertxTestUtil {

  private static final Duration POLL_INTERVAL = Duration.ofMillis(100);

  private VertxTestUtil() {
  }

  /**
   * Blocks until the given {@link Future} completes (up to 60 seconds) and returns its result.
   * Wraps checked exceptions in {@link IllegalStateException} so callers need no try/catch.
   *
   * @param future the future to await
   * @param <T>    the result type
   * @return the result value
   * @throws IllegalStateException if the thread is interrupted or the future fails/times out
   */
  public static <T> T await(Future<T> future) {
    try {
      return future.toCompletionStage().toCompletableFuture().get(60, SECONDS);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Interrupted while awaiting Future", e);
    } catch (ExecutionException | TimeoutException e) {
      throw new IllegalStateException("Future did not complete successfully", e);
    }
  }

  /**
   * Blocks until the given {@link CompletableFuture} completes (up to 60 seconds) and returns its result.
   * Wraps checked exceptions in {@link IllegalStateException} so callers need no try/catch.
   *
   * @param future the future to await
   * @param <T>    the result type
   * @return the result value
   * @throws IllegalStateException if the thread is interrupted or the future fails/times out
   */
  public static <T> T await(CompletableFuture<T> future) {
    return await(Future.fromCompletionStage(future));
  }

  /**
   * Starts the action on a Vert.x context of the given instance, for code under test which relies on
   * {@link Vertx#currentContext()}. Callbacks composed inside the action stay on that context.
   *
   * @param vertx  the Vert.x instance providing the context
   * @param action starts the asynchronous operation
   * @param <T>    the result type
   * @return a future completed with the outcome of the action
   */
  public static <T> Future<T> onContext(Vertx vertx, Supplier<Future<T>> action) {
    var promise = Promise.<T>promise();
    vertx.getOrCreateContext().runOnContext(ignored -> {
      try {
        action.get().onComplete(promise);
      } catch (RuntimeException e) {
        promise.fail(e);
      }
    });
    return promise.future();
  }

  /**
   * Repeatedly awaits the {@link Future} provided by {@code supplier} until its result satisfies
   * {@code condition}. Intended for state changed asynchronously, e.g. by a Kafka consumer.
   * Blocks the calling thread, so it must not be called on an event loop.
   *
   * @param supplier  provides a new future reading the current state on every attempt
   * @param condition the expected state
   * @param timeout   how long to keep trying
   * @param <T>       the result type
   * @return the first result satisfying the condition
   * @throws AssertionError        if the condition is not satisfied within the timeout
   * @throws IllegalStateException if the thread is interrupted or a future fails/times out
   */
  public static <T> T awaitUntil(Supplier<Future<T>> supplier, Predicate<T> condition, Duration timeout) {
    long deadline = System.nanoTime() + timeout.toNanos();
    T result = await(supplier.get());
    while (!condition.test(result)) {
      if (System.nanoTime() - deadline > 0) {
        throw new AssertionError("Condition not satisfied within " + timeout + ", last result: " + result);
      }
      LockSupport.parkNanos(POLL_INTERVAL.toNanos());
      if (Thread.currentThread().isInterrupted()) {
        throw new IllegalStateException("Interrupted while waiting for condition");
      }
      result = await(supplier.get());
    }
    return result;
  }
}
