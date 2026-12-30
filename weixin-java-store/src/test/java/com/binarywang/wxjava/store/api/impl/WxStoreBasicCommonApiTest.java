package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.api.WxStoreBasicService;
import com.binarywang.wxjava.store.bean.base.ApiQuotaResponse;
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
 * 微信小店通用 API 管理与网络检测接口单元测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxStoreBasicCommonApiTest extends WxStoreJsonRequestTestSupport {

  @Test
  @SuppressWarnings("unchecked")
  public void testGetApiQuotaSuccessValidationAndSanitize() throws Exception {
    response = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\","
      + "\"quota\":{\"daily_limit\":10000,\"used\":12,\"remain\":9988},"
      + "\"rate_limit\":{\"call_count\":100,\"refresh_second\":60},"
      + "\"component_rate_limit\":{\"call_count\":200,\"refresh_second\":60}"
      + "}";

    ApiQuotaResponse res = service.getBasicService().getApiQuota("/channels/ec/basics/info/get");
    verifyPost("/cgi-bin/openapi/quota/get", "{\"cgi_path\":\"/channels/ec/basics/info/get\"}");
    Assert.assertTrue(res.isSuccess());
    Assert.assertEquals(res.getQuota().getDailyLimit(), Long.valueOf(10000L));
    Assert.assertEquals(res.getQuota().getUsed(), Long.valueOf(12L));
    Assert.assertEquals(res.getQuota().getRemain(), Long.valueOf(9988L));
    Assert.assertEquals(res.getRateLimit().getCallCount(), Long.valueOf(100L));
    Assert.assertEquals(res.getComponentRateLimit().getRefreshSecond(), Long.valueOf(60L));

    WxStoreBasicService basicService = service.getBasicService();
    Assert.assertThrows(IllegalArgumentException.class, () -> basicService.getApiQuota(null));
    Assert.assertThrows(IllegalArgumentException.class, () -> basicService.getApiQuota("channels/ec/info"));
    Assert.assertThrows(IllegalArgumentException.class,
      () -> basicService.getApiQuota("https://api.weixin.qq.com/cgi-bin/get_api_domain_ip"));
    Assert.assertThrows(IllegalArgumentException.class, () -> basicService.getApiQuota("/cgi-bin/x?a=1"));

    BaseWxStoreServiceImpl<?, ?> mockService = mock(BaseWxStoreServiceImpl.class);
    when(mockService.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(mockService.postSensitive(any(String.class), any(String.class), any(Class.class))).thenCallRealMethod();
    when(mockService.executeWithoutLog(any(RequestExecutor.class),
      eq(WxStoreApiUrlConstants.Basics.GET_API_QUOTA), any(String.class)))
      .thenThrow(new WxErrorException(WxError.builder()
        .errorCode(76021)
        .errorMsg("fail access_token=secret-quota-tok")
        .build()));

    WxStoreBasicServiceImpl impl = new WxStoreBasicServiceImpl(mockService);
    try {
      impl.getApiQuota("/channels/ec/basics/info/get");
      Assert.fail("预期抛出WxErrorException");
    } catch (WxErrorException ex) {
      Assert.assertFalse(ex.getMessage().contains("secret-quota-tok"));
    }
  }
}
