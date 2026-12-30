package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.api.WxStoreLeagueProductService;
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
}
