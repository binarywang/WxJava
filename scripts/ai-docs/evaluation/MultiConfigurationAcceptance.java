package example;

import com.binarywang.spring.starter.wxjava.miniapp.properties.WxMaMultiProperties;
import com.binarywang.spring.starter.wxjava.miniapp.properties.WxMaSingleProperties;

import static example.ConfigurationAcceptance.bind;
import static example.ConfigurationAcceptance.check;

public final class MultiConfigurationAcceptance {
  private static void account(WxMaSingleProperties account, String prefix) {
    check(account != null && ("${WX_" + prefix + "_APP_ID}").equals(account.getAppId())
      && ("${WX_" + prefix + "_SECRET}").equals(account.getAppSecret()));
  }

  public static void main(String[] args) throws Exception {
    WxMaMultiProperties multi = bind(args[1], 4, WxMaMultiProperties.PREFIX, WxMaMultiProperties.class);
    check(multi.getApps().size() == 2);
    account(multi.getApps().get("north"), "NORTH");
    account(multi.getApps().get("south"), "SOUTH");
  }
}
