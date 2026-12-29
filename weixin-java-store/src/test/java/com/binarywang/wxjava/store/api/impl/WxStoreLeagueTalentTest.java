package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.api.WxStoreLeagueProductService;
import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.binarywang.wxjava.store.bean.league.product.TalentProductDataListParam;
import com.binarywang.wxjava.store.bean.league.product.TalentProductDataListResponse;
import com.binarywang.wxjava.store.bean.league.product.TalentUpdateParam;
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
 * 微信小店优选联盟带货者接口单元测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxStoreLeagueTalentTest extends WxStoreJsonRequestTestSupport {

  @Test
  public void testGetTalentProductDataListSuccess() throws Exception {
    response = "{"
      + "\"errcode\":0,"
      + "\"errmsg\":\"ok\","
      + "\"total_num\":15,"
      + "\"continue_flag\":true,"
      + "\"list\":[{"
      + "\"spu_id\":1000012345,"
      + "\"product_data\":{"
      + "\"total_sale_gmv\":500000,"
      + "\"sale_gmv_30d\":120000,"
      + "\"total_order_num\":80,"
      + "\"order_num_30d\":25"
      + "},"
      + "\"talent_commission_info\":{"
      + "\"commission_type\":2,"
      + "\"ratio\":150000"
      + "}"
      + "}]"
      + "}";

    TalentProductDataListParam param = new TalentProductDataListParam();
    param.setGetDataType(1);
    param.setPageIndex(1);
    param.setPageSize(10);
    param.setTalentAppid("wxaaaaaa");

    TalentProductDataListResponse result = service.getLeagueProductService().getTalentProductDataList(param);
    verifyPost("/channels/ec/league/talent/getproductdatalist",
      "{\"get_data_type\":1,\"page_index\":1,\"page_size\":10,\"talent_appid\":\"wxaaaaaa\"}");

    Assert.assertTrue(result.isSuccess());
    Assert.assertEquals(result.getTotalNum(), Long.valueOf(15L));
    Assert.assertEquals(result.getContinueFlag(), Boolean.TRUE);
    Assert.assertEquals(result.getList().size(), 1);
    TalentProductDataListResponse.TalentProductDataItem item = result.getList().get(0);
    Assert.assertEquals(item.getSpuId(), Long.valueOf(1000012345L));
    Assert.assertEquals(item.getProductData().getTotalSaleGmv(), Long.valueOf(500000L));
    Assert.assertEquals(item.getProductData().getSaleGmv30d(), Long.valueOf(120000L));
    Assert.assertEquals(item.getProductData().getTotalOrderNum(), Long.valueOf(80L));
    Assert.assertEquals(item.getProductData().getOrderNum30d(), Long.valueOf(25L));
    Assert.assertEquals(item.getTalentCommissionInfo().getCommissionType(), Integer.valueOf(2));
    Assert.assertEquals(item.getTalentCommissionInfo().getRatio(), Long.valueOf(150000L));
  }

  @Test
  public void testGetTalentProductDataListToStringAndValidationAndSanitize() throws Exception {
    TalentProductDataListParam param = new TalentProductDataListParam();
    param.setGetDataType(1);
    param.setPageIndex(1);
    param.setPageSize(10);
    param.setTalentAppid("wx_secret_talent_appid");
    Assert.assertFalse(param.toString().contains("wx_secret_talent_appid"));

    TalentProductDataListResponse.ProductData data = new TalentProductDataListResponse.ProductData();
    data.setTotalSaleGmv(999888L);
    Assert.assertFalse(data.toString().contains("999888"));

    WxStoreLeagueProductService leagueService = service.getLeagueProductService();
    Assert.assertThrows(IllegalArgumentException.class, () -> leagueService.getTalentProductDataList(null));

    TalentProductDataListParam badType = new TalentProductDataListParam();
    badType.setGetDataType(3);
    badType.setPageIndex(1);
    badType.setPageSize(10);
    badType.setTalentAppid("wx123");
    Assert.assertThrows(IllegalArgumentException.class, () -> leagueService.getTalentProductDataList(badType));

    TalentProductDataListParam badPageSize = new TalentProductDataListParam();
    badPageSize.setGetDataType(1);
    badPageSize.setPageIndex(1);
    badPageSize.setPageSize(21);
    badPageSize.setTalentAppid("wx123");
    Assert.assertThrows(IllegalArgumentException.class, () -> leagueService.getTalentProductDataList(badPageSize));

    TalentProductDataListParam missingAppid = new TalentProductDataListParam();
    missingAppid.setGetDataType(2);
    missingAppid.setPageIndex(1);
    missingAppid.setPageSize(10);
    missingAppid.setTalentAppid(" ");
    Assert.assertThrows(IllegalArgumentException.class, () -> leagueService.getTalentProductDataList(missingAppid));

    BaseWxStoreServiceImpl<?, ?> mockService = mock(BaseWxStoreServiceImpl.class);
    when(mockService.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(mockService.executeWithoutLog(any(RequestExecutor.class),
      eq(WxStoreApiUrlConstants.LeagueProduct.GET_TALENT_PRODUCT_DATA_LIST), any(String.class)))
      .thenThrow(new WxErrorException(WxError.builder()
        .errorCode(40001)
        .errorMsg("fail access_token=secret-league-token")
        .build()));

    WxStoreLeagueProductServiceImpl impl = new WxStoreLeagueProductServiceImpl(mockService);
    try {
      impl.getTalentProductDataList(param);
      Assert.fail("预期抛出WxErrorException");
    } catch (WxErrorException ex) {
      Assert.assertFalse(ex.getMessage().contains("secret-league-token"));
    }
  }

  @Test
  public void testUpdateTalentSuccess() throws Exception {
    response = SUCCESS;

    WxStoreBaseResponse result = service.getLeagueProductService().updateTalent("wxaaaaaa", 1);
    Assert.assertTrue(result.isSuccess());
    verifyPost("/channels/ec/league/talent/update",
      "{\"talent_appid\":\"wxaaaaaa\",\"upd_talent_type\":1}");
  }

  @Test
  public void testUpdateTalentToStringAndValidationAndSanitize() throws Exception {
    TalentUpdateParam param = new TalentUpdateParam();
    param.setTalentAppid("wx_secret_talent_id");
    param.setUpdTalentType(2);
    Assert.assertFalse(param.toString().contains("wx_secret_talent_id"));

    WxStoreLeagueProductService leagueService = service.getLeagueProductService();
    Assert.assertThrows(IllegalArgumentException.class, () -> leagueService.updateTalent(null));
    Assert.assertThrows(IllegalArgumentException.class, () -> leagueService.updateTalent(" ", 1));
    Assert.assertThrows(IllegalArgumentException.class, () -> leagueService.updateTalent("wx123", null));
    Assert.assertThrows(IllegalArgumentException.class, () -> leagueService.updateTalent("wx123", 3));

    BaseWxStoreServiceImpl<?, ?> mockService = mock(BaseWxStoreServiceImpl.class);
    when(mockService.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(mockService.executeWithoutLog(any(RequestExecutor.class),
      eq(WxStoreApiUrlConstants.LeagueProduct.UPDATE_TALENT), any(String.class)))
      .thenThrow(new RuntimeException("fail access_token=secret-update-talent-token"));

    WxStoreLeagueProductServiceImpl impl = new WxStoreLeagueProductServiceImpl(mockService);
    try {
      impl.updateTalent(param);
      Assert.fail("预期抛出RuntimeException");
    } catch (RuntimeException ex) {
      Assert.assertFalse(ex.getMessage().contains("secret-update-talent-token"));
    }
  }
}
