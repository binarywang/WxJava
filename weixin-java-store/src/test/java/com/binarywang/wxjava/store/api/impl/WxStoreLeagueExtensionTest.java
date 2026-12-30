package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.api.WxStoreLeagueProductService;
import com.binarywang.wxjava.store.bean.league.product.LeagueItemBatchAddParam;
import com.binarywang.wxjava.store.bean.league.product.LeagueItemBatchAddResponse;
import com.binarywang.wxjava.store.bean.league.product.LeagueItemGetParam;
import com.binarywang.wxjava.store.bean.league.product.LeagueItemGetResponse;
import com.binarywang.wxjava.store.bean.league.product.LeagueItemListParam;
import com.binarywang.wxjava.store.bean.league.product.LeagueItemListResponse;
import com.binarywang.wxjava.store.bean.league.product.LeagueItemUpdateParam;
import com.binarywang.wxjava.store.bean.league.product.LeagueItemUpdateResponse;
import com.binarywang.wxjava.store.bean.league.product.LeaguePromoterGetParam;
import com.binarywang.wxjava.store.bean.league.product.LeaguePromoterGetResponse;
import com.binarywang.wxjava.store.bean.league.product.LeaguePromoterListParam;
import com.binarywang.wxjava.store.bean.league.product.LeaguePromoterListResponse;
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
 * 微信小店优选联盟带货者与联盟商品扩展接口单元测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxStoreLeagueExtensionTest extends WxStoreJsonRequestTestSupport {

  @Test
  @SuppressWarnings("unchecked")
  public void testGetPromoterSuccessToStringValidationAndSanitize() throws Exception {
    response = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\","
      + "\"talent\":{"
      + "\"base_talent_info\":{\"nickname\":\"测试达人\",\"head_img\":\"https://img/a.jpg\",\"talent_appid\":\"wxaaaaaa\"},"
      + "\"data\":{\"total_sale_gmv\":100000,\"sale_gmv_30d\":25000,\"total_order_num\":50,"
      + "\"order_num_30d\":12,\"sale_product_num_30d\":8,\"window_product_num\":20},"
      + "\"feature_info\":{\"level\":3,\"is_blacklisted\":false}"
      + "}"
      + "}";

    LeaguePromoterGetParam param = new LeaguePromoterGetParam();
    param.setTalentAppid("wxaaaaaa");
    param.setTalentSearchKey("sph_key_1");

    LeaguePromoterGetResponse res = service.getLeagueProductService().getPromoter(param);
    verifyPost("/channels/ec/league/promoter/get",
      "{\"talent_appid\":\"wxaaaaaa\",\"talent_search_key\":\"sph_key_1\"}");

    Assert.assertTrue(res.isSuccess());
    Assert.assertEquals(res.getTalent().getBaseTalentInfo().getNickname(), "测试达人");
    Assert.assertEquals(res.getTalent().getBaseTalentInfo().getTalentAppid(), "wxaaaaaa");
    Assert.assertEquals(res.getTalent().getData().getTotalSaleGmv(), Long.valueOf(100000L));
    Assert.assertEquals(res.getTalent().getData().getWindowProductNum(), Long.valueOf(20L));
    Assert.assertEquals(res.getTalent().getFeatureInfo().getLevel(), Integer.valueOf(3));
    Assert.assertEquals(res.getTalent().getFeatureInfo().getIsBlacklisted(), Boolean.FALSE);

    Assert.assertFalse(param.toString().contains("wxaaaaaa"));
    Assert.assertFalse(res.getTalent().getBaseTalentInfo().toString().contains("wxaaaaaa"));

    WxStoreLeagueProductService leagueService = service.getLeagueProductService();
    Assert.assertThrows(IllegalArgumentException.class, () -> leagueService.getPromoter(null));
    Assert.assertThrows(IllegalArgumentException.class, () -> leagueService.getPromoter(new LeaguePromoterGetParam()));

    BaseWxStoreServiceImpl<?, ?> mockService = mock(BaseWxStoreServiceImpl.class);
    when(mockService.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(mockService.executeWithoutLog(any(RequestExecutor.class),
      eq(WxStoreApiUrlConstants.LeagueProduct.GET_PROMOTER), any(String.class)))
      .thenThrow(new WxErrorException(WxError.builder()
        .errorCode(40001)
        .errorMsg("fail access_token=secret-promoter-tok")
        .build()));

    WxStoreLeagueProductServiceImpl impl = new WxStoreLeagueProductServiceImpl(mockService);
    try {
      impl.getPromoter(param);
      Assert.fail("预期抛出WxErrorException");
    } catch (WxErrorException ex) {
      Assert.assertFalse(ex.getMessage().contains("secret-promoter-tok"));
    }
  }

  @Test
  public void testListPromotersSuccessToStringAndValidation() throws Exception {
    response = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\","
      + "\"total_num\":25,\"continue_flag\":true,"
      + "\"list\":[{\"talent_appid\":\"wxaaaaaa\",\"nickname\":\"达人A\"}]"
      + "}";

    LeaguePromoterListResponse res = service.getLeagueProductService().listPromoters(1, 10);
    verifyPost("/channels/ec/league/promoter/list/get", "{\"page_index\":1,\"page_size\":10}");

    Assert.assertTrue(res.isSuccess());
    Assert.assertEquals(res.getTotalNum(), Long.valueOf(25L));
    Assert.assertEquals(res.getContinueFlag(), Boolean.TRUE);
    Assert.assertEquals(res.getList().get(0).getTalentAppid(), "wxaaaaaa");
    Assert.assertEquals(res.getList().get(0).getNickname(), "达人A");
    Assert.assertFalse(res.getList().get(0).toString().contains("wxaaaaaa"));

    WxStoreLeagueProductService leagueService = service.getLeagueProductService();
    Assert.assertThrows(IllegalArgumentException.class, () -> leagueService.listPromoters(null));
    Assert.assertThrows(IllegalArgumentException.class, () -> leagueService.listPromoters(1, 21));
    Assert.assertThrows(IllegalArgumentException.class, () -> leagueService.listPromoters(0, 10));
    Assert.assertThrows(IllegalArgumentException.class,
      () -> leagueService.listPromoters(new LeaguePromoterListParam()));
  }

  @Test
  public void testBatchAddLeagueItemsSuccessToStringAndValidation() throws Exception {
    response = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\","
      + "\"result_info_list\":[{"
      + "\"errcode\":0,\"errmsg\":\"ok\",\"promotion_plan_id\":80001,\"product_id\":10001,"
      + "\"ratio\":15,\"fail_talent_appids\":[\"wx_fail_1\"]"
      + "}]"
      + "}";

    LeagueItemBatchAddParam param = new LeagueItemBatchAddParam();
    param.setType(300);
    LeagueItemBatchAddParam.ItemInfo item = new LeagueItemBatchAddParam.ItemInfo();
    item.setProductId(10001L);
    item.setRatio(15);
    param.setList(java.util.Collections.singletonList(item));
    param.setIsForerver(false);
    param.setBeginTime(1700000000L);
    param.setEndTime(1702592000L);
    param.setTalentAppids(java.util.Collections.singletonList("wxaaaaaa"));

    LeagueItemBatchAddResponse res = service.getLeagueProductService().batchAddLeagueItems(param);
    verifyPost("/channels/ec/league/item/batchadd",
      "{\"type\":300,\"list\":[{\"product_id\":10001,\"ratio\":15}],"
        + "\"begin_time\":1700000000,\"end_time\":1702592000,\"is_forerver\":false,\"talent_appids\":[\"wxaaaaaa\"]}");

    Assert.assertTrue(res.isSuccess());
    Assert.assertEquals(res.getResultInfoList().size(), 1);
    Assert.assertEquals(res.getResultInfoList().get(0).getPromotionPlanId(), Long.valueOf(80001L));
    Assert.assertEquals(res.getResultInfoList().get(0).getFailTalentAppids(),
      java.util.Collections.singletonList("wx_fail_1"));
    Assert.assertFalse(param.toString().contains("wxaaaaaa"));
    Assert.assertFalse(res.getResultInfoList().get(0).toString().contains("wx_fail_1"));

    WxStoreLeagueProductService leagueService = service.getLeagueProductService();
    Assert.assertThrows(IllegalArgumentException.class, () -> leagueService.batchAddLeagueItems(null));

    LeagueItemBatchAddParam dupParam = new LeagueItemBatchAddParam();
    dupParam.setType(100);
    LeagueItemBatchAddParam.ItemInfo i1 = new LeagueItemBatchAddParam.ItemInfo();
    i1.setProductId(100L);
    i1.setRatio(10);
    LeagueItemBatchAddParam.ItemInfo i2 = new LeagueItemBatchAddParam.ItemInfo();
    i2.setProductId(100L);
    i2.setRatio(20);
    dupParam.setList(java.util.Arrays.asList(i1, i2));
    Assert.assertThrows(IllegalArgumentException.class, () -> leagueService.batchAddLeagueItems(dupParam));

    LeagueItemBatchAddParam badRatio = new LeagueItemBatchAddParam();
    badRatio.setType(100);
    LeagueItemBatchAddParam.ItemInfo iBad = new LeagueItemBatchAddParam.ItemInfo();
    iBad.setProductId(100L);
    iBad.setRatio(95);
    badRatio.setList(java.util.Collections.singletonList(iBad));
    Assert.assertThrows(IllegalArgumentException.class, () -> leagueService.batchAddLeagueItems(badRatio));
  }

  @Test
  public void testGetLeagueItemSuccessToStringAndValidation() throws Exception {
    response = "{\"errcode\":0,\"errmsg\":\"ok\",\"item\":{\"product_id\":\"1000001\",\"type\":3,\"status\":1,\"ratio\":10,"
      + "\"exclusive_info\":{\"promotion_plan_id\":80000001,\"begin_time\":1669867200,\"end_time\":1672459200,"
      + "\"is_forerver\":false,\"talent_num\":3,\"finder_ids\":[\"sphAAAA\"]},"
      + "\"ext_info\":{\"is_banned\":false,\"is_sale_forbidden\":false}}}";

    LeagueItemGetParam param = new LeagueItemGetParam();
    param.setType(300);
    param.setProductId(1000001L);
    param.setPromotionPlanId(80000001L);

    LeagueItemGetResponse res = service.getLeagueProductService().getLeagueItem(param);
    verifyPost("/channels/ec/league/item/get",
      "{\"type\":300,\"product_id\":1000001,\"promotion_plan_id\":80000001}");

    Assert.assertEquals(res.getItem().getProductId(), Long.valueOf(1000001L));
    Assert.assertEquals(res.getItem().getType(), Integer.valueOf(3));
    Assert.assertEquals(res.getItem().getStatus(), Integer.valueOf(1));
    Assert.assertEquals(res.getItem().getRatio(), Integer.valueOf(10));
    Assert.assertEquals(res.getItem().getExclusiveInfo().getPromotionPlanId(), Long.valueOf(80000001L));
    Assert.assertEquals(res.getItem().getExclusiveInfo().getTalentNum(), Long.valueOf(3L));
    Assert.assertFalse(res.getItem().getExtInfo().getIsBanned());
    Assert.assertFalse(res.getItem().getExclusiveInfo().toString().contains("sphAAAA"));

    WxStoreLeagueProductService leagueService = service.getLeagueProductService();
    Assert.assertThrows(IllegalArgumentException.class, () -> leagueService.getLeagueItem(null));
    LeagueItemGetParam badType = new LeagueItemGetParam();
    badType.setType(200);
    badType.setProductId(100L);
    Assert.assertThrows(IllegalArgumentException.class, () -> leagueService.getLeagueItem(badType));
  }

  @Test
  public void testListLeagueItemsSuccessAndValidation() throws Exception {
    response = "{\"errcode\":0,\"errmsg\":\"ok\",\"items\":[{\"product_id\":1000001,\"status\":1}],\"has_more\":true,\"total_num\":15}";

    LeagueItemListParam param = new LeagueItemListParam();
    param.setPageSize(20);
    param.setPageIndex(1);
    param.setNeedTotalNum(true);

    LeagueItemListResponse res = service.getLeagueProductService().listLeagueItems(param);
    verifyPost("/channels/ec/league/item/list/get",
      "{\"page_size\":20,\"page_index\":1,\"need_total_num\":true}");

    Assert.assertTrue(res.isSuccess());
    Assert.assertEquals(res.getItems().size(), 1);
    Assert.assertEquals(res.getItems().get(0).getProductId(), Long.valueOf(1000001L));
    Assert.assertEquals(res.getItems().get(0).getStatus(), Integer.valueOf(1));
    Assert.assertTrue(res.getHasMore());
    Assert.assertEquals(res.getTotalNum(), Long.valueOf(15L));

    WxStoreLeagueProductService leagueService = service.getLeagueProductService();
    Assert.assertThrows(IllegalArgumentException.class, () -> leagueService.listLeagueItems(null));
    LeagueItemListParam badSize = new LeagueItemListParam();
    badSize.setPageSize(101);
    Assert.assertThrows(IllegalArgumentException.class, () -> leagueService.listLeagueItems(badSize));
    LeagueItemListParam badIdx = new LeagueItemListParam();
    badIdx.setPageSize(10);
    badIdx.setPageIndex(0);
    Assert.assertThrows(IllegalArgumentException.class, () -> leagueService.listLeagueItems(badIdx));
  }

  @Test
  public void testUpdateLeagueItemSuccessToStringAndValidation() throws Exception {
    response = "{\"errcode\":0,\"errmsg\":\"ok\",\"promotion_plan_id\":80000001,\"fail_talent_appids\":[\"wx_fail_talent\"]}";

    LeagueItemUpdateParam param = new LeagueItemUpdateParam();
    param.setType(300);
    param.setProductId(1000001L);
    param.setPromotionPlanId(80000001L);
    param.setOperateType(1);
    param.setRatio(15);
    LeagueItemUpdateParam.ExclusiveInfo info = new LeagueItemUpdateParam.ExclusiveInfo();
    info.setBeginTime(1700000000L);
    info.setEndTime(1700086400L);
    info.setIsForerver(false);
    info.setAddTalentAppids(java.util.Collections.singletonList("wx_add_talent"));
    param.setExclusiveInfo(info);

    LeagueItemUpdateResponse res = service.getLeagueProductService().updateLeagueItem(param);
    verifyPost("/channels/ec/league/item/upd",
      "{\"type\":300,\"product_id\":1000001,\"promotion_plan_id\":80000001,\"operate_type\":1,\"ratio\":15,"
        + "\"exclusive_info\":{\"begin_time\":1700000000,\"end_time\":1700086400,\"is_forerver\":false,"
        + "\"add_talent_appids\":[\"wx_add_talent\"]}}");

    Assert.assertTrue(res.isSuccess());
    Assert.assertEquals(res.getPromotionPlanId(), Long.valueOf(80000001L));
    Assert.assertEquals(res.getFailTalentAppids(), java.util.Collections.singletonList("wx_fail_talent"));
    Assert.assertFalse(info.toString().contains("wx_add_talent"));
    Assert.assertFalse(res.toString().contains("wx_fail_talent"));

    WxStoreLeagueProductService leagueService = service.getLeagueProductService();
    Assert.assertThrows(IllegalArgumentException.class, () -> leagueService.updateLeagueItem(null));
    LeagueItemUpdateParam missingRatio = new LeagueItemUpdateParam();
    missingRatio.setType(100);
    missingRatio.setProductId(100L);
    missingRatio.setPromotionPlanId(200L);
    missingRatio.setOperateType(1);
    Assert.assertThrows(IllegalArgumentException.class, () -> leagueService.updateLeagueItem(missingRatio));
  }
}
