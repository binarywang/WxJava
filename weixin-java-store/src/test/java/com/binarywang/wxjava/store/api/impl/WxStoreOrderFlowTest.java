package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.api.WxStoreFundService;
import com.binarywang.wxjava.store.bean.fund.OrderFlowListParam;
import com.binarywang.wxjava.store.bean.fund.OrderFlowListResponse;
import com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.HttpClientType;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import org.testng.Assert;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 微信小店查询订单流水列表接口单元测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxStoreOrderFlowTest extends WxStoreJsonRequestTestSupport {

  @Test
  public void testListOrderFlowSuccessAndSerialization() throws Exception {
    String responseJson = "{"
      + "\"errcode\":0,"
      + "\"errmsg\":\"ok\","
      + "\"total_count\":1,"
      + "\"page_ctx\":\"next_ctx_token\","
      + "\"data_list\":[{"
      + "\"order_id\":\"37000000000000000001\","
      + "\"order_state\":30,"
      + "\"order_settle_state\":1,"
      + "\"order_create_time\":1762854411,"
      + "\"order_paid_time\":1762854428,"
      + "\"order_pay_method\":1,"
      + "\"order_type\":0,"
      + "\"mch_received_amount\":299700,"
      + "\"expense_amount\":5994,"
      + "\"mch_settle_amount\":293706,"
      + "\"mch_settle_time\":1762940828,"
      + "\"product_list\":[{"
      + "\"product_id\":1647017194,"
      + "\"sale_price\":299700,"
      + "\"count\":1,"
      + "\"product_name\":\"测试商品\","
      + "\"is_gift\":false,"
      + "\"param_list\":[{\"key\":\"颜色\",\"value\":\"红色\"}]"
      + "}],"
      + "\"product_total_amount\":299700,"
      + "\"freight_amount\":0,"
      + "\"change_down_price\":0,"
      + "\"mch_discount_amount\":0,"
      + "\"score_discount_amount\":0,"
      + "\"buyer_paid_amount\":299700,"
      + "\"promoter_discount_amount\":0,"
      + "\"platform_discount_amount\":0,"
      + "\"national_subsidy_discount_amount\":0,"
      + "\"freight_make_up_amount\":0,"
      + "\"cross_shop_discount_amount\":0,"
      + "\"buyer_refund_amount\":0,"
      + "\"platform_discount_refund_amount\":0,"
      + "\"promoter_discount_refund_amount\":0,"
      + "\"original_platform_commission_amount\":5994,"
      + "\"platform_commission_amount\":5994,"
      + "\"freight_insurance_subsidy_amount\":100,"
      + "\"supplier_commission_amount\":200,"
      + "\"supplier_commission_settle_state\":2,"
      + "\"promoter_commission_amount\":300,"
      + "\"promoter_commission_settle_state\":2,"
      + "\"freight_insurance_amount\":50,"
      + "\"freight_insurance_settle_state\":2,"
      + "\"freight_insurance_make_up_amount\":10,"
      + "\"freight_insurance_make_up_order_id_list\":[\"37000000000000000002\"],"
      + "\"platform_commission_settle_time\":1762940828,"
      + "\"promoter_commission_settle_time\":0,"
      + "\"supplier_commission_settle_time\":0,"
      + "\"freight_insurance_settle_time\":0,"
      + "\"freight_insurance_make_up_settle_time\":0,"
      + "\"pre_freight_refund_amount\":0,"
      + "\"post_settlement_expense\":{"
      + "\"buyer_refund_amount\":100,"
      + "\"platform_discount_refund_amount\":20,"
      + "\"promoter_refund_amount\":10,"
      + "\"freight_insurance_make_up_amount\":5,"
      + "\"freight_insurance_make_up_settle_state\":60,"
      + "\"freight_insurance_make_up_order_id\":37000000000000000003"
      + "},"
      + "\"refund_before_settlement\":0,"
      + "\"other_expense_amount\":0,"
      + "\"platform_commission_settle_state\":1,"
      + "\"freight_insurance_make_up_settle_state\":2,"
      + "\"intra_city_shop_id\":888,"
      + "\"supplier_platform_commission\":{"
      + "\"settle_amount\":1500,"
      + "\"settle_time\":1762940900,"
      + "\"settle_state\":60"
      + "},"
      + "\"first_mch_settle_time\":1762940800,"
      + "\"platform_discount_transfer_state\":0"
      + "}]"
      + "}";
    this.response = responseJson;

    OrderFlowListParam param = new OrderFlowListParam();
    param.setOrderSettleState(1);
    param.setOrderState(30);
    param.setOrderPayMethod(0);
    param.setOrderId("37000000000000000001");
    OrderFlowListParam.PaginationInfo page = new OrderFlowListParam.PaginationInfo();
    page.setLimit(20);
    page.setOffset(0);
    page.setUsePageCtx(true);
    page.setPageCtx("prev_ctx");
    param.setPaginationInfo(page);
    OrderFlowListParam.TimeRange timeRange = new OrderFlowListParam.TimeRange();
    timeRange.setBegin(1761926400L);
    timeRange.setEnd(1762876799L);
    param.setOrderCreateTimeRange(timeRange);

    OrderFlowListResponse response = this.service.getFundService().listOrderFlow(param);
    Assert.assertNotNull(response);
    Assert.assertTrue(response.isSuccess());
    Assert.assertEquals(response.getTotalCount(), Long.valueOf(1L));
    Assert.assertEquals(response.getPageCtx(), "next_ctx_token");
    Assert.assertEquals(response.getDataList().size(), 1);

    OrderFlowListResponse.OrderFlowItem item = response.getDataList().get(0);
    Assert.assertEquals(item.getOrderId(), "37000000000000000001");
    Assert.assertEquals(item.getMchSettleAmount(), Long.valueOf(293706L));
    Assert.assertEquals(item.getFirstMchSettleTime(), Long.valueOf(1762940800L));
    Assert.assertEquals(item.getPlatformDiscountTransferState(), Integer.valueOf(0));
    Assert.assertEquals(item.getIntraCityShopId(), Long.valueOf(888L));
    Assert.assertEquals(item.getProductList().get(0).getParamList().get(0).getKey(), "颜色");
    Assert.assertEquals(item.getPostSettlementExpense().getFreightInsuranceMakeUpOrderId(), "37000000000000000003");
    Assert.assertEquals(item.getSupplierPlatformCommission().getSettleAmount(), Long.valueOf(1500L));
    Assert.assertEquals(item.getFreightInsuranceMakeUpOrderIdList().get(0), "37000000000000000002");

    verifyPost("/channels/ec/funds/listorderflow",
      "{\"order_settle_state\":1,\"order_state\":30,\"order_pay_method\":0,\"order_id\":\"37000000000000000001\","
        + "\"pagination_info\":{\"limit\":20,\"offset\":0,\"use_page_ctx\":true,\"page_ctx\":\"prev_ctx\"},"
        + "\"order_create_time_range\":{\"begin\":1761926400,\"end\":1762876799}}");
  }

  @Test
  public void testSensitiveToStringRedaction() {
    OrderFlowListParam param = new OrderFlowListParam();
    param.setOrderId("37000000000000009999");
    OrderFlowListParam.PaginationInfo page = new OrderFlowListParam.PaginationInfo();
    page.setPageCtx("secret_ctx_123");
    param.setPaginationInfo(page);
    Assert.assertFalse(param.toString().contains("37000000000000009999"));
    Assert.assertFalse(page.toString().contains("secret_ctx_123"));

    OrderFlowListResponse response = new OrderFlowListResponse();
    response.setPageCtx("secret_next_ctx");
    OrderFlowListResponse.OrderFlowItem item = new OrderFlowListResponse.OrderFlowItem();
    item.setOrderId("37000000000000008888");
    item.setMchSettleAmount(987654L);
    Assert.assertFalse(response.toString().contains("secret_next_ctx"));
    Assert.assertFalse(item.toString().contains("37000000000000008888"));
    Assert.assertFalse(item.toString().contains("987654"));
  }

  @Test
  public void testParameterValidation() {
    WxStoreFundService fundService = this.service.getFundService();

    Assert.assertThrows(IllegalArgumentException.class, () -> fundService.listOrderFlow(null));

    OrderFlowListParam missingSettleState = new OrderFlowListParam();
    Assert.assertThrows(IllegalArgumentException.class, () -> fundService.listOrderFlow(missingSettleState));

    OrderFlowListParam invalidLimit = new OrderFlowListParam();
    invalidLimit.setOrderSettleState(0);
    OrderFlowListParam.PaginationInfo pageOver = new OrderFlowListParam.PaginationInfo();
    pageOver.setLimit(101);
    invalidLimit.setPaginationInfo(pageOver);
    Assert.assertThrows(IllegalArgumentException.class, () -> fundService.listOrderFlow(invalidLimit));

    OrderFlowListParam negativeOffset = new OrderFlowListParam();
    negativeOffset.setOrderSettleState(0);
    OrderFlowListParam.PaginationInfo pageOffset = new OrderFlowListParam.PaginationInfo();
    pageOffset.setLimit(10);
    pageOffset.setOffset(-1);
    negativeOffset.setPaginationInfo(pageOffset);
    Assert.assertThrows(IllegalArgumentException.class, () -> fundService.listOrderFlow(negativeOffset));

    OrderFlowListParam invalidTimeRange = new OrderFlowListParam();
    invalidTimeRange.setOrderSettleState(0);
    OrderFlowListParam.TimeRange range = new OrderFlowListParam.TimeRange();
    range.setBegin(200L);
    range.setEnd(100L);
    invalidTimeRange.setOrderCreateTimeRange(range);
    Assert.assertThrows(IllegalArgumentException.class, () -> fundService.listOrderFlow(invalidTimeRange));
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testExceptionSanitization() throws Exception {
    BaseWxStoreServiceImpl<?, ?> mockService = mock(BaseWxStoreServiceImpl.class);
    when(mockService.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(mockService.executeWithoutLog(any(RequestExecutor.class),
      eq(WxStoreApiUrlConstants.Fund.LIST_ORDER_FLOW_URL), any(String.class)))
      .thenThrow(new WxErrorException(WxError.builder()
        .errorCode(40001)
        .errorMsg("fail access_token=secret-tok&order_id=370000")
        .build()));

    WxStoreFundServiceImpl impl = new WxStoreFundServiceImpl(mockService);
    OrderFlowListParam param = new OrderFlowListParam();
    param.setOrderSettleState(1);

    try {
      impl.listOrderFlow(param);
      Assert.fail("预期抛出WxErrorException");
    } catch (WxErrorException ex) {
      Assert.assertFalse(ex.getMessage().contains("secret-tok"));
    }

    when(mockService.executeWithoutLog(any(RequestExecutor.class),
      eq(WxStoreApiUrlConstants.Fund.LIST_ORDER_FLOW_URL), any(String.class)))
      .thenThrow(new RuntimeException("http://api.weixin.qq.com?access_token=secret-rt"));

    try {
      impl.listOrderFlow(param);
      Assert.fail("预期抛出RuntimeException");
    } catch (RuntimeException ex) {
      Assert.assertFalse(ex.getMessage().contains("secret-rt"));
    }
  }
}
