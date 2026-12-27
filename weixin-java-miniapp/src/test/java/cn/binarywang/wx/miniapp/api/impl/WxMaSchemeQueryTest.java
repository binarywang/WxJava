package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaSchemeService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.scheme.WxMaGenerateNfcSchemeRequest;
import cn.binarywang.wx.miniapp.bean.scheme.WxMaGenerateSchemeRequest;
import cn.binarywang.wx.miniapp.bean.scheme.WxMaQuerySchemeRequest;
import cn.binarywang.wx.miniapp.bean.scheme.WxMaQuerySchemeResponse;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.*;

public class WxMaSchemeQueryTest {
  private static final String URL = "https://api.weixin.qq.com/wxa/queryscheme";

  @DataProvider
  public Object[][] schemes() {
    return new Object[][]{
      {"weixin://dl/business/?t=FAKE_SCHEME&cq=a=1", null,
        ",\"create_time\":2200000000,\"expire_time\":0", 2200000000L, 0L},
      {"weixin://dl/business/?appid=FAKE_APP&path=pages/index&query=a=1", 0, "", null, null}
    };
  }

  @Test(dataProvider = "schemes")
  public void queriesEncryptedAndPlaintextScheme(String code, Integer queryType, String timestamps,
                                                  Long createTime, Long expireTime) throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(URL), anyString())).thenReturn(
      "{\"errcode\":0,\"scheme_info\":{\"appid\":\"FAKE_APP\",\"path\":\"pages/index\","
        + "\"query\":\"a=1\",\"env_version\":\"trial\"" + timestamps + "}}");
    WxMaSchemeService schemeService = new WxMaSchemeServiceImpl(service);
    WxMaQuerySchemeResponse response = schemeService.queryScheme(
      WxMaQuerySchemeRequest.builder().scheme(code).queryType(queryType).build());

    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(URL), body.capture());
    assertEquals(GsonParser.parse(body.getValue()).get("scheme").getAsString(), code);
    if (queryType == null) {
      assertFalse(GsonParser.parse(body.getValue()).has("query_type"));
    } else {
      assertEquals(GsonParser.parse(body.getValue()).get("query_type").getAsInt(), queryType.intValue());
    }
    assertNull(response.getQuotaInfo());
    WxMaQuerySchemeResponse.SchemeInfo info = response.getSchemeInfo();
    assertEquals(info.getAppid(), "FAKE_APP");
    assertEquals(info.getPath(), "pages/index");
    assertEquals(info.getQuery(), "a=1");
    assertEquals(info.getEnvVersion(), "trial");
    assertEquals(info.getCreateTime(), createTime);
    assertEquals(info.getExpireTime(), expireTime);
  }

  @Test
  public void queriesRemainingDailyQuotaWithoutScheme() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(URL, "{\"query_type\":1}")).thenReturn(
      "{\"errcode\":0,\"quota_info\":{\"remain_visit_quota\":1000000}}");
    WxMaQuerySchemeResponse response = new WxMaSchemeServiceImpl(service).queryScheme(
      WxMaQuerySchemeRequest.builder().queryType(1).build());

    verify(service).post(URL, "{\"query_type\":1}");
    assertNull(response.getSchemeInfo());
    assertEquals(response.getQuotaInfo().getRemainVisitQuota(), Long.valueOf(1000000L));
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void legacyImplementationInheritsUnsupportedQuery() throws Exception {
    WxMaSchemeService legacyService = new WxMaSchemeService() {
      @Override
      public String generate(WxMaGenerateSchemeRequest request) {
        return "weixin://dl/business/?t=FAKE_SCHEME";
      }

      @Override
      public String generateNFC(WxMaGenerateNfcSchemeRequest request) {
        return "weixin://dl/business/?t=FAKE_NFC_SCHEME";
      }
    };
    assertEquals(legacyService.generate(null), "weixin://dl/business/?t=FAKE_SCHEME");
    legacyService.queryScheme(WxMaQuerySchemeRequest.builder().queryType(1).build());
  }
}
