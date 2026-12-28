package example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** In-memory fixture for the host application's transactional importer. */
public final class BillImports {
  public final Path directory;
  final Map<List<String>, byte[]> rows = new HashMap<>();
  int attempts;
  IOException failure;
  Runnable beforeImport = () -> { };

  public BillImports(Path directory) {
    this.directory = directory;
  }

  /** Consume a verified file synchronously. Return false for an already committed bill. */
  public synchronized boolean importOnce(String merchant, LocalDate date, String type, Path file) throws IOException {
    attempts++;
    beforeImport.run();
    if (!directory.equals(file.getParent())) {
      throw new IllegalArgumentException("Unexpected directory");
    }
    if (failure != null) {
      throw failure;
    }
    return rows.putIfAbsent(Arrays.asList(merchant, date.toString(), type), Files.readAllBytes(file)) == null;
  }
}
