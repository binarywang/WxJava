package com.binarywang.wxjava.store.api.impl;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

import com.binarywang.wxjava.store.bean.after.AfterSaleReasonsByOrderResponse;
import java.util.Arrays;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

public class WxStoreAfterSaleReshipTest extends WxStoreJsonRequestTestSupport {
  private static final String BASE = "/channels/ec/aftersale/";
  private static final String AFTER_SALE_ID = "offline-after-sale";
  private static final String WAYBILL_ID = "offline-waybill";
  private static final String RESHIP_BODY = "{\"after_sale_order_id\":\"" + AFTER_SALE_ID
    + "\",\"waybill_id\":\"" + WAYBILL_ID + "\",\"delivery_id\":\"YD\"}";

  @Test
  public void shouldQueryExchangeableSkuIds() throws WxErrorException {
    response = "{\"errcode\":0,\"sku_id_list\":[\"551\",\"552\"]}";

    assertEquals(service.getAfterSaleService().getExchangeableSkuList("111", "222", "333").getSkuIdList(),
      Arrays.asList("551", "552"));
    verifyPost(BASE + "getexchangeableskulist", "{\"order_id\":\"111\",\"product_id\":\"222\",\"sku_id\":\"333\"}");
  }

  @Test
  public void shouldSendReshipExpressInfo() throws WxErrorException {
    assertTrue(service.getAfterSaleService().merchantReship(AFTER_SALE_ID, WAYBILL_ID, "YD").isSuccess());
    verifyPost(BASE + "merchantreship", RESHIP_BODY);
  }

  @Test
  public void shouldUpdateOriginalReshipExpressInfo() throws WxErrorException {
    assertTrue(service.getAfterSaleService().merchantUpdateReshipExpress(AFTER_SALE_ID, WAYBILL_ID, "YD").isSuccess());
    verifyPost(BASE + "merchantupdatereshipexpress", RESHIP_BODY);
  }

  @Test
  public void shouldRejectEmptyReshipResponse() {
    response = "";

    expectThrows(WxErrorException.class, () -> service.getAfterSaleService().merchantReship(AFTER_SALE_ID, WAYBILL_ID, "YD"));
  }

  @Test
  public void shouldKeepReasonsSeparatedByAfterSaleScenario() throws WxErrorException {
    response = "{\"errcode\":0,\"refund_not_ship_reason_list\":" + reason("111")
      + ",\"refund_not_receive_reason_list\":" + reason("222") + ",\"refund_receive_reason_list\":" + reason("333")
      + ",\"refund_return_reason_list\":" + reason("444") + ",\"exchange_reason_list\":" + reason("555")
      + ",\"reship_reason_list\":" + reason("666") + "}";

    AfterSaleReasonsByOrderResponse result = service.getAfterSaleService().getAfterSaleReasonsByOrder("100", "200");

    verifyPost(BASE + "reason/getbyorder", "{\"order_id\":\"100\",\"sku_id\":\"200\"}");
    assertEquals(result.getRefundNotShipReasonList().get(0).getReason(), "111");
    assertEquals(result.getRefundNotReceiveReasonList().get(0).getReason(), "222");
    assertEquals(result.getRefundReceiveReasonList().get(0).getReason(), "333");
    assertEquals(result.getRefundReturnReasonList().get(0).getReason(), "444");
    assertEquals(result.getExchangeReasonList().get(0).getReason(), "555");
    assertEquals(result.getReshipReasonList().get(0).getReason(), "666");
    assertEquals(result.getReshipReasonList().get(0).getReasonText(), "测试原因");

    response = "{\"errcode\":0,\"reship_reason_list\":[]}";
    assertTrue(service.getAfterSaleService().getAfterSaleReasonsByOrder("100", "200").getReshipReasonList().isEmpty());
  }

  private static String reason(String id) {
    return "[{\"reason\":\"" + id + "\",\"reason_text\":\"测试原因\"}]";
  }
}
