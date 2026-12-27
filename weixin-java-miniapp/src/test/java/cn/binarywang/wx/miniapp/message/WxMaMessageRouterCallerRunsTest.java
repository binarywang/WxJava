package cn.binarywang.wx.miniapp.message;

import cn.binarywang.wx.miniapp.api.impl.WxMaServiceImpl;
import cn.binarywang.wx.miniapp.bean.WxMaMessage;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import cn.binarywang.wx.miniapp.config.impl.WxMaDefaultConfigImpl;
import cn.binarywang.wx.miniapp.util.WxMaConfigHolder;
import me.chanjar.weixin.common.api.SaturatedRouterPool;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;

public class WxMaMessageRouterCallerRunsTest {
  @Test
  public void testCallerAccountSurvivesSuccessAndFailure() throws InterruptedException {
    String previous = WxMaConfigHolder.get();
    try {
      WxMaServiceImpl service = new WxMaServiceImpl();
      Map<String, WxMaConfig> configs = new HashMap<>();
      for (String id : Arrays.asList("caller", "other")) {
        WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
        config.setAppid(id);
        configs.put(id, config);
      }
      service.setMultiConfigs(configs, "caller");
      SaturatedRouterPool.run(pool -> {
        WxMaMessageRouter router = new WxMaMessageRouter(service, pool);
        List<String> accounts = new ArrayList<>();
        router.rule().async(true).handler((input, context, api, sessions) -> {
          accounts.add(api.getWxMaConfig().getAppid());
          api.switchoverTo("other");
          return null;
        }).next().rule().async(true).handler((input, context, api, sessions) -> {
          accounts.add(api.getWxMaConfig().getAppid());
          api.switchoverTo("other");
          throw new IllegalStateException("模拟切换账号后失败");
        }).next().rule().async(false).handler((input, context, api, sessions) -> {
          accounts.add(api.getWxMaConfig().getAppid());
          return null;
        }).end();

        WxMaMessage message = new WxMaMessage();
        message.setFromUser("caller-runs-miniapp");
        router.route(message);
        assertEquals(accounts, Arrays.asList("caller", "caller", "caller"));
        assertEquals(WxMaConfigHolder.get(), "caller");
      });
    } finally {
      WxMaConfigHolder.set(previous);
    }
  }
}
