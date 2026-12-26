package me.chanjar.weixin.qidian.api.impl;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.ResponseHandler;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;

public class WxQidianRequestLogTest {
  @Test
  public void testRequestLogsExcludeQueryAndPayload() throws WxErrorException {
    WxQidianServiceImpl service = new WxQidianServiceImpl() {
      @Override
      public String getAccessToken(boolean forceRefresh) {
        return "mock-private-token";
      }
    };
    RequestExecutor<String, String> executor = new RequestExecutor<String, String>() {
      @Override
      public String execute(String uri, String data, WxType type) throws IOException {
        Assert.assertTrue(uri.endsWith("?id=mock-private-id&access_token=mock-private-token"));
        if ("fail".equals(data)) {
          throw new IOException(uri);
        }
        return data;
      }

      @Override
      public void execute(String uri, String data, ResponseHandler<String> handler, WxType type) {
        throw new UnsupportedOperationException();
      }
    };
    Logger logger = (Logger) LoggerFactory.getLogger(BaseWxQidianServiceImpl.class);
    Level previous = logger.getLevel();
    ListAppender<ILoggingEvent> events = new ListAppender<>();
    events.start();
    logger.addAppender(events);
    logger.setLevel(Level.DEBUG);
    try {
      String url = "https://example.invalid/test?id=mock-private-id";
      Assert.assertEquals(service.executeInternal(executor, url, "mock-private-body"), "mock-private-body");
      try {
        service.executeInternal(executor, url, "fail");
        Assert.fail("应抛出请求异常");
      } catch (WxErrorException expected) {
        Assert.assertTrue(expected.getCause() instanceof IOException);
      }
      Assert.assertEquals(events.list.size(), 2);
      for (ILoggingEvent event : events.list) {
        Assert.assertTrue(event.getFormattedMessage().contains("/test"));
        Assert.assertFalse(event.getFormattedMessage().contains("mock-private"));
      }
    } finally {
      logger.detachAppender(events);
      events.stop();
      logger.setLevel(previous);
    }
  }
}
