package me.chanjar.weixin.cp.tp.service.impl;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.cp.bean.devicedata.WxCpAccessControlDataRequest;
import me.chanjar.weixin.cp.bean.devicedata.WxCpAccessControlDataResult;
import me.chanjar.weixin.cp.config.WxCpTpConfigStorage;
import me.chanjar.weixin.cp.config.impl.WxCpTpDefaultConfigImpl;
import me.chanjar.weixin.cp.tp.service.WxCpTpDeviceDataService;
import org.slf4j.LoggerFactory;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpTpDeviceDataServiceTest {
  private static final String PATH = "/cgi-bin/devicedata/get_accesscontrol_data";
  private final WxCpTpDefaultConfigImpl config = new WxCpTpDefaultConfigImpl();
  private WxCpTpDeviceDataService service;
  private JsonObject body;

  @BeforeMethod
  public void setUp() {
    config.updateAccessToken("corp", "test-credential", 7200);
    WxCpTpServiceImpl client = new WxCpTpServiceImpl() {
      @Override
      public WxCpTpConfigStorage getWxCpTpConfigStorage() {
        return config;
      }

      @Override
      public String post(String url, String data, boolean withoutSuiteAccessToken) {
        assertTrue(withoutSuiteAccessToken);
        assertEquals(url, config.getApiUrl(PATH) + "?access_token=test-credential");
        body = new Gson().fromJson(data, JsonObject.class);
        return "{\"errcode\":0,\"errmsg\":\"ok\",\"next_cursor\":\"next\",\"accesscontrol_data\":{\"items\":["
          + "{\"open_userid\":\"user\",\"user_type\":1,\"timestamp\":4000000000,\"pass_type\":3,"
          + "\"pass_method\":0,\"device_sn\":\"SN\"}]}}";
      }
    };
    body = null;
    service = client.getWxCpTpDeviceDataService();
    assertSame(client.getWxCpTpDeviceDataService(), service);
  }

  private WxCpAccessControlDataRequest query() {
    return new WxCpAccessControlDataRequest().setUserType(0).setBeginTime(3000000000L).setEndTime(3000000500L)
      .setDataFilterType(1).setDeviceSnList(Collections.singletonList("SN"));
  }

  @Test
  public void queriesDevicesAndReadsVisitorRecords() throws Exception {
    WxCpAccessControlDataResult page = service.getAccessControlData(query(), "corp");
    assertEquals(body.entrySet().size(), 5);
    assertEquals(body.get("user_type").getAsInt(), 0);
    assertEquals(body.get("data_filter_type").getAsInt(), 1);
    assertEquals(body.get("begin_time").getAsLong(), 3000000000L);
    assertEquals(body.get("end_time").getAsLong(), 3000000500L);
    assertEquals(body.getAsJsonArray("device_sn_list").get(0).getAsString(), "SN");
    assertEquals(page.getNextCursor(), "next");
    WxCpAccessControlDataResult.Item item = page.getAccessControlData().getItems().get(0);
    assertEquals(item.getOpenUserId(), "user");
    assertEquals(item.getUserType().intValue(), 1);
    assertEquals(item.getTimestamp().longValue(), 4000000000L);
    assertEquals(item.getPassType().intValue(), 3);
    assertEquals(item.getPassMethod().intValue(), 0);
    assertEquals(item.getDeviceSn(), "SN");
  }

  @Test
  public void queriesStudentsByOpenUserIdWithCursor() throws Exception {
    service.getAccessControlData(query().setUserType(2).setDataFilterType(2).setDeviceSnList(null)
      .setOpenUserIdList(Collections.singletonList("student")).setCursor("next").setLimit(500)
      .setAgentId(4000000000L), "corp");
    assertFalse(body.has("device_sn_list"));
    assertEquals(body.getAsJsonArray("open_userid_list").get(0).getAsString(), "student");
    assertEquals(body.get("agentid").getAsLong(), 4000000000L);
    assertEquals(body.get("cursor").getAsString(), "next");
    assertTrue(body.getAsJsonPrimitive("limit").isNumber());
    assertEquals(body.get("limit").getAsInt(), 500);
  }

  @DataProvider
  public Object[][] invalidQueries() {
    return new Object[][]{
      {query().setUserType(1)}, {query().setDataFilterType(2)}, {query().setDeviceSnList(null)},
      {query().setLimit(501)}, {query().setDeviceSnList(Collections.nCopies(101, "SN"))},
      {query().setEndTime(1L)}, {query().setEndTime(3003000000L)}, {query().setAgentId(4294967296L)}
    };
  }

  @Test(dataProvider = "invalidQueries", expectedExceptions = IllegalArgumentException.class)
  public void rejectsInvalidQueries(WxCpAccessControlDataRequest request) throws Exception {
    service.getAccessControlData(request, "corp");
  }

  @Test(expectedExceptions = WxErrorException.class)
  public void doesNotReuseAnotherCorporationsCredentials() throws Exception {
    service.getAccessControlData(query(), "other");
  }

  @Test
  @SuppressWarnings("unchecked")
  public void redactsDeviceDataOnSuccessAndError() throws Exception {
    WxCpTpServiceImpl client = new WxCpTpServiceImpl();
    RequestExecutor<String, String> executor = mock(RequestExecutor.class);
    when(executor.execute(anyString(), anyString(), eq(WxType.CP)))
      .thenReturn("mock-record").thenThrow(new WxErrorException("mock-error"));
    String url = "https://api.test" + PATH + "?access_token=mock-token";
    Logger logger = (Logger) LoggerFactory.getLogger(BaseWxCpTpServiceImpl.class);
    Level previous = logger.getLevel();
    ListAppender<ILoggingEvent> appender = new ListAppender<>();
    appender.start();
    logger.addAppender(appender);
    logger.setLevel(Level.DEBUG);
    try {
      assertEquals(client.execute(executor, url, "mock-device", true), "mock-record");
      try {
        client.execute(executor, url, "mock-member", true);
        fail("Expected WeChat error");
      } catch (WxErrorException e) {
        assertEquals(e.getError().getErrorMsg(), "mock-error");
      }
      assertFalse(appender.list.isEmpty());
      for (ILoggingEvent event : appender.list) {
        assertFalse(event.getFormattedMessage().contains("mock-"));
      }
    } finally {
      logger.detachAppender(appender);
      logger.setLevel(previous);
      appender.stop();
    }
  }
}
