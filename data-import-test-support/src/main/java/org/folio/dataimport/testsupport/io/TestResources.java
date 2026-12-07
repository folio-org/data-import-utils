package org.folio.dataimport.testsupport.io;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Reads test fixture files.
 */
public final class TestResources {

  private TestResources() {
    throw new UnsupportedOperationException("Cannot instantiate utility class.");
  }

  /**
   * Reads a whole file as UTF-8 text. Malformed input is replaced rather than rejected.
   *
   * @param path the file path, absolute or relative to the working directory, e.g.
   *             {@code src/test/resources/record.json}
   * @return the file content
   * @throws UncheckedIOException if the file cannot be read
   */
  public static String readString(String path) {
    try {
      return new String(Files.readAllBytes(Path.of(path)), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException("Failed to read test resource " + path, e);
    }
  }
}
