package me.chanjar.weixin.mp.api.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.enums.WxMpApiUrl;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

public class WxMpServiceQuotaTest {
  @Test(expectedExceptions = WxErrorException.class)
  public void clearsOnlyRequestedPathAndPropagatesErrors() throws Exception {
    WxMpServiceImpl service = new WxMpServiceImpl() {
      @Override
      public String post(WxMpApiUrl url, String body) throws WxErrorException {
        assertEquals(url.getUrl(null), "https://api.weixin.qq.com/cgi-bin/openapi/quota/clear");
        assertEquals(body, "{\"cgi_path\":\"/cgi-bin/menu/get\"}");
        throw new WxErrorException("quota");
      }
    };
    service.clearApiQuota("/cgi-bin/menu/get");
  }
}
