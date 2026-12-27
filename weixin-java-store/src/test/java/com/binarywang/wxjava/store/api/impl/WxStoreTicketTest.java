package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.api.WxStoreKfService;
import com.binarywang.wxjava.store.bean.kf.MchTicket;
import com.binarywang.wxjava.store.bean.kf.MchTicketListParam;
import com.binarywang.wxjava.store.bean.kf.MchTicketOperateParam;
import com.binarywang.wxjava.store.bean.kf.TicketClassConfigResponse;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.HttpClientType;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.*;

public class WxStoreTicketTest {
  private static final String BASE = "https://api.weixin.qq.com/channels/ec/platformkf/";
  private BaseWxStoreServiceImpl<?, ?> service;
  private WxStoreKfService kf;

  @BeforeMethod
  public void init() {
    service = mock(BaseWxStoreServiceImpl.class);
    when(service.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    kf = new WxStoreKfServiceImpl(service);
  }

  @Test
  public void config() throws WxErrorException {
    when(service.executeWithoutLog(any(), eq(BASE + "getticketclassconfig"), eq("{}")))
      .thenReturn("{\"mch_reply_options\":{\"conf_list\":[{\"ticket_class_type\":9,"
        + "\"option_list\":[{\"option_id\":12,\"is_must_confer_time\":true}]}]}}");
    TicketClassConfigResponse.ReplyOption option = kf.getTicketClassConfig().getMchReplyOptions()
      .getConfList().get(0).getOptionList().get(0);
    assertEquals(option.getOptionId().intValue(), 12);
    assertTrue(option.getIsMustConferTime());
  }

  @Test
  public void list() throws WxErrorException {
    MchTicketListParam param = new MchTicketListParam();
    param.setStart(0);
    param.setSearchStartTime(2200000000L);
    when(service.executeWithoutLog(any(), eq(BASE + "getmchticketlist"), anyString())).thenAnswer(call -> {
      assertEquals(GsonParser.parse(call.<String>getArgument(2)), GsonParser.parse("{\"start\":0,\"search_start_time\":2200000000}"));
      return "{\"ticket_item_list\":[{\"order_info\":{\"goods_list\":[{\"sku_id\":5000000000}]}}]}";
    });
    MchTicket item = kf.getMchTicketList(param).getTicketItemList().get(0);
    assertEquals(item.getOrderInfo().getGoodsList().get(0).getSkuId().longValue(), 5000000000L);
  }

  @Test
  public void detail() throws WxErrorException {
    when(service.executeWithoutLog(any(), eq(BASE + "getmchticketdetail"), eq("{\"ticket_id\":\"001\"}")))
      .thenReturn("{\"merchant_ticket\":{\"ticket_id\":\"001\",\"platform_operate\":{\"audit_result\":2}}}");
    MchTicket ticket = kf.getMchTicketDetail("001").getMerchantTicket();
    assertEquals(ticket.getTicketId(), "001");
    assertEquals(ticket.getPlatformOperate().getAuditResult().intValue(), 2);
  }

  @Test
  public void operate() throws WxErrorException {
    MchTicketOperateParam param = new MchTicketOperateParam();
    param.setTicketId("001");
    param.setReplyOption(12);
    param.setConferTime(2200000000L);
    when(service.executeWithoutLog(any(), eq(BASE + "operatemchticket"), anyString())).thenAnswer(call -> {
      assertEquals(GsonParser.parse(call.<String>getArgument(2)),
        GsonParser.parse("{\"ticket_id\":\"001\",\"reply_option\":12,\"confer_time\":2200000000}"));
      return "{\"errcode\":0}";
    });
    assertTrue(kf.operateMchTicket(param).isSuccess());
  }

  @Test
  public void keepsTicketsOptionalForCustomImplementations() throws Exception {
    assertTrue(WxStoreKfService.class.getMethod("getTicketClassConfig").isDefault());
    assertTrue(WxStoreKfService.class.getMethod("getMchTicketList", MchTicketListParam.class).isDefault());
    assertTrue(WxStoreKfService.class.getMethod("getMchTicketDetail", String.class).isDefault());
    assertTrue(WxStoreKfService.class.getMethod("operateMchTicket", MchTicketOperateParam.class).isDefault());
  }
}
