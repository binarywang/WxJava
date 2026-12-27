package me.chanjar.weixin.mp.api;

import me.chanjar.weixin.common.api.SaturatedRouterPool;
import me.chanjar.weixin.mp.api.impl.WxMpServiceImpl;
import me.chanjar.weixin.mp.bean.message.WxMpXmlMessage;
import me.chanjar.weixin.mp.config.WxMpConfigStorage;
import me.chanjar.weixin.mp.config.impl.WxMpDefaultConfigImpl;
import me.chanjar.weixin.mp.util.WxMpConfigStorageHolder;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;

public class WxMpMessageRouterCallerRunsTest {
  @Test
  public void testCallerAccountSurvivesSuccessAndFailure() throws InterruptedException {
    String previous = WxMpConfigStorageHolder.get();
    try {
      WxMpServiceImpl service = new WxMpServiceImpl();
      Map<String, WxMpConfigStorage> configs = new HashMap<>();
      for (String id : Arrays.asList("caller", "other")) {
        WxMpDefaultConfigImpl config = new WxMpDefaultConfigImpl();
        config.setAppId(id);
        configs.put(id, config);
      }
      service.setMultiConfigStorages(configs, "caller");
      SaturatedRouterPool.run(pool -> {
        WxMpMessageRouter router = new WxMpMessageRouter(service, pool);
        List<String> accounts = new ArrayList<>();
        router.rule().async(true).handler((input, context, api, sessions) -> {
          accounts.add(api.getWxMpConfigStorage().getAppId());
          api.switchoverTo("other");
          return null;
        }).next().rule().async(true).handler((input, context, api, sessions) -> {
          accounts.add(api.getWxMpConfigStorage().getAppId());
          api.switchoverTo("other");
          throw new IllegalStateException("模拟切换账号后失败");
        }).next().rule().async(false).handler((input, context, api, sessions) -> {
          accounts.add(api.getWxMpConfigStorage().getAppId());
          return null;
        }).end();

        WxMpXmlMessage message = new WxMpXmlMessage();
        message.setFromUser("caller-runs-mp");
        router.route(message);
        assertEquals(accounts, Arrays.asList("caller", "caller", "caller"));
        assertEquals(WxMpConfigStorageHolder.get(), "caller");
      });
    } finally {
      WxMpConfigStorageHolder.set(previous);
    }
  }
}
