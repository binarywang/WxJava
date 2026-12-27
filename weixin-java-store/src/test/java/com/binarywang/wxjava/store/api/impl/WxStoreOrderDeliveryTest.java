package com.binarywang.wxjava.store.api.impl;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import com.binarywang.wxjava.store.bean.base.TimeRange;
import com.binarywang.wxjava.store.bean.order.BlindBoxItemSetParam;
import com.binarywang.wxjava.store.bean.order.BlindBoxItemSetResponse;
import com.binarywang.wxjava.store.bean.order.DeliveryNegotiationResultResponse;
import com.binarywang.wxjava.store.bean.order.DeliveryNegotiationSubmitParam;
import com.binarywang.wxjava.store.bean.order.UserBookingListParam;
import com.binarywang.wxjava.store.bean.order.UserBookingListResponse;
import java.util.Collections;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

public class WxStoreOrderDeliveryTest extends WxStoreJsonRequestTestSupport {
  private static final long ORDER_ID = 3737438676770773504L;
  private static final String BASE = "/channels/ec/order/";

  @Test
  public void shouldSubmitDeliveryNegotiationWithStringOrderId() throws WxErrorException {
    DeliveryNegotiationSubmitParam param = new DeliveryNegotiationSubmitParam();
    param.setOrderId(Long.toString(ORDER_ID));
    param.setPredictDeliveryTime(1777046400L);
    param.setReason(1);
    param.setRemark("offline-remark");

    assertTrue(service.getOrderService().submitDeliveryNegotiation(param).isSuccess());

    verifyPost(BASE + "deliverynegotiation/submit", "{\"order_id\":\"" + ORDER_ID + "\","
      + "\"predict_delivery_time\":1777046400,\"reason\":1,\"remark\":\"offline-remark\"}");
  }

  @Test
  public void shouldQueryDeliveryNegotiationsWithExactNumericOrderIds() throws WxErrorException {
    response = "{\"errcode\":0,\"negotiation_list\":[{\"order_id\":\"" + ORDER_ID + "\","
      + "\"original_delivery_time\":1777016294,\"predict_delivery_time\":1777046400,\"state\":2,"
      + "\"reason\":2,\"remark\":\"offline-remark\",\"deadline\":1776940902,"
      + "\"create_time\":1776940602,\"update_time\":1776940742}]}";

    DeliveryNegotiationResultResponse.Negotiation result = service.getOrderService()
      .getDeliveryNegotiationResults(Collections.singletonList(ORDER_ID)).getNegotiationList().get(0);

    verifyPost(BASE + "deliverynegotiation/result/get", "{\"order_id_list\":[" + ORDER_ID + "]}");
    assertEquals(result.getOrderId(), Long.toString(ORDER_ID));
    assertEquals(result.getOriginalDeliveryTime(), Long.valueOf(1777016294L));
    assertEquals(result.getPredictDeliveryTime(), Long.valueOf(1777046400L));
    assertEquals(result.getState(), Integer.valueOf(2));
    assertEquals(result.getReason(), Integer.valueOf(2));
    assertEquals(result.getRemark(), "offline-remark");
    assertEquals(result.getDeadline(), Long.valueOf(1776940902L));
    assertEquals(result.getCreateTime(), Long.valueOf(1776940602L));
    assertEquals(result.getUpdateTime(), Long.valueOf(1776940742L));
  }

