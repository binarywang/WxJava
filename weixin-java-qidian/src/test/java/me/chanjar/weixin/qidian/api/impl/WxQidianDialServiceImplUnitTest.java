package me.chanjar.weixin.qidian.api.impl;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import java.util.Arrays;
import java.util.Collections;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.qidian.api.WxQidianService;
import me.chanjar.weixin.qidian.bean.dial.IVRDialRequest;
import me.chanjar.weixin.qidian.bean.dial.IVRDialResponse;
import me.chanjar.weixin.qidian.bean.dial.IVRListResponse;
import me.chanjar.weixin.qidian.config.impl.WxQidianDefaultConfigImpl;
import me.chanjar.weixin.qidian.enums.WxQidianApiUrl;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;

/**
 * 企点话务接口（{@link WxQidianDialServiceImpl}）离线单元测试与日志脱敏验证.
 */
public class WxQidianDialServiceImplUnitTest {

  @Test
  public void testIvrDialLogSanitizationAndGetIvrList() throws WxErrorException {
    final String[] lastPostBody = new String[1];
    WxQidianService mockService = new WxQidianServiceImpl() {
      @Override
      public String post(WxQidianApiUrl url, String postData) {
        assertEquals(url, WxQidianApiUrl.Dial.IVR_DIAL);
        lastPostBody[0] = postData;
        return "{\"code\":0,\"errcode\":0,\"errmsg\":\"ok\",\"callid\":\"call-1001\"}";
      }

      @Override
      public String get(WxQidianApiUrl url, String queryParam) {
        assertEquals(url, WxQidianApiUrl.Dial.GET_IVR_LIST);
        return "{\"errcode\":0,\"errmsg\":\"ok\",\"node\":[{\"ivr_id\":\"433\",\"ivr_name\":\"自动接听\"}]}";
      }
    };
    WxQidianDefaultConfigImpl config = new WxQidianDefaultConfigImpl();
    config.setAppId("qd_app_02");
    mockService.setWxMpConfigStorage(config);

    WxQidianDialServiceImpl dialService = new WxQidianDialServiceImpl(mockService);

    IVRDialRequest req = new IVRDialRequest();
    req.setPhone_number("13800138000");
    req.setIvr_id("433");
    req.setCorp_phone_list(Collections.singletonList("010-88880001"));
    req.setBackup_corp_phone_list(Arrays.asList("010-88880002"));

    // toString() 脱敏断言，toJson() 保留完整外呼载荷
    assertFalse(req.toString().contains("13800138000"));
    assertFalse(req.toString().contains("010-88880001"));
    assertFalse(req.toString().contains("010-88880002"));
    assertTrue(req.toJson().contains("13800138000"));

    Logger logger = (Logger) LoggerFactory.getLogger(WxQidianDialServiceImpl.class);
    Level prev = logger.getLevel();
    ListAppender<ILoggingEvent> appender = new ListAppender<>();
    appender.start();
    logger.addAppender(appender);
    logger.setLevel(Level.DEBUG);
    try {
      IVRDialResponse dialResp = dialService.ivrDial(req);
      assertEquals(dialResp.getCallid(), "call-1001");
      assertEquals(dialResp.getCode(), Integer.valueOf(0));
      assertTrue(lastPostBody[0].contains("13800138000"));

      for (ILoggingEvent event : appender.list) {
        String msg = event.getFormattedMessage();
        assertFalse(msg.contains("13800138000"));
        assertFalse(msg.contains("010-88880001"));
        assertFalse(msg.contains("010-88880002"));
        assertFalse(msg.contains("创建菜单"));
      }
    } finally {
      logger.detachAppender(appender);
      appender.stop();
      logger.setLevel(prev);
    }

    IVRListResponse listResp = dialService.getIVRList();
    assertEquals(listResp.getNode().size(), 1);
    assertEquals(listResp.getNode().get(0).getIvr_id(), "433");
    assertEquals(listResp.getNode().get(0).getIvr_name(), "自动接听");

    expectThrows(WxErrorException.class, () -> dialService.ivrDial(null));
  }
}
