package example;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Properties;
import org.springframework.boot.context.properties.bind.BindHandler;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.bind.handler.NoUnboundElementsBindHandler;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;

final class ConfigurationAcceptance {
  static void check(boolean matches) {
    if (!matches) {
      throw new AssertionError("Unexpected account configuration");
    }
  }

  static <T> T bind(String path, int size, String prefix, Class<T> type) throws IOException {
    Properties properties = new Properties() {
      @Override
      public synchronized Object put(Object key, Object value) {
        check(!containsKey(key));
        return super.put(key, value);
      }
    };
    try (Reader reader = Files.newBufferedReader(Paths.get(path), StandardCharsets.UTF_8)) {
      properties.load(reader);
    }
    check(properties.size() == size);
    Binder binder = new Binder(new MapConfigurationPropertySource(properties));
    BindHandler handler = new NoUnboundElementsBindHandler(BindHandler.DEFAULT);
    return binder.bind(prefix, Bindable.of(type), handler).get();
  }
}
