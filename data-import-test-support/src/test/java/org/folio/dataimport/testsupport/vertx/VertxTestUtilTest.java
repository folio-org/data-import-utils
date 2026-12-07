package org.folio.dataimport.testsupport.vertx;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.vertx.core.Future;
import io.vertx.core.Vertx;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class VertxTestUtilTest {

  @DisplayName("should return first result satisfying the condition")
  @Test
  void shouldReturnResult_whenConditionIsEventuallySatisfied() {
    // given
    var attempts = new AtomicInteger();

    // when
    var result = VertxTestUtil.awaitUntil(() -> Future.succeededFuture(attempts.incrementAndGet()),
      value -> value >= 3, Duration.ofSeconds(5));

    // then
    assertThat(result).isEqualTo(3);
  }

  @DisplayName("should fail when the condition is not satisfied within the timeout")
  @Test
  void shouldFail_whenConditionIsNotSatisfiedInTime() {
    // when & then
    assertThatThrownBy(() -> VertxTestUtil.awaitUntil(() -> Future.succeededFuture(1), value -> value > 1,
      Duration.ofMillis(200)))
      .isInstanceOf(AssertionError.class)
      .hasMessageContaining("last result: 1");
  }

  @DisplayName("should run the action on a context of the given Vert.x instance")
  @Test
  void shouldRunActionOnVertxContext() {
    // given
    var vertx = Vertx.vertx();

    // when
    var owner = VertxTestUtil.await(
      VertxTestUtil.onContext(vertx, () -> Future.succeededFuture(Vertx.currentContext().owner())));

    // then
    assertThat(owner).isSameAs(vertx);
    VertxTestUtil.await(vertx.close());
  }
}
