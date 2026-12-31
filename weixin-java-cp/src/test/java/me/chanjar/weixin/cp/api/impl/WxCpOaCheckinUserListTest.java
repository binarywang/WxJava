package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

public class WxCpOaCheckinUserListTest {
  private final Date start = new Date(1000000L);
  private final Date end = new Date(2000000L);
  private WxCpService cp;
  private WxCpOaServiceImpl service;

  /**
   * 为每个用例初始化打卡服务并模拟 POST 响应.
   *
   * @throws WxErrorException 模拟的 POST 方法声明的受检异常
   */
  @BeforeMethod
  public void setUp() throws WxErrorException {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
    when(cp.post(anyString(), anyString())).thenReturn(
      "{\"checkindata\":[],\"info\":[],\"datas\":[],\"schedule_list\":[]}");
    service = new WxCpOaServiceImpl(cp);
  }

  @DataProvider
  public Object[][] userCounts() {
    return new Object[][]{{null}, {0}, {1}, {100}, {101}};
  }

  @Test(dataProvider = "userCounts")
  public void getCheckinData(Integer count) throws WxErrorException {
    checkQuery(count, ids -> service.getCheckinData(1, start, end, ids), "getcheckindata",
      "{\"opencheckindatatype\":1,\"starttime\":1000,\"endtime\":2000}");
  }

  @Test(dataProvider = "userCounts")
  public void getCheckinOption(Integer count) throws WxErrorException {
    checkQuery(count, ids -> service.getCheckinOption(start, ids), "getcheckinoption", "{\"datetime\":1000}");
  }

  @Test(dataProvider = "userCounts")
  public void getCheckinDayData(Integer count) throws WxErrorException {
    checkQuery(count, ids -> service.getCheckinDayData(start, end, ids), "getcheckin_daydata",
      "{\"starttime\":1000,\"endtime\":2000}");
  }

  @Test(dataProvider = "userCounts")
  public void getCheckinMonthData(Integer count) throws WxErrorException {
    checkQuery(count, ids -> service.getCheckinMonthData(start, end, ids), "getcheckin_monthdata",
      "{\"starttime\":1000,\"endtime\":2000}");
  }

  @Test(dataProvider = "userCounts")
  public void getCheckinScheduleList(Integer count) throws WxErrorException {
    checkQuery(count, ids -> service.getCheckinScheduleList(start, end, ids), "getcheckinschedulist",
      "{\"starttime\":1000,\"endtime\":2000}");
  }

  private void checkQuery(Integer count, Query query, String path, String fields) throws WxErrorException {
    List<String> ids = count == null ? null : IntStream.range(0, count)
      .mapToObj(i -> "user" + i).collect(Collectors.toList());
    if (count == null || count == 0 || count == 101) {
      WxRuntimeException error = expectThrows(WxRuntimeException.class, () -> query.execute(ids));
      assertEquals(error.getMessage(), "用户列表不能为空，不超过 100 个，若用户超过 100 个，请分批获取");
      verifyNoInteractions(cp);
      return;
    }

    JsonObject expected = GsonParser.parse(fields);
    expected.add("useridlist", WxCpGsonBuilder.create().toJsonTree(ids));
    assertTrue(query.execute(ids).isEmpty());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(cp).getWxCpConfigStorage();
    verify(cp).post(eq("https://api.test/cgi-bin/checkin/" + path), body.capture());
    verifyNoMoreInteractions(cp);
    assertEquals(GsonParser.parse(body.getValue()), expected);
  }

  private interface Query {
    List<?> execute(List<String> ids) throws WxErrorException;
  }
}
