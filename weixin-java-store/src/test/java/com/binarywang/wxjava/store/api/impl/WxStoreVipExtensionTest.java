package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.api.WxStoreVipService;
import com.binarywang.wxjava.store.bean.vip.VipScoreFlowRecordParam;
import com.binarywang.wxjava.store.bean.vip.VipScoreFlowRecordResponse;
import com.binarywang.wxjava.store.bean.vip.VipWxaInfoResponse;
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
 * 微信小店会员功能扩展接口单元测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxStoreVipExtensionTest extends WxStoreJsonRequestTestSupport {

  @Test
  public void testGetVipScoreFlowRecordSuccess() throws Exception {
    response = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\","
      + "\"total_num\":1000,"
      + "\"list\":["
      + "{\"score\":10,\"source\":2,\"remark\":\"下单-增加积分\"},"
      + "{\"score\":-6,\"source\":5,\"remark\":\"下单-抵扣积分\"}"
      + "]"
      + "}";

    VipScoreFlowRecordResponse res = service.getVipService()
      .getVipScoreFlowRecord("oABCD000111222333444555666", 1, 10);
    verifyPost("/channels/ec/vip/user/score/flowrecord/get",
      "{\"openid\":\"oABCD000111222333444555666\",\"page_num\":1,\"page_size\":10}");

    Assert.assertTrue(res.isSuccess());
    Assert.assertEquals(res.getTotalNum(), Long.valueOf(1000L));
    Assert.assertEquals(res.getList().size(), 2);
    Assert.assertEquals(res.getList().get(0).getScore(), Long.valueOf(10L));
    Assert.assertEquals(res.getList().get(0).getSource(), Integer.valueOf(2));
    Assert.assertEquals(res.getList().get(1).getScore(), Long.valueOf(-6L));
    Assert.assertEquals(res.getList().get(1).getRemark(), "下单-抵扣积分");
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testGetVipScoreFlowRecordToStringValidationAndSanitize() throws Exception {
    VipScoreFlowRecordParam param = new VipScoreFlowRecordParam();
    param.setOpenid("oSecretOpenId123");
    param.setPageNum(1);
    param.setPageSize(10);
    Assert.assertFalse(param.toString().contains("oSecretOpenId123"));

    VipScoreFlowRecordResponse.ScoreFlowItem item = new VipScoreFlowRecordResponse.ScoreFlowItem();
    item.setRemark("secret_flow_remark");
    Assert.assertFalse(item.toString().contains("secret_flow_remark"));

    WxStoreVipService vipService = service.getVipService();
    Assert.assertThrows(IllegalArgumentException.class, () -> vipService.getVipScoreFlowRecord(null));
    Assert.assertThrows(IllegalArgumentException.class, () -> vipService.getVipScoreFlowRecord(" ", 1, 10));
    Assert.assertThrows(IllegalArgumentException.class, () -> vipService.getVipScoreFlowRecord("o1", 0, 10));
    Assert.assertThrows(IllegalArgumentException.class, () -> vipService.getVipScoreFlowRecord("o1", 1, 0));

    BaseWxStoreServiceImpl<?, ?> mockService = mock(BaseWxStoreServiceImpl.class);
    when(mockService.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(mockService.postSensitive(any(String.class), any(String.class), any(Class.class))).thenCallRealMethod();
    when(mockService.executeWithoutLog(any(RequestExecutor.class),
      eq(WxStoreApiUrlConstants.Vip.VIP_SCORE_FLOW_RECORD_URL), any(String.class)))
      .thenThrow(new WxErrorException(WxError.builder()
        .errorCode(40001)
        .errorMsg("fail access_token=secret-vip-token")
        .build()));

    WxStoreVipServiceImpl impl = new WxStoreVipServiceImpl(mockService);
    try {
      impl.getVipScoreFlowRecord("o1", 1, 10);
      Assert.fail("预期抛出WxErrorException");
    } catch (WxErrorException ex) {
      Assert.assertFalse(ex.getMessage().contains("secret-vip-token"));
    }
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testGetVipWxaInfoSuccessToStringAndSanitize() throws Exception {
    response = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\","
      + "\"wxa_appid\":\"wx1234567890abcdef\","
      + "\"state\":3,"
      + "\"info\":{"
      + "\"paths\":{\"register_path\":\"pages/member/register\",\"rights_path\":\"pages/member/rights\"},"
      + "\"whitelist_openids\":[\"oABCD000111222333444555666\"],"
      + "\"display_info\":{\"order_page_display\":1}"
      + "}"
      + "}";

    VipWxaInfoResponse res = service.getVipService().getVipWxaInfo();
    verifyPost("/channels/ec/vip/v3/wxa/info/get", "{}");

    Assert.assertTrue(res.isSuccess());
    Assert.assertEquals(res.getWxaAppid(), "wx1234567890abcdef");
    Assert.assertEquals(res.getState(), Integer.valueOf(3));
    Assert.assertEquals(res.getInfo().getPaths().getRegisterPath(), "pages/member/register");
    Assert.assertEquals(res.getInfo().getPaths().getRightsPath(), "pages/member/rights");
    Assert.assertEquals(res.getInfo().getWhitelistOpenids(),
      java.util.Collections.singletonList("oABCD000111222333444555666"));
    Assert.assertEquals(res.getInfo().getDisplayInfo().getOrderPageDisplay(), Integer.valueOf(1));

    Assert.assertFalse(res.toString().contains("wx1234567890abcdef"));
    Assert.assertFalse(res.getInfo().toString().contains("oABCD000111222333444555666"));

    BaseWxStoreServiceImpl<?, ?> mockService = mock(BaseWxStoreServiceImpl.class);
    when(mockService.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(mockService.postSensitive(any(String.class), any(String.class), any(Class.class))).thenCallRealMethod();
    when(mockService.executeWithoutLog(any(RequestExecutor.class),
      eq(WxStoreApiUrlConstants.Vip.VIP_V3_WXA_INFO_GET_URL), any(String.class)))
      .thenThrow(new RuntimeException("fail access_token=secret-wxa-info-tok"));

    WxStoreVipServiceImpl impl = new WxStoreVipServiceImpl(mockService);
    try {
      impl.getVipWxaInfo();
      Assert.fail("预期抛出RuntimeException");
    } catch (RuntimeException ex) {
      Assert.assertFalse(ex.getMessage().contains("secret-wxa-info-tok"));
    }
  }
}
