package com.binarywang.wxjava.store.api.impl;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;

import com.binarywang.wxjava.store.bean.league.product.*;
import java.math.BigDecimal;
import java.util.Collections;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.SimplePostRequestExecutor;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.testng.annotations.Test;

public class WxStoreLeagueProductTest {
  @Test
  public void shouldSendAgencyAndKeepIndividualProductFailures() throws WxErrorException {
    RecordingService service = new RecordingService();
    service.response = "{\"errcode\":0,\"result_info_list\":[{\"errcode\":0,\"errmsg\":\"ok\",\"product_id\":123},"
      + "{\"errcode\":10023103,\"errmsg\":\"product unavailable\",\"product_id\":124}]}";

    HeadSupplierBatchAddParam.Product product = new HeadSupplierBatchAddParam.Product();
    product.setProductId(123L);
    product.setRatio(BigDecimal.TEN);
    product.setServiceRatio(BigDecimal.valueOf(20));
    product.setCommissionType(1);
    HeadSupplierBatchAddParam param = new HeadSupplierBatchAddParam();
    param.setHeadSupplierAppId("test-agency");
    param.setBeginTime(1764518400L);
    param.setEndTime(1764604800L);
    param.setForever(false);
    param.setList(Collections.singletonList(product));

    HeadSupplierBatchAddResponse result = service.getLeagueProductService().batchAddHeadSupplierItems(param);

    service.verify("/channels/ec/league/item/headsupplier/batchadd", "{\"headsupplier_appid\":\"test-agency\","
      + "\"begin_time\":1764518400,\"end_time\":1764604800,\"is_forerver\":false,"
      + "\"list\":[{\"product_id\":123,\"ratio\":10,\"service_ratio\":20,\"commission_type\":1}]}");
    assertTrue(result.isSuccess());
    assertEquals(result.getResultInfoList().get(0).getProductId(), Long.valueOf(123L));
    assertTrue(result.getResultInfoList().get(0).isSuccess());
    assertEquals(result.getResultInfoList().get(1).getProductId(), Long.valueOf(124L));
    assertEquals(result.getResultInfoList().get(1).getErrCode(), 10023103);
    assertEquals(result.getResultInfoList().get(1).getErrMsg(), "product unavailable");
  }

  @Test
  public void shouldListPromotionPlansAndKeepNullableFields() throws WxErrorException {
    RecordingService service = new RecordingService();
    service.response = "{\"errcode\":0,\"total_num\":2,\"continue_flag\":true,"
      + "\"list\":[{\"promotion_plan_id\":80000000000,\"promotion_plan_type\":100},"
      + "{\"promotion_plan_id\":null,\"promotion_plan_type\":null}]}";
    PromotionPlanListParam param = new PromotionPlanListParam();
    param.setProductId(100000000001L);
    param.setPageIndex(1);
    param.setPageSize(20);
    param.setPromotionPlanType(100);

    PromotionPlanListResponse result = service.getLeagueProductService().listSpuPromotionPlans(param);

    service.verify("/channels/ec/league/promotion/plan/list",
      "{\"product_id\":100000000001,\"page_index\":1,\"page_size\":20,\"promotion_plan_type\":100}");
    assertTrue(result.getContinueFlag());
    assertEquals(result.getTotalNum(), Long.valueOf(2));
    assertEquals(result.getList().get(0).getPromotionPlanId(), Long.valueOf(80000000000L));
    assertEquals(result.getList().get(0).getPromotionPlanType(), Integer.valueOf(100));
    assertNull(result.getList().get(1).getPromotionPlanId());
    assertNull(result.getList().get(1).getPromotionPlanType());
  }

  @Test
  public void shouldFilterTalentsAndDecodeCommissionAndRelation() throws WxErrorException {
    RecordingService service = new RecordingService();
    service.response = "{\"errcode\":0,\"total_num\":1,\"continue_flag\":false,\"list\":["
      + "{\"base_talent_info\":{\"nickname\":\"测试带货者\",\"head_img\":\"https://example.org/avatar.png\","
      + "\"talent_appid\":\"test-talent\"},\"commission_info\":{\"promotion_plan_id\":80000000000,"
      + "\"promotion_plan_type\":100,\"ratio\":123456},\"talent_relation_status\":4}]}";
    PromotionTalentListParam param = new PromotionTalentListParam();
    param.setProductId(100000000001L);
    param.setPageIndex(1);
    param.setPageSize(10);
    param.setPromotionPlanId(80000000000L);
    param.setTalentAppId("test-talent");

    PromotionTalentListResponse result = service.getLeagueProductService().listSpuPromotionTalents(param);

    service.verify("/channels/ec/league/promotion/talent/list", "{\"product_id\":100000000001,\"page_index\":1,"
      + "\"page_size\":10,\"promotion_plan_id\":80000000000,\"talent_appid\":\"test-talent\"}");
    assertFalse(result.getContinueFlag());
    PromotionTalentListResponse.PromotionTalent talent = result.getList().get(0);
    assertEquals(talent.getBaseTalentInfo().getNickname(), "测试带货者");
    assertEquals(talent.getBaseTalentInfo().getHeadImg(), "https://example.org/avatar.png");
    assertEquals(talent.getBaseTalentInfo().getTalentAppId(), "test-talent");
    assertEquals(talent.getCommissionInfo().getPromotionPlanId(), Long.valueOf(80000000000L));
    assertEquals(talent.getCommissionInfo().getPromotionPlanType(), Integer.valueOf(100));
    assertEquals(talent.getCommissionInfo().getRatio(), Integer.valueOf(123456));
    assertEquals(talent.getTalentRelationStatus(), Integer.valueOf(4));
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

    void verify(String path, String expectedPayload) {
      assertEquals(uri, "https://api.weixin.qq.com" + path);
      assertEquals(GsonParser.parse(payload), GsonParser.parse(expectedPayload));
    }
  }
}
