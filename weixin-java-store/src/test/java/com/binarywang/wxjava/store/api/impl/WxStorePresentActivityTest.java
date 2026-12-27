package com.binarywang.wxjava.store.api.impl;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import com.binarywang.wxjava.store.bean.present.PresentActivityListParam;
import com.binarywang.wxjava.store.bean.present.PresentActivityListResponse;
import com.binarywang.wxjava.store.bean.present.PresentActivityResponse;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.SimplePostRequestExecutor;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.testng.annotations.Test;

public class WxStorePresentActivityTest {
  @Test
  public void shouldListActivitiesWithOffsetAndFilters() throws WxErrorException {
    RecordingService service = new RecordingService();
    service.response = "{\"errcode\":0,\"list\":[{\"shop_appid\":\"test-shop\",\"shop_nickname\":\"测试店铺\","
      + "\"activity_id\":\"111\",\"status\":2,\"type\":0}],\"total_num\":1}";
    PresentActivityListParam param = new PresentActivityListParam();
    param.setOffset(0);
    param.setLimit(100);
    param.setShopAppId("test-shop");
    param.setStatus(2);
    param.setType(0);

    PresentActivityListResponse result = service.getPresentService().listPresentActivities(param);

    assertEquals(service.uri, "https://api.weixin.qq.com/channels/ec/b2c/activity/list/promoter/get");
    assertEquals(GsonParser.parse(service.payload),
      GsonParser.parse("{\"offset\":0,\"limit\":100,\"shop_appid\":\"test-shop\",\"status\":2,\"type\":0}"));
    assertEquals(result.getTotalNum(), Long.valueOf(1));
    PresentActivityListResponse.ActivitySummary activity = result.getList().get(0);
    assertEquals(activity.getShopAppId(), "test-shop");
    assertEquals(activity.getShopNickname(), "测试店铺");
    assertEquals(activity.getActivityId(), "111");
    assertEquals(activity.getType(), Integer.valueOf(0));
  }

  @Test
  public void shouldGetActivityAndPreserveIdsAndStock() throws WxErrorException {
    RecordingService service = new RecordingService();
    service.response = "{\"errcode\":0,\"activity\":{\"activity_id\":111,\"status\":1,\"info\":{"
      + "\"basic_info\":{\"activity_start_time\":\"1745856000\",\"activity_end_time\":1746028800,"
      + "\"shop_info\":{\"nickname\":\"测试店铺\",\"appid\":\"test-shop\"}},"
      + "\"prize_info\":{\"present_order_id\":\"12345678901234567890\",\"product_info_list\":["
      + "{\"product_id\":\"12345678901234567891\",\"sku_id\":333,\"product_img_url\":\"https://example.org/gift.png\","
      + "\"product_name\":\"测试礼物\",\"sku_name\":\"标准\",\"price\":\"100\",\"stock_num\":\"10\","
      + "\"can_use_stock_num\":\"0\"}]}}}}";

    PresentActivityResponse.Activity result = service.getPresentService().getPresentActivity("test-shop", "111")
      .getActivity();

    assertEquals(service.uri, "https://api.weixin.qq.com/channels/ec/b2c/activity/info/promoter/get");
    assertEquals(service.payload, "{\"shop_appid\":\"test-shop\",\"activity_id\":\"111\"}");
    assertEquals(result.getActivityId(), "111");
    assertEquals(result.getStatus(), Integer.valueOf(1));
    assertEquals(result.getInfo().getBasicInfo().getActivityStartTime(), Long.valueOf(1745856000L));
    assertEquals(result.getInfo().getBasicInfo().getActivityEndTime(), Long.valueOf(1746028800L));
    assertEquals(result.getInfo().getBasicInfo().getShopInfo().getAppId(), "test-shop");
    PresentActivityResponse.PrizeInfo prize = result.getInfo().getPrizeInfo();
    assertEquals(prize.getPresentOrderId(), "12345678901234567890");
    PresentActivityResponse.ProductInfo product = prize.getProductInfoList().get(0);
    assertEquals(product.getProductId(), "12345678901234567891");
    assertEquals(product.getSkuId(), "333");
    assertEquals(product.getPrice(), Long.valueOf(100));
    assertEquals(product.getStockNum(), Long.valueOf(10));
    assertEquals(product.getCanUseStockNum(), Long.valueOf(0));
  }

  private static class RecordingService extends WxStoreServiceImpl {
    private String uri;
    private String payload;
    private String response;

    @Override
    @SuppressWarnings("unchecked")
    public <T, E> T executeWithoutLog(RequestExecutor<T, E> executor, String uri, E data) {
      assertTrue(executor instanceof SimplePostRequestExecutor);
      this.uri = uri;
      this.payload = (String) data;
      return (T) response;
    }
  }
}
