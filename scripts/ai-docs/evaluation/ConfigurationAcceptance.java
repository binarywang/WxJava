package example;

import com.binarywang.spring.starter.wxjava.miniapp.properties.WxMaMultiProperties;
import com.binarywang.spring.starter.wxjava.miniapp.properties.WxMaProperties;
import com.binarywang.spring.starter.wxjava.miniapp.properties.WxMaSingleProperties;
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

public final class ConfigurationAcceptance {
  private static void check(boolean matches) {
    if (!matches) {
      throw new AssertionError("Unexpected account configuration");
    }
  }

  private static void account(WxMaSingleProperties account, String prefix) {
    check(account != null && ("${WX_" + prefix + "_APP_ID}").equals(account.getAppId())
      && ("${WX_" + prefix + "_SECRET}").equals(account.getAppSecret()));
  }

  public static void main(String[] args) throws Exception {
    Properties properties = new Properties() {
      @Override
      public synchronized Object put(Object key, Object value) {
        check(!containsKey(key));
        return super.put(key, value);
      }
    };
    try (Reader reader = Files.newBufferedReader(Paths.get(args[1]), StandardCharsets.UTF_8)) {
      properties.load(reader);
    }
    Binder binder = new Binder(new MapConfigurationPropertySource(properties));
    BindHandler handler = new NoUnboundElementsBindHandler(BindHandler.DEFAULT);
    if ("multi".equals(args[0]) || "multi-tenant".equals(args[0])) {
      WxMaMultiProperties multi = binder.bind(WxMaMultiProperties.PREFIX,
        Bindable.of(WxMaMultiProperties.class), handler).get();
      check(properties.size() == 4 && multi.getApps().size() == 2);
      account(multi.getApps().get("north"), "NORTH");
      account(multi.getApps().get("south"), "SOUTH");
    } else {
      WxMaProperties single = binder.bind(WxMaProperties.PREFIX, Bindable.of(WxMaProperties.class), handler).get();
      boolean web = "boot2-web".equals(args[0]);
      check(properties.size() == (web ? 3 : 2) && "${WX_MA_APP_ID}".equals(single.getAppid())
        && "${WX_MA_SECRET}".equals(single.getSecret()));
      if (web) {
        check("HttpClient".equals(single.getConfigStorage().getHttpClientType().name()));
      }
    }
  }
}
