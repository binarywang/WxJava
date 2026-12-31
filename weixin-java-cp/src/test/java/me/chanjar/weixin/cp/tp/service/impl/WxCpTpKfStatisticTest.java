package me.chanjar.weixin.cp.tp.service.impl;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpKfService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.impl.WxCpKfServiceImpl;
import me.chanjar.weixin.cp.bean.kf.WxCpKfGetStatisticResp;
import me.chanjar.weixin.cp.config.impl.WxCpDefaultConfigImpl;
import me.chanjar.weixin.cp.constant.WxCpApiPathConsts;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;

/**
 * 微信客服组件获取客服数据统计接口离线单元测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxCpTpKfStatisticTest {

  @Test
  public void testGetStatistic() throws WxErrorException {
    WxCpService cpService = mock(WxCpService.class);
    WxCpDefaultConfigImpl config = new WxCpDefaultConfigImpl();
    when(cpService.getWxCpConfigStorage()).thenReturn(config);

    String responseJson = "{"
      + "\"errcode\":0,"
      + "\"errmsg\":\"ok\","
      + "\"statistic_list\":["
      + "  {"
      + "    \"stat_time\":1645545600,"
      + "    \"statistic\":{"
      + "      \"session_cnt\":2,"
      + "      \"customer_cnt\":1,"
      + "      \"customer_msg_cnt\":6,"
      + "      \"upgrade_service_customer_cnt\":1,"
      + "      \"ai_session_reply_cnt\":2,"
      + "      \"servicer_session_cnt\":1,"
      + "      \"reply_rate\":0.5,"
      + "      \"first_reply_average_sec\":30.5,"
      + "      \"satisfaction_investgate_cnt\":1,"
      + "      \"satisfaction_participation_rate\":1.0,"
      + "      \"satisfied_rate\":0.8,"
      + "      \"middling_rate\":0.2,"
      + "      \"dissatisfied_rate\":0.0"
      + "    }"
      + "  }"
      + "]"
      + "}";
    when(cpService.post(anyString(), anyString())).thenReturn(responseJson);

    WxCpKfService kfService = new WxCpKfServiceImpl(cpService);
    WxCpKfGetStatisticResp resp = kfService.getStatistic(1645545600L, 1645632000L);

    ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cpService).post(urlCaptor.capture(), bodyCaptor.capture());

    assertEquals(urlCaptor.getValue(), config.getApiUrl(WxCpApiPathConsts.Kf.GET_STATISTIC));
    JsonObject reqObj = JsonParser.parseString(bodyCaptor.getValue()).getAsJsonObject();
    assertEquals(reqObj.get("start_time").getAsLong(), 1645545600L);
    assertEquals(reqObj.get("end_time").getAsLong(), 1645632000L);

    assertNotNull(resp);
    assertEquals(resp.getErrcode(), Long.valueOf(0L));
    assertEquals(resp.getStatisticList().size(), 1);
    WxCpKfGetStatisticResp.StatisticItem item = resp.getStatisticList().get(0);
    assertEquals(item.getStatTime(), Long.valueOf(1645545600L));
    WxCpKfGetStatisticResp.Statistic stat = item.getStatistic();
    assertNotNull(stat);
    assertEquals(stat.getSessionCnt(), Long.valueOf(2L));
    assertEquals(stat.getCustomerCnt(), Long.valueOf(1L));
    assertEquals(stat.getCustomerMsgCnt(), Long.valueOf(6L));
    assertEquals(stat.getUpgradeServiceCustomerCnt(), Long.valueOf(1L));
    assertEquals(stat.getAiSessionReplyCnt(), Long.valueOf(2L));
    assertEquals(stat.getServicerSessionCnt(), Long.valueOf(1L));
    assertEquals(stat.getReplyRate(), Float.valueOf(0.5f));
    assertEquals(stat.getFirstReplyAverageSec(), Float.valueOf(30.5f));
    assertEquals(stat.getSatisfactionInvestgateCnt(), Long.valueOf(1L));
    assertEquals(stat.getSatisfactionParticipationRate(), Float.valueOf(1.0f));
    assertEquals(stat.getSatisfiedRate(), Float.valueOf(0.8f));
    assertEquals(stat.getMiddlingRate(), Float.valueOf(0.2f));
    assertEquals(stat.getDissatisfiedRate(), Float.valueOf(0.0f));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetStatisticNullStartTime() throws WxErrorException {
    WxCpService cpService = mock(WxCpService.class);
    WxCpKfService kfService = new WxCpKfServiceImpl(cpService);
    try {
      kfService.getStatistic(null, 1645632000L);
    } finally {
      verifyNoInteractions(cpService);
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetStatisticNullEndTime() throws WxErrorException {
    WxCpService cpService = mock(WxCpService.class);
    WxCpKfService kfService = new WxCpKfServiceImpl(cpService);
    try {
      kfService.getStatistic(1645545600L, null);
    } finally {
      verifyNoInteractions(cpService);
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetStatisticEndTimeBeforeStartTime() throws WxErrorException {
    WxCpService cpService = mock(WxCpService.class);
    WxCpKfService kfService = new WxCpKfServiceImpl(cpService);
    try {
      kfService.getStatistic(1645632000L, 1645545600L);
    } finally {
      verifyNoInteractions(cpService);
    }
  }
}
