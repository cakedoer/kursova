package reports;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ReportExporter {
  private static final ObjectMapper objectMapper = new ObjectMapper();

  static {
    objectMapper.registerModule(new JavaTimeModule());
  }

  public static void writeToFile(String fileName, Object o) {
    try (var outputStream =
        Files.newOutputStream(
            Paths.get(fileName), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
      objectMapper.writerWithDefaultPrettyPrinter().writeValue(outputStream, o);
    } catch (IOException e) {
      log.error("Uh oh");
    }
  }
}
