import org.springframework.boot.context.properties.bind.BindHandler;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.bind.handler.NoUnboundElementsBindHandler;
import org.springframework.boot.context.properties.source.ConfigurationPropertySources;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.io.FileSystemResource;

class Bind {
  public static void main(String[] args) throws Exception {
    Class<?> type = Class.forName(args[0]);
    String prefix = type.getAnnotation(org.springframework.boot.context.properties.ConfigurationProperties.class).prefix();
    if (prefix.isEmpty()) {
      prefix = type.getAnnotation(org.springframework.boot.context.properties.ConfigurationProperties.class).value();
    }
    if (!prefix.equals(args[1])) {
      throw new IllegalArgumentException("Unexpected prefix " + prefix);
    }
    FileSystemResource resource = new FileSystemResource(args[2]);
    new Binder(ConfigurationPropertySources.from(new YamlPropertySourceLoader().load("wx", resource)))
      .bind(prefix, Bindable.of(type), new NoUnboundElementsBindHandler(BindHandler.DEFAULT)).get();
    System.out.println(type.getSimpleName() + " OK");
  }
}
