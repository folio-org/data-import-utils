package org.folio.dataimport.testsupport.postgres;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.folio.dataimport.testsupport.vertx.VertxTestUtil.await;

import io.vertx.core.Vertx;
import org.folio.postgres.testing.PostgresTesterContainer;
import org.folio.rest.persist.PostgresClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PostgresTestSupportIT {

  @BeforeEach
  void ensureStopped() {
    PostgresTestSupport.stop();
  }

  @AfterEach
  void cleanup() {
    PostgresTestSupport.stop();
  }

  @DisplayName("should provide a non-null system PostgresClient after start")
  @Test
  void shouldProvideSystemPostgresClient_afterStart() {
    // arrange
    PostgresTestSupport.start();
    var vertx = Vertx.vertx();

    // act
    PostgresClient client = PostgresTestSupport.getClient(vertx);

    // assert
    assertThat(client).isNotNull();
    vertx.close();
  }

  @DisplayName("should provide a tenant-scoped PostgresClient after start")
  @Test
  void shouldProvideTenantScopedPostgresClient_afterStart() {
    // arrange
    PostgresTestSupport.start();
    var vertx = Vertx.vertx();

    // act
    PostgresClient client = PostgresTestSupport.getClient(vertx, "test-tenant");

    // assert
    assertThat(client).isNotNull();
    vertx.close();
  }

  @DisplayName("should clear every listed table of the tenant schema")
  @Test
  void shouldClearEveryListedTable() {
    // arrange
    PostgresTestSupport.start();
    var vertx = Vertx.vertx();
    var client = PostgresTestSupport.getClient(vertx);
    var schema = PostgresClient.convertToPsqlStandard("diku");
    await(client.execute("CREATE ROLE " + schema + " LOGIN PASSWORD 'diku'"));
    await(client.execute("CREATE SCHEMA " + schema + " AUTHORIZATION " + schema));
    var tenantClient = PostgresTestSupport.getClient(vertx, "diku");
    await(tenantClient.execute("CREATE TABLE " + schema + ".first_table (id int)"));
    await(tenantClient.execute("CREATE TABLE " + schema + ".second_table (id int)"));
    await(tenantClient.execute("INSERT INTO " + schema + ".first_table VALUES (1)"));
    await(tenantClient.execute("INSERT INTO " + schema + ".second_table VALUES (1)"));

    // act
    await(PostgresTestSupport.clearTables(vertx, "diku", "first_table", "second_table"));

    // assert
    var count = await(tenantClient.selectSingle(
      "SELECT (SELECT count(*) FROM " + schema + ".first_table) + (SELECT count(*) FROM " + schema + ".second_table)"));
    assertThat(count.getLong(0)).isZero();
    await(vertx.close());
  }

  @DisplayName("should not throw when start is called a second time")
  @Test
  void shouldNotThrow_whenStartCalledTwice() {
    assertThatNoException().isThrownBy(() -> {
      PostgresTestSupport.start();
      PostgresTestSupport.start();
    });
  }

  @DisplayName("should not throw when stop is called while already stopped")
  @Test
  void shouldNotThrow_whenStopCalledWhileAlreadyStopped() {
    assertThatNoException().isThrownBy(PostgresTestSupport::stop);
  }

  @DisplayName("should start with a custom docker image without throwing")
  @Test
  void shouldStartWithCustomDockerImage_withoutThrowing() {
    assertThatNoException().isThrownBy(
      () -> PostgresTestSupport.start(PostgresTesterContainer.DEFAULT_IMAGE_NAME));
  }
}
