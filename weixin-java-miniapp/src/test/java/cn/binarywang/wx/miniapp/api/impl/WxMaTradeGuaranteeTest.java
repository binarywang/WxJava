package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaTradeGuaranteeService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.trade.*;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.*;

public class WxMaTradeGuaranteeTest {

  @Test
  public void getPenaltyListUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxaapi/wxamptrade/get_penalty_list";
    WxMaService service = mock(WxMaService.class);
    when(service.get(url, "offset=0&limit=10")).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"currentScore\":55.25,\"totalNum\":1,"
        + "\"appealList\":[{\"illegalOrderId\":2921020570379436032,\"complaintOrderId\":\"FAKE_COMPLAINT\","
        + "\"illegalWording\":\"示例说明\",\"status\":6,\"minusScore\":2.5,\"orderId\":\"payorder@FAKE_ORDER\","
        + "\"illegalTime\":2200000000,\"updateTime\":2200000001}]}");
    WxMaTradeGuaranteeService api = new WxMaTradeGuaranteeServiceImpl(service);
    WxMaTradePenaltyListResponse result = api.getPenaltyList(0, 10);
    verify(service).get(url, "offset=0&limit=10");
    assertEquals(result.getCurrentScore().toPlainString(), "55.25");
    assertEquals(result.getTotalNum(), Long.valueOf(1));
    assertEquals(result.getAppealList().get(0).getIllegalOrderId(), "2921020570379436032");
    assertEquals(result.getAppealList().get(0).getOrderId(), "payorder@FAKE_ORDER");
    assertEquals(result.getAppealList().get(0).getMinusScore().toPlainString(), "2.5");
    assertEquals(result.getAppealList().get(0).getUpdateTime(), Long.valueOf(2200000001L));
  }

  @Test
  public void getGuaranteeStatusUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxaapi/wxamptrade/get_guarantee_status";
    WxMaService service = mock(WxMaService.class);
    when(service.get(url, null)).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"isActived\":false,\"msg\":\"暂未开通\",\"reasons\":[\"示例原因\"]}");
    WxMaTradeGuaranteeService api = new WxMaTradeGuaranteeServiceImpl(service);
    WxMaTradeGuaranteeStatusResponse result = api.getGuaranteeStatus();
    verify(service).get(url, null);
    assertEquals(result.getIsActived(), Boolean.FALSE);
    assertEquals(result.getReasons().get(0), "示例原因");
  }
}
