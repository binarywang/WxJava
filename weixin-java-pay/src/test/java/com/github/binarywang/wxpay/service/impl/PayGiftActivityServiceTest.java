package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.paygift.*;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.PayGiftActivityService;
import java.util.Arrays;
import java.util.Collections;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class PayGiftActivityServiceTest {
  private MarketingApiTestClient client;
  private PayGiftActivityService service;

  @BeforeMethod
  public void setUp() {
    client = new MarketingApiTestClient();
    service = client.getPayGiftActivityService();
  }

  @Test
  public void exposesServiceOnV3Clients() {
    assertSame(client.getPayGiftActivityService(), service);
    assertNotNull(new WxPayServiceHttpComponentsImpl().getPayGiftActivityService());
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void rejectsUnsupportedClient() {
    new WxPayServiceJoddHttpImpl().getPayGiftActivityService();
  }

  @Test
  public void readsActivityDetailsAndNestedRules() throws Exception {
    client.expect("GET", "/v3/marketing/paygiftactivity/activities/01%2F2",
      "{\"activity_id\":\"01/2\",\"activity_base_info\":{\"activity_name\":\"回馈\","
        + "\"available_periods\":{\"available_time\":[{\"begin_time\":\"2025-01-01T08:00:00+08:00\"}],"
        + "\"available_day_time\":[{\"begin_day_time\":\"080000\",\"end_day_time\":\"180000\"}]}},"
        + "\"award_send_rule\":{\"full_send_rule\":{\"transaction_amount_minimum\":100,"
        + "\"award_list\":[{\"stock_id\":\"003\"}],\"merchant_id_list\":[\"004\"]}},"
        + "\"advanced_setting\":{\"payment_mode\":{\"payment_scene_list\":[\"APP_SCENE\"]},"
        + "\"payment_method_information\":{\"bank_abbreviation\":\"TEST\"},\"goods_tags\":[\"tag\"]},"
        + "\"pause_time\":\"2025-01-02T08:00:00+08:00\",\"recovery_time\":\"2025-01-03T08:00:00+08:00\"}");
    PayGiftActivity result = service.get("01/2");
    assertEquals(result.getActivityId(), "01/2");
    PayGiftBaseInfo.AvailablePeriods periods = result.getActivityBaseInfo().getAvailablePeriods();
    assertEquals(periods.getAvailableTime().get(0).getBeginTime(), "2025-01-01T08:00:00+08:00");
    assertEquals(periods.getAvailableDayTime().get(0).getBeginDayTime(), "080000");
    PayGiftAwardRule.FullSendRule rule = result.getAwardSendRule().getFullSendRule();
    assertEquals(rule.getTransactionAmountMinimum().longValue(), 100L);
    assertEquals(rule.getAwardList().get(0).getStockId(), "003");
    assertEquals(rule.getMerchantIdList().get(0), "004");
    PayGiftAdvancedSetting advanced = result.getAdvancedSetting();
    assertEquals(advanced.getGoodsTags().get(0), "tag");
    assertEquals(advanced.getPaymentMethodInformation().getBankAbbreviation(), "TEST");
    assertEquals(advanced.getPaymentMode().getPaymentSceneList().get(0), "APP_SCENE");
    assertEquals(result.getRecoveryTime(), "2025-01-03T08:00:00+08:00");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsEmptyActivityId() throws Exception {
    service.get(" ");
  }

  @Test
  public void readsMerchantWithOptionalPagination() throws Exception {
    String path = "/v3/marketing/paygiftactivity/activities/01/merchants";
    client.expect("GET", path, "{\"activity_id\":\"01\",\"total_count\":0}");
    assertEquals(service.listMerchants("01", null, null).getTotalCount().longValue(), 0L);
    client.expect("GET", path + "?offset=1&limit=20",
      "{\"activity_id\":\"01\",\"data\":[{\"mchid\":\"002\",\"merchant_name\":\"商户\","
        + "\"create_time\":\"2025-01-01T00:00:00Z\"}],\"total_count\":1,\"offset\":1,\"limit\":20}");
    PayGiftMerchantPage result = service.listMerchants("01", 1, 20);
    assertEquals(result.getActivityId(), "01");
    assertEquals(result.getData().get(0).getMchid(), "002");
    assertEquals(result.getData().get(0).getCreateTime(), "2025-01-01T00:00:00Z");
    assertEquals(result.getLimit().intValue(), 20);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsInvalidMerchantPage() throws Exception {
    service.listMerchants("01", -1, null);
  }

  @Test
  public void readsGoodsWithOptionalPagination() throws Exception {
    String path = "/v3/marketing/paygiftactivity/activities/01/goods";
    client.expect("GET", path, "{\"activity_id\":\"01\",\"total_count\":0}");
    assertEquals(service.listGoods("01", null, null).getTotalCount().longValue(), 0L);
    client.expect("GET", path + "?offset=1&limit=20",
      "{\"activity_id\":\"01\",\"data\":[{\"goods_id\":\"002\","
        + "\"create_time\":\"2025-01-01T00:00:00Z\"}],\"total_count\":1,\"offset\":1,\"limit\":20}");
    PayGiftGoodsPage result = service.listGoods("01", 1, 20);
    assertEquals(result.getActivityId(), "01");
    assertEquals(result.getData().get(0).getGoodsId(), "002");
    assertEquals(result.getData().get(0).getCreateTime(), "2025-01-01T00:00:00Z");
    assertEquals(result.getLimit().intValue(), 20);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsInvalidGoodsPage() throws Exception {
    service.listGoods("01", null, 0);
  }

  @Test
  public void returnsActivityTerminationTime() throws Exception {
    client.expect("POST", "/v3/marketing/paygiftactivity/activities/01/terminate",
      "{\"activity_id\":\"01\",\"terminate_time\":\"2025-01-01T12:30:00+08:00\"}");
    PayGiftTermination result = service.terminate("01");
    assertNull(client.body);
    assertEquals(result.getActivityId(), "01");
    assertEquals(result.getTerminateTime(), "2025-01-01T12:30:00+08:00");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsRelativeActivityPath() throws Exception {
    service.terminate("..");
  }

  @Test
  public void preservesInvalidMerchantsAndReasons() throws Exception {
    client.expect("POST", "/v3/marketing/paygiftactivity/activities/01/merchants/add",
      "{\"activity_id\":\"01\",\"invalid_merchant_id_list\":[{\"mchid\":\"003\",\"invalid_reason\":\"未授权\"}],"
        + "\"add_time\":\"2025-01-01T00:00:00Z\"}");
    PayGiftMerchantAddResult result = service.addMerchants("01", Arrays.asList("002", "003"), "retry-1");
    assertEquals(client.body.toString(), "{\"merchant_id_list\":[\"002\",\"003\"],\"add_request_no\":\"retry-1\"}");
    assertEquals(result.getInvalidMerchantIdList().get(0).getMchid(), "003");
    assertEquals(result.getInvalidMerchantIdList().get(0).getInvalidReason(), "未授权");
    assertEquals(result.getAddTime(), "2025-01-01T00:00:00Z");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresNonEmptyMerchantList() throws Exception {
    service.addMerchants("01", Collections.<String>emptyList(), "retry-2");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsMissingMerchantInList() throws Exception {
    service.addMerchants("01", Arrays.asList("002", null), "retry-3");
  }

  @Test
  public void filtersActivitiesByEncodedNameStatusAndAwardType() throws Exception {
    PayGiftActivityQuery query = new PayGiftActivityQuery().setOffset(1).setLimit(20);
    String path = "/v3/marketing/paygiftactivity/activities?offset=1&limit=20";
    client.expect("GET", path, "{\"total_count\":0}");
    assertEquals(service.list(query).getTotalCount().longValue(), 0L);
    client.expect("GET", path + "&activity_name=%E7%A4%BC%2B%26&activity_status=ONGOING_ACT_STATUS&award_type=BUSIFAVOR",
      "{\"total_count\":1,\"offset\":1,\"limit\":20,\"data\":[{\"activity_id\":\"01\","
        + "\"activity_base_info\":{\"activity_name\":\"礼+&\"},\"activity_status\":\"ONGOING_ACT_STATUS\"}]}");
    PayGiftActivityPage result = service.list(query.setActivityName("礼+&").setActivityStatus("ONGOING_ACT_STATUS")
      .setAwardType("BUSIFAVOR"));
    PayGiftActivity activity = result.getData().get(0);
    assertEquals(activity.getActivityBaseInfo().getActivityName(), "礼+&");
    assertEquals(activity.getActivityStatus(), "ONGOING_ACT_STATUS");
    assertEquals(result.getOffset().intValue(), 1);
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresBothPageParameters() throws Exception {
    service.list(new PayGiftActivityQuery().setOffset(1));
  }

  @Test
  public void usesDeleteRequestNumber() throws Exception {
    client.expect("POST", "/v3/marketing/paygiftactivity/activities/01/merchants/delete",
      "{\"activity_id\":\"01\",\"delete_time\":\"2025-01-02T00:00:00Z\"}");
    PayGiftMerchantDeleteResult result = service.deleteMerchants("01", Collections.singletonList("002"), "retry-4");
    assertEquals(client.body.toString(), "{\"merchant_id_list\":[\"002\"],\"delete_request_no\":\"retry-4\"}");
    assertEquals(result.getActivityId(), "01");
    assertEquals(result.getDeleteTime(), "2025-01-02T00:00:00Z");
  }

  @Test(expectedExceptions = WxPayException.class)
  public void requiresDeleteRequestNo() throws Exception {
    service.deleteMerchants("01", Collections.singletonList("002"), " ");
  }
}
