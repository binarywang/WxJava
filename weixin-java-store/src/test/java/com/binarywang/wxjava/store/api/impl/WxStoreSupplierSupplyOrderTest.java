package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.api.WxStoreSupplierService;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.supplier.InviteSupplierRequest;
import com.binarywang.wxjava.store.bean.supplier.SupplyOrderDetailResponse;
import com.binarywang.wxjava.store.bean.supplier.SupplyOrderListRequest;
import com.binarywang.wxjava.store.bean.supplier.SupplyOrderListResponse;
import com.binarywang.wxjava.store.bean.supplier.SupplyOrderSearchRequest;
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
 * 微信小店代发供货商及供货单扩展接口单元测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxStoreSupplierSupplyOrderTest extends WxStoreJsonRequestTestSupport {

  @Test
  public void testInviteSupplierSuccess() throws Exception {
    response = SUCCESS;
    InviteSupplierRequest req = new InviteSupplierRequest();
    req.setSupplierAppid("wx88888888supplier");
    req.setServiceId(123456L);
    req.setRemark("服务商代发邀请");

    WxStoreBaseResponse res = service.getSupplierService().inviteSupplier(req);
    Assert.assertTrue(res.isSuccess());
    verifyPost("/channels/ec/supplier/relation/invite_supplier",
      "{\"supplier_appid\":\"wx88888888supplier\",\"service_id\":123456,\"remark\":\"服务商代发邀请\"}");
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testInviteSupplierValidationToStringAndSanitize() throws Exception {
    InviteSupplierRequest req = new InviteSupplierRequest();
    req.setSupplierAppid("wx_secret_supplier");
    req.setRemark("secret_remark_value");
    Assert.assertFalse(req.toString().contains("wx_secret_supplier"));
    Assert.assertFalse(req.toString().contains("secret_remark_value"));

    WxStoreSupplierService supplierService = service.getSupplierService();
    Assert.assertThrows(IllegalArgumentException.class, () -> supplierService.inviteSupplier(null));

    InviteSupplierRequest blankAppid = new InviteSupplierRequest();
    blankAppid.setSupplierAppid(" ");
    Assert.assertThrows(IllegalArgumentException.class, () -> supplierService.inviteSupplier(blankAppid));

    InviteSupplierRequest invalidServiceId = new InviteSupplierRequest();
    invalidServiceId.setSupplierAppid("wx888");
    invalidServiceId.setServiceId(0L);
    Assert.assertThrows(IllegalArgumentException.class, () -> supplierService.inviteSupplier(invalidServiceId));

    BaseWxStoreServiceImpl<?, ?> mockService = mock(BaseWxStoreServiceImpl.class);
    when(mockService.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(mockService.postSensitive(any(String.class), any(String.class), any(Class.class))).thenCallRealMethod();
    when(mockService.executeWithoutLog(any(RequestExecutor.class),
      eq(WxStoreApiUrlConstants.Supplier.INVITE_SUPPLIER_URL), any(String.class)))
      .thenThrow(new WxErrorException(WxError.builder()
        .errorCode(40001)
        .errorMsg("fail access_token=secret-invite-token")
        .build()));

    WxStoreSupplierServiceImpl impl = new WxStoreSupplierServiceImpl(mockService);
    try {
      impl.inviteSupplier(req);
      Assert.fail("预期抛出WxErrorException");
    } catch (WxErrorException ex) {
      Assert.assertFalse(ex.getMessage().contains("secret-invite-token"));
    }
  }

  @Test
  public void testListSupplyOrderSuccessAndValidation() throws Exception {
    response = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\","
      + "\"supply_order_id_list\":[\"SO10001\",\"SO10002\"],"
      + "\"next_page\":{\"offset\":2,\"limit\":2,\"next_key\":\"nk_2\"},"
      + "\"total\":10,\"has_more\":true"
      + "}";

    SupplyOrderListRequest req = new SupplyOrderListRequest();
    SupplyOrderListRequest.TimeRange range = new SupplyOrderListRequest.TimeRange();
    range.setStartTime(1700000000L);
    range.setEndTime(1700086400L);
    req.setCreateTimeRange(range);
    req.setStatus(100);
    req.setSupplierAppid("wxsupplier1");
    SupplyOrderListRequest.PageInfo page = new SupplyOrderListRequest.PageInfo();
    page.setOffset(0);
    page.setLimit(2);
    req.setPageInfo(page);

    SupplyOrderListResponse res = service.getSupplierService().listSupplyOrder(req);
    Assert.assertTrue(res.isSuccess());
    Assert.assertEquals(res.getSupplyOrderIdList(), java.util.Arrays.asList("SO10001", "SO10002"));
    Assert.assertEquals(res.getTotal(), Long.valueOf(10L));
    Assert.assertEquals(res.getHasMore(), Boolean.TRUE);
    Assert.assertEquals(res.getNextPage().getNextKey(), "nk_2");
    Assert.assertFalse(req.toString().contains("wxsupplier1"));
    Assert.assertFalse(res.toString().contains("SO10001"));

    verifyPost("/channels/ec/order/supplyorder/list",
      "{\"create_time_range\":{\"start_time\":1700000000,\"end_time\":1700086400},"
        + "\"status\":100,\"supplier_appid\":\"wxsupplier1\",\"page_info\":{\"offset\":0,\"limit\":2}}");

    WxStoreSupplierService supplierService = service.getSupplierService();
    Assert.assertThrows(IllegalArgumentException.class, () -> supplierService.listSupplyOrder(null));
    SupplyOrderListRequest missingRange = new SupplyOrderListRequest();
    Assert.assertThrows(IllegalArgumentException.class, () -> supplierService.listSupplyOrder(missingRange));

    SupplyOrderListRequest over7Days = new SupplyOrderListRequest();
    SupplyOrderListRequest.TimeRange badRange = new SupplyOrderListRequest.TimeRange();
    badRange.setStartTime(1000L);
    badRange.setEndTime(1000L + 8L * 24 * 3600);
    over7Days.setCreateTimeRange(badRange);
    Assert.assertThrows(IllegalArgumentException.class, () -> supplierService.listSupplyOrder(over7Days));
  }

  @Test
  public void testGetSupplyOrderSuccessToStringAndValidation() throws Exception {
    response = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\","
      + "\"supply_order\":{"
      + "\"supply_order_id\":\"SO20001\","
      + "\"create_time\":1700000001,\"update_time\":1700000100,"
      + "\"status\":200,\"supplier_appid\":\"wxsup\",\"supplier_name\":\"供货商A\","
      + "\"order_id\":\"37000001\","
      + "\"supply_order_detail\":{"
      + "\"freight\":600,"
      + "\"price_info\":[{\"total_price\":12600}],"
      + "\"product_infos\":[{\"product_id\":\"101\",\"sku_id\":\"201\",\"sale_price\":6000,\"sku_cnt\":2,"
      + "\"title\":\"商品T\",\"supply_order_product_info\":{\"supply_price\":4500,\"delivery_status\":20},"
      + "\"logistics_service\":{\"quality_express\":1}}],"
      + "\"delivery_info\":{\"address_info\":{\"user_name\":\"张三\",\"tel_number\":\"13800001111\","
      + "\"detail_info\":\"秘境路100号\"}},"
      + "\"greeting_card_info\":{\"giver_name\":\"A\",\"receiver_name\":\"B\",\"greeting_message\":\"祝好\"}"
      + "}}}";

    SupplyOrderDetailResponse res = service.getSupplierService().getSupplyOrder("SO20001");
    verifyPost("/channels/ec/order/supplyorder/get", "{\"supply_order_id\":\"SO20001\"}");
    Assert.assertTrue(res.isSuccess());
    Assert.assertEquals(res.getSupplyOrder().getSupplyOrderId(), "SO20001");
    Assert.assertEquals(res.getSupplyOrder().getSupplyOrderDetail().getFreight(), Long.valueOf(600L));
    Assert.assertEquals(res.getSupplyOrder().getSupplyOrderDetail().getPriceInfo().get(0).getTotalPrice(),
      Long.valueOf(12600L));
    Assert.assertEquals(res.getSupplyOrder().getSupplyOrderDetail().getProductInfos().get(0)
      .getSupplyOrderProductInfo().getSupplyPrice(), Long.valueOf(4500L));
    Assert.assertEquals(res.getSupplyOrder().getSupplyOrderDetail().getProductInfos().get(0)
      .getLogisticsService().getQualityExpress(), Integer.valueOf(1));
    Assert.assertEquals(res.getSupplyOrder().getSupplyOrderDetail().getDeliveryInfo()
      .getAddressInfo().getTelNumber(), "13800001111");

    Assert.assertFalse(res.toString().contains("13800001111"));
    Assert.assertFalse(res.getSupplyOrder().getSupplyOrderDetail().getDeliveryInfo()
      .getAddressInfo().toString().contains("13800001111"));
    Assert.assertFalse(res.getSupplyOrder().getSupplyOrderDetail().getGreetingCardInfo()
      .toString().contains("祝好"));

    Assert.assertThrows(IllegalArgumentException.class, () -> service.getSupplierService().getSupplyOrder(null));
    Assert.assertThrows(IllegalArgumentException.class, () -> service.getSupplierService().getSupplyOrder(" "));
  }

  @Test
  public void testSearchSupplyOrderSuccessToStringAndValidation() throws Exception {
    response = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\","
      + "\"supply_order_id_list\":[\"SO30001\"],"
      + "\"next_page\":{\"offset\":0,\"limit\":10,\"next_key\":\"\"},"
      + "\"total\":1,\"has_more\":false"
      + "}";

    SupplyOrderSearchRequest req = new SupplyOrderSearchRequest();
    SupplyOrderSearchRequest.SearchCondition cond = new SupplyOrderSearchRequest.SearchCondition();
    cond.setWaybillId("SF123456");
    cond.setUserName("敏感收件人");
    cond.setTelLast4("8899");
    req.setSearchCondition(cond);
    SupplyOrderListRequest.PageInfo page = new SupplyOrderListRequest.PageInfo();
    page.setOffset(0);
    page.setLimit(10);
    req.setPageInfo(page);

    SupplyOrderListResponse res = service.getSupplierService().searchSupplyOrder(req);
    Assert.assertTrue(res.isSuccess());
    Assert.assertEquals(res.getSupplyOrderIdList(), java.util.Collections.singletonList("SO30001"));
    Assert.assertFalse(req.toString().contains("敏感收件人"));
    Assert.assertFalse(cond.toString().contains("8899"));

    verifyPost("/channels/ec/order/supplyorder/search",
      "{\"search_condition\":{\"waybill_id\":\"SF123456\",\"tel_last4\":\"8899\",\"user_name\":\"敏感收件人\"},"
        + "\"page_info\":{\"offset\":0,\"limit\":10}}");

    WxStoreSupplierService supplierService = service.getSupplierService();
    Assert.assertThrows(IllegalArgumentException.class, () -> supplierService.searchSupplyOrder(null));

    SupplyOrderSearchRequest emptyCond = new SupplyOrderSearchRequest();
    emptyCond.setSearchCondition(new SupplyOrderSearchRequest.SearchCondition());
    emptyCond.setPageInfo(page);
    Assert.assertThrows(IllegalArgumentException.class, () -> supplierService.searchSupplyOrder(emptyCond));

    SupplyOrderSearchRequest missingOffset = new SupplyOrderSearchRequest();
    missingOffset.setSearchCondition(cond);
    SupplyOrderListRequest.PageInfo noOffsetPage = new SupplyOrderListRequest.PageInfo();
    noOffsetPage.setLimit(10);
    missingOffset.setPageInfo(noOffsetPage);
    Assert.assertThrows(IllegalArgumentException.class, () -> supplierService.searchSupplyOrder(missingOffset));
  }
}
