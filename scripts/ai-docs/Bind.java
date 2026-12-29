import com.binarywang.spring.starter.wxjava.mp.enums.StorageType;
import com.binarywang.spring.starter.wxjava.mp.properties.WxMpProperties;
import com.binarywang.spring.starter.wxjava.pay.config.WxPayAutoConfiguration;
import com.binarywang.spring.starter.wxjava.pay.properties.WxPayProperties;
import com.github.binarywang.wxpay.config.WxPayConfig;
import org.springframework.boot.context.properties.bind.BindHandler;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.bind.PropertySourcesPlaceholdersResolver;
import org.springframework.boot.context.properties.bind.handler.NoUnboundElementsBindHandler;
import org.springframework.boot.context.properties.source.ConfigurationPropertySources;
import org.springframework.boot.env.PropertiesPropertySourceLoader;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.io.FileSystemResource;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

class Bind {
  private static void verifyPayUrls(FileSystemResource resource, boolean payment, boolean refund, String refundUrl)
      throws Exception {
    String paymentUrl = "https://example.invalid/payment";
    Map<String, Object> values = new HashMap<>();
    values.put("WX_PAY_NOTIFY_URL", paymentUrl);
    if (refundUrl != null) {
      values.put("WX_PAY_REFUND_NOTIFY_URL", refundUrl);
    }
    MutablePropertySources sources = new MutablePropertySources();
    sources.addFirst(new MapPropertySource("test", values));
    new YamlPropertySourceLoader().load("wx", resource).forEach(sources::addLast);
    Binder binder = new Binder(ConfigurationPropertySources.from(sources), new PropertySourcesPlaceholdersResolver(sources));
    WxPayProperties properties = binder.bind("wx.pay", Bindable.of(WxPayProperties.class)).get();
    WxPayConfig config = new WxPayAutoConfiguration(properties).wxPayService().getConfig();
    if (!Objects.equals(payment ? paymentUrl : null, config.getNotifyUrl())
        || !Objects.equals(refund ? refundUrl : null, config.getRefundNotifyUrl())) {
      throw new IllegalStateException("Payment and refund callback URLs must bind independently");
    }
  }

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
    if (type == WxMpProperties.class && args[2].endsWith(".properties")) {
      Binder binder = new Binder(ConfigurationPropertySources.from(new PropertiesPropertySourceLoader().load("wx", resource)));
      WxMpProperties.ConfigStorage storage = binder.bind(prefix, Bindable.of(WxMpProperties.class),
          new NoUnboundElementsBindHandler(BindHandler.DEFAULT)).get().getConfigStorage();
      if (storage.getType() != StorageType.Jedis || !"wx:prod".equals(storage.getKeyPrefix())) {
        throw new IllegalStateException("Unexpected Redis storage or prefix in MP Starter README");
      }
      System.out.println("MP Starter Redis properties OK");
      return;
    }
    Object bound = new Binder(ConfigurationPropertySources.from(new YamlPropertySourceLoader().load("wx", resource)))
      .bind(prefix, Bindable.of(type), new NoUnboundElementsBindHandler(BindHandler.DEFAULT)).get();
    if (type == WxMpProperties.class && args.length == 4 && "proxy".equals(args[3])) {
      WxMpProperties.ConfigStorage storage = ((WxMpProperties) bound).getConfigStorage();
      if (!"proxy.example.org".equals(storage.getHttpProxyHost()) || !Integer.valueOf(8080).equals(storage.getHttpProxyPort())) {
        throw new IllegalStateException("Unexpected MP proxy configuration");
      }
      System.out.println("MP Starter HTTP proxy OK");
    }
    if (type == WxPayProperties.class) {
      boolean payment = args.length == 3 || "payment".equals(args[3]);
      boolean refund = args.length == 3 || "refund".equals(args[3]);
      verifyPayUrls(resource, payment, refund, null);
      verifyPayUrls(resource, payment, refund, "https://example.invalid/refund");
    }
    System.out.println(type.getSimpleName() + " OK");
  }
}
