package org.folio.dataimport.testsupport.kafka;

import static org.assertj.core.api.Assertions.assertThat;
import static org.folio.dataimport.testsupport.kafka.KafkaRecordPredicates.headerEquals;

import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class KafkaTestRecordsTest {

  @DisplayName("should build a consumer record with the given key, value and headers")
  @Test
  void shouldBuildConsumerRecord_withKeyValueAndHeaders() {
    // act
    var consumerRecord = KafkaTestRecords.consumerRecord("topic", "key", "value",
      Map.of("x-okapi-tenant", "diku"));

    // assert
    assertThat(consumerRecord.topic()).isEqualTo("topic");
    assertThat(consumerRecord.key()).isEqualTo("key");
    assertThat(consumerRecord.value()).isEqualTo("value");
    assertThat(headerEquals("x-okapi-tenant", "diku").test(consumerRecord)).isTrue();
  }
}
