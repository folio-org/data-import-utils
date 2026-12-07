package org.folio.dataimport.testsupport.io;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TestResourcesTest {

  @TempDir
  private Path directory;

  @DisplayName("should return file content as UTF-8 text")
  @Test
  void shouldReturnContent_whenFileExists() throws IOException {
    // arrange
    var file = Files.writeString(directory.resolve("fixture.json"), "{\"title\":\"Zürich\"}");

    // act
    var content = TestResources.readString(file.toString());

    // assert
    assertThat(content).isEqualTo("{\"title\":\"Zürich\"}");
  }

  @DisplayName("should fail with the path in the message when file is missing")
  @Test
  void shouldThrow_whenFileIsMissing() {
    var path = directory.resolve("missing.json").toString();

    assertThatThrownBy(() -> TestResources.readString(path))
      .isInstanceOf(UncheckedIOException.class)
      .hasMessageContaining("missing.json");
  }
}
