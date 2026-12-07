package org.folio.dataimport.testsupport.kafka;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;

/**
 * Builds in-memory {@link ConsumerRecord}s for tests that call a Kafka record handler directly,
 * without a broker.
 */
public final class KafkaTestRecords {

  private KafkaTestRecords() {
    throw new UnsupportedOperationException("Cannot instantiate utility class.");
  }

  /**
   * Creates a record at partition {@code 0}, offset {@code 0} carrying the given headers.
   *
   * @param topic   the topic the record claims to come from
   * @param key     the record key, may be {@code null}
   * @param value   the record payload
   * @param headers headers (e.g. Okapi headers) to attach, encoded as UTF-8
   * @param <V>     the payload type
   * @return the consumer record
   */
  public static <V> ConsumerRecord<String, V> consumerRecord(String topic, String key, V value,
                                                             Map<String, String> headers) {
    var consumerRecord = new ConsumerRecord<>(topic, 0, 0L, key, value);
    headers.forEach((name, headerValue) -> consumerRecord.headers()
      .add(new RecordHeader(name, headerValue.getBytes(StandardCharsets.UTF_8))));
    return consumerRecord;
  }
}