  @Test
  public void shouldListBookingsUsingBothTimeRangesAndPageInfo() throws WxErrorException {
    response = "{\"errcode\":0,\"record_list\":[{\"order_id\":" + ORDER_ID
      + ",\"booking_type\":1,\"booking_predict_time\":\"1785314457\",\"original_delivery_time\":1782893702,"
      + "\"order_create_time\":1782807296,\"create_time\":1782807367,\"update_time\":1782807368}],"
      + "\"next_page\":{\"offset\":10,\"limit\":20,\"next_key\":\"offline-next\"},\"total\":42}";
    UserBookingListParam.Page page = new UserBookingListParam.Page();
    page.setOffset(0L);
    page.setLimit(20);
    page.setNextKey("offline-current");
    UserBookingListParam param = new UserBookingListParam();
    param.setOrderIdList(Collections.singletonList(ORDER_ID));
    param.setBookingType(1);
    param.setTimeRangeOrderCreate(range(1783064890L, 1783064891L));
    param.setTimeRangeBookingPredict(range(1783180800L, 1783756090L));
    param.setPageInfo(page);

    UserBookingListResponse result = service.getOrderService().listUserBookingDeliveries(param);

    verifyPost(BASE + "userbooking/list", "{\"order_id_list\":[" + ORDER_ID + "],\"booking_type\":1,"
      + "\"time_range_order_create\":{\"start_time\":1783064890,\"end_time\":1783064891},"
      + "\"time_range_booking_predict\":{\"start_time\":1783180800,\"end_time\":1783756090},"
      + "\"page_info\":{\"offset\":0,\"limit\":20,\"next_key\":\"offline-current\"}}");
    assertEquals(result.getTotal(), Long.valueOf(42));
    assertEquals(result.getNextPage().getNextKey(), "offline-next");
    assertEquals(result.getRecordList().get(0).getOrderId(), Long.toString(ORDER_ID));
    assertEquals(result.getRecordList().get(0).getBookingPredictTime(), Long.valueOf(1785314457L));
    assertEquals(result.getRecordList().get(0).getOriginalDeliveryTime(), Long.valueOf(1782893702L));
    assertEquals(result.getRecordList().get(0).getOrderCreateTime(), Long.valueOf(1782807296L));
    assertEquals(result.getRecordList().get(0).getCreateTime(), Long.valueOf(1782807367L));
    assertEquals(result.getRecordList().get(0).getUpdateTime(), Long.valueOf(1782807368L));
  }

  @Test
  public void shouldSetBlindBoxItemsAndKeepIndividualFailures() throws WxErrorException {
    String failed = "{\"product_id\":\"22\",\"sku_id\":\"33\",\"item_unique_id\":\"order_001\","
      + "\"errcode\":6060506,\"errmsg\":\"invalid blind box item\"}";
    response = "{\"errcode\":0,\"fail_item_list\":[" + failed + "]}";
    BlindBoxItemSetParam.Item item = new BlindBoxItemSetParam.Item();
    item.setProductId("22");
    item.setSkuId("33");
    item.setItemUniqueId("order_001");
    item.setBlindBoxItemId("44");
    BlindBoxItemSetParam param = new BlindBoxItemSetParam();
    param.setOrderId(Long.toString(ORDER_ID));
    param.setItemList(Collections.singletonList(item));

    BlindBoxItemSetResponse result = service.getOrderService().setBlindBoxItems(param);

    verifyPost(BASE + "blindboxitem/set", "{\"order_id\":\"" + ORDER_ID + "\",\"item_list\":["
      + "{\"product_id\":\"22\",\"sku_id\":\"33\",\"item_unique_id\":\"order_001\",\"blind_box_item_id\":\"44\"}]}");
    BlindBoxItemSetResponse.FailedItem failure = result.getFailItemList().get(0);
    assertEquals(failure.getItemUniqueId(), "order_001");
    assertEquals(failure.getErrCode(), 6060506);
    assertEquals(failure.getErrMsg(), "invalid blind box item");

    response = "{\"errcode\":0,\"fail_item_list\":" + failed + "}";
    assertEquals(service.getOrderService().setBlindBoxItems(param).getFailItemList().get(0).getErrCode(), 6060506);
  }

  private static TimeRange range(long start, long end) {
    TimeRange range = new TimeRange();
    range.setStartTime(start);
    range.setEndTime(end);
    return range;
  }
}
