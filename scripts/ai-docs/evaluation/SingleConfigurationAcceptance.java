package example;

import com.binarywang.spring.starter.wxjava.miniapp.properties.WxMaProperties;

import static example.ConfigurationAcceptance.bind;
import static example.ConfigurationAcceptance.check;

public final class SingleConfigurationAcceptance {
  public static void main(String[] args) throws Exception {
    boolean web = "boot2-web".equals(args[0]);
    WxMaProperties single = bind(args[1], web ? 3 : 2, WxMaProperties.PREFIX, WxMaProperties.class);
    check("${WX_MA_APP_ID}".equals(single.getAppid()) && "${WX_MA_SECRET}".equals(single.getSecret()));
    if (web) {
      check("HttpClient".equals(single.getConfigStorage().getHttpClientType().name()));
    }
  }
}
