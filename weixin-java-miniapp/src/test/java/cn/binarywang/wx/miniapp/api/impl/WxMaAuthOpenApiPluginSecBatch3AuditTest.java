package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.binarywang.wx.miniapp.bean.WxMaPluginListResult;
import cn.binarywang.wx.miniapp.bean.WxMaStableAccessTokenRequest;
import cn.binarywang.wx.miniapp.bean.WxMaUpdatableMsg;
import cn.binarywang.wx.miniapp.bean.employee.WxMaUnbindEmployeeRequest;
import cn.binarywang.wx.miniapp.bean.marketing.WxMaUserAction;
import cn.binarywang.wx.miniapp.bean.marketing.WxMaUserActionSet;
import cn.binarywang.wx.miniapp.bean.openapi.WxMiniGetApiQuotaResult;
import cn.binarywang.wx.miniapp.bean.openapi.WxMiniGetRidInfoResult;
import cn.binarywang.wx.miniapp.bean.safety.request.WxMaUserSafetyRiskRankRequest;
import cn.binarywang.wx.miniapp.bean.safety.response.WxMaUserSafetyRiskRankResponse;
import cn.binarywang.wx.miniapp.config.impl.WxMaDefaultConfigImpl;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.http.HttpClientType;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 微信小程序第 3 批收官审计（子域 D：用工解绑、凭据登录、动态消息、OpenApi、插件、风控与广告归因）离线单元测试.
 */
public class WxMaAuthOpenApiPluginSecBatch3AuditTest {

  @Test
  public void testSensitiveRoutesAndQueryStripping() {
    WxMaServiceImpl service = new WxMaServiceImpl();
    String[] sensitiveUris = new String[] {
      "https://api.weixin.qq.com/wxa/business/unbinduserb2cauthinfo?access_token=t",
      "https://api.weixin.qq.com/cgi-bin/token?grant_type=client_credential&appid=a&secret=s",
      "https://api.weixin.qq.com/cgi-bin/stable_token?foo=bar",
      "https://api.weixin.qq.com/cgi-bin/clear_quota?access_token=t",
      "https://api.weixin.qq.com/cgi-bin/clear_quota/v2?foo=bar",
      "https://api.weixin.qq.com/cgi-bin/openapi/rid/get?access_token=t",
      "https://api.weixin.qq.com/wxa/plugin?access_token=t",
      "https://api.weixin.qq.com/wxa/getuserriskrank?access_token=t",
      "https://api.weixin.qq.com/sns/jscode2session?appid=a&secret=s&js_code=c",
      "https://api.weixin.qq.com/wxa/checksession?openid=o&signature=s&access_token=t",
      "https://api.weixin.qq.com/marketing/user_action_sets/add?version=v1.0&access_token=t",
      "https://api.weixin.qq.com/marketing/user_actions/add?version=v1.0&access_token=t"
    };
    for (String uri : sensitiveUris) {
      assertTrue(service.isSensitiveRequest(uri), "Expected sensitive route: " + uri);
    }
  }

  @Test
  public void testBeanSanitizationAndSerialization() throws Exception {
    WxMaStableAccessTokenRequest tokenReq = new WxMaStableAccessTokenRequest();
    tokenReq.setAppid("app-id-1");
    tokenReq.setSecret("secret-abc-999");
    tokenReq.setForceRefresh(true);
    assertFalse(tokenReq.toString().contains("secret-abc-999"));
    assertSerializable(tokenReq);

    WxMiniGetRidInfoResult ridInfo = new WxMiniGetRidInfoResult();
    ridInfo.setInvokeTime(1700000000);
    ridInfo.setCostInMs(12);
    ridInfo.setRequestUrl("https://api.weixin.qq.com/secret?token=abc");
    ridInfo.setRequestBody("{\"secret\":\"xyz\"}");
    ridInfo.setResponseBody("{\"openid\":\"o123\"}");
    ridInfo.setClientIp("10.0.0.1");
    String ridStr = ridInfo.toString();
    assertTrue(ridStr.contains("1700000000"));
    assertFalse(ridStr.contains("token=abc"));
    assertFalse(ridStr.contains("xyz"));
    assertFalse(ridStr.contains("o123"));
    assertFalse(ridStr.contains("10.0.0.1"));
    assertSerializable(ridInfo);

    WxMaUserSafetyRiskRankRequest riskReq = WxMaUserSafetyRiskRankRequest.builder()
      .appid("app-1")
      .openid("o-risk-1")
      .scene(0)
      .mobileNo("13800138000")
      .clientIp("192.168.1.9")
      .emailAddress("user@example.com")
      .extendedInfo("ext-secret-info")
      .isTest(true)
      .build();
    String riskStr = riskReq.toString();
    assertFalse(riskStr.contains("o-risk-1"));
    assertFalse(riskStr.contains("13800138000"));
    assertFalse(riskStr.contains("192.168.1.9"));
    assertFalse(riskStr.contains("user@example.com"));
    assertFalse(riskStr.contains("ext-secret-info"));
    assertSerializable(riskReq);

    WxMaJscode2SessionResult sessionResult = WxMaJscode2SessionResult.fromJson(
      "{\"session_key\":\"sk-secret-val\",\"openid\":\"o-login-1\",\"unionid\":\"u-login-1\"}");
    String sessionStr = sessionResult.toString();
    assertFalse(sessionStr.contains("sk-secret-val"));
    assertFalse(sessionStr.contains("o-login-1"));
    assertFalse(sessionStr.contains("u-login-1"));
    assertSerializable(sessionResult);

    WxMaUnbindEmployeeRequest unbindReq = WxMaUnbindEmployeeRequest.newBuilder()
      .openidList(Collections.singletonList("o-emp-1"))
      .build();
    assertFalse(unbindReq.toString().contains("o-emp-1"));
    assertSerializable(unbindReq);

    WxMaPluginListResult.PluginInfo pluginInfo = new WxMaPluginListResult.PluginInfo();
    pluginInfo.setAppId("wxplugin1");
    assertSerializable(pluginInfo);
    assertSerializable(new WxMiniGetApiQuotaResult());
  }

  @Test
  public void testAccessTokenAndJsCode2SessionContractsAndSanitization() throws Exception {
    WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
    config.setAppid("wx-test-appid");
    config.setSecret("wx-top-secret-888");
    config.useStableAccessToken(false);

    final AtomicBoolean throwIo = new AtomicBoolean(false);
    BaseWxMaServiceImpl<Object, Object> service = new BaseWxMaServiceImpl<Object, Object>() {
      @Override
      protected String doGetAccessTokenRequest() throws IOException {
        if (throwIo.get()) {
          throw new IOException("GET https://api.weixin.qq.com/cgi-bin/token?secret=wx-top-secret-888 failed");
        }
        return "{\"access_token\":\"tok-123\",\"expires_in\":7200}";
      }

      @Override
      protected String doGetStableAccessTokenRequest(boolean forceRefresh) {
        return "{\"access_token\":\"stable-tok-456\",\"expires_in\":7200}";
      }

      @Override
      public Object getRequestHttpClient() {
        return null;
      }

      @Override
      public Object getRequestHttpProxy() {
        return null;
      }

      @Override
      public HttpClientType getRequestType() {
        return HttpClientType.APACHE_HTTP;
      }

      @Override
      public void initHttp() {
      }
    };
    service.setWxMaConfig(config);

    assertEquals(service.getAccessToken(true), "tok-123");
    config.useStableAccessToken(true);
    assertEquals(service.getAccessToken(true), "stable-tok-456");

    throwIo.set(true);
    config.useStableAccessToken(false);
    try {
      service.getAccessToken(true);
      fail("Expected sanitized WxRuntimeException");
    } catch (WxRuntimeException e) {
      assertFalse(e.getMessage().contains("wx-top-secret-888"));
    }

    try {
      service.jsCode2SessionInfo("  ");
      fail("Expected blank jsCode rejection");
    } catch (WxErrorException e) {
      assertTrue(e.getMessage().contains("jsCode"));
    }
  }

  @Test
  public void testOpenApiContractsAndClearQuotaByAppSecretInBody() throws Exception {
    WxMaService client = mock(WxMaService.class);
    WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
    config.setAppid("wx-open-appid");
    config.setSecret("wx-open-secret-999");
    when(client.getWxMaConfig()).thenReturn(config);

    when(client.post("https://api.weixin.qq.com/cgi-bin/clear_quota", "{\"appid\":\"wx-open-appid\"}"))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    when(client.postWithoutToken(
      "https://api.weixin.qq.com/cgi-bin/clear_quota/v2",
      "{\"appid\":\"wx-open-appid\",\"appsecret\":\"wx-open-secret-999\"}"))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}")
      .thenThrow(new WxErrorException(new WxError(41004, "appsecret=wx-open-secret-999 invalid")));
    when(client.post("https://api.weixin.qq.com/cgi-bin/openapi/quota/get", "{\"cgi_path\":\"/wxa/getwxacode\"}"))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    when(client.post("https://api.weixin.qq.com/cgi-bin/openapi/rid/get", "{\"rid\":\"rid-001\"}"))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"request\":{\"invoke_time\":1700000001,"
        + "\"cost_in_ms\":15,\"request_url\":\"https://api.weixin.qq.com/a\",\"client_ip\":\"1.2.3.4\"}}");

    WxMaOpenApiServiceImpl openApi = new WxMaOpenApiServiceImpl(client);
    assertTrue(openApi.clearQuota());
    assertTrue(openApi.clearQuotaByAppSecret());
    assertNotNull(openApi.getApiQuota("/wxa/getwxacode"));
    WxMiniGetRidInfoResult ridInfo = openApi.getRidInfo("rid-001");
    assertNotNull(ridInfo);
    assertEquals(ridInfo.getInvokeTime(), Integer.valueOf(1700000001));

    ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(client).postWithoutToken(urlCaptor.capture(), bodyCaptor.capture());
    assertFalse(urlCaptor.getValue().contains("wx-open-secret-999"));
    assertTrue(bodyCaptor.getValue().contains("wx-open-secret-999"));

    try {
      openApi.clearQuotaByAppSecret();
      fail("Expected sanitized exception");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 41004);
      assertFalse(e.getMessage().contains("wx-open-secret-999"));
    }

    try {
      openApi.getApiQuota(" ");
      fail("Expected blank cgiPath rejection");
    } catch (WxErrorException e) {
      assertTrue(e.getMessage().contains("cgiPath"));
    }
    try {
      openApi.getRidInfo("");
      fail("Expected blank rid rejection");
    } catch (WxErrorException e) {
      assertTrue(e.getMessage().contains("rid"));
    }
    try {
      openApi.clearApiQuota("");
      fail("Expected blank cgiPath rejection");
    } catch (WxErrorException e) {
      assertTrue(e.getMessage().contains("cgiPath"));
    }
  }

  @Test
  public void testPluginSecurityMsgAndEmployeeContracts() throws Exception {
    WxMaService client = mock(WxMaService.class);
    String pluginUrl = "https://api.weixin.qq.com/wxa/plugin";
    when(client.post(eq(pluginUrl), anyString()))
      .thenReturn("{\"errcode\":0,\"plugin_list\":[{\"appid\":\"p1\",\"status\":\"1\"}]}")
      .thenThrow(new WxErrorException(new WxError(89249, "secret plugin token leakage")));

    WxMaPluginServiceImpl pluginService = new WxMaPluginServiceImpl(client);
    // 选填 reason 为 null 时不应触发 ImmutableMap NPE
    pluginService.applyPlugin("wxplugin1", null);
    verify(client).post(pluginUrl, "{\"action\":\"apply\",\"plugin_appid\":\"wxplugin1\"}");
    try {
      pluginService.getPluginList();
      fail("Expected sanitized exception");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 89249);
      assertFalse(e.getMessage().contains("secret plugin token leakage"));
    }
    try {
      pluginService.unbindPlugin(" ");
      fail("Expected blank pluginAppId rejection");
    } catch (WxErrorException e) {
      assertTrue(e.getMessage().contains("pluginAppId"));
    }
    try {
      pluginService.updatePlugin("wxplugin1", " ");
      fail("Expected blank userVersion rejection");
    } catch (WxErrorException e) {
      assertTrue(e.getMessage().contains("userVersion"));
    }

    WxMaSecurityServiceImpl securityService = new WxMaSecurityServiceImpl(client);
    try {
      securityService.getUserRiskRank(null);
      fail("Expected null request rejection");
    } catch (WxErrorException e) {
      assertTrue(e.getMessage().contains("null"));
    }
    when(client.post(eq("https://api.weixin.qq.com/wxa/getuserriskrank"), anyString()))
      .thenReturn("{\"unoin_id\":1001,\"risk_rank\":1}")
      .thenThrow(new WxErrorException(new WxError(40003, "openid=o-secret-u invalid")));
    WxMaUserSafetyRiskRankRequest req = WxMaUserSafetyRiskRankRequest.builder()
      .appid("a1").openid("o-secret-u").scene(0).clientIp("1.2.3.4").build();
    WxMaUserSafetyRiskRankResponse riskResp = securityService.getUserRiskRank(req);
    assertEquals(riskResp.getRiskRank(), Integer.valueOf(1));
    try {
      securityService.getUserRiskRank(req);
      fail("Expected sanitized risk rank exception");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40003);
      assertFalse(e.getMessage().contains("o-secret-u"));
    }

    WxMaMsgServiceImpl msgService = new WxMaMsgServiceImpl(client);
    when(client.get("https://api.weixin.qq.com/cgi-bin/message/wxopen/activityid/create", null))
      .thenReturn("{\"activity_id\":\"act-123\",\"expiration_time\":1700003600}")
      .thenThrow(new WxErrorException(new WxError(40001, "sensitive msg error")));
    JsonObject actObj = msgService.createUpdatableMessageActivityId();
    assertEquals(actObj.get("activity_id").getAsString(), "act-123");
    try {
      msgService.createUpdatableMessageActivityId();
      fail("Expected sanitized exception");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("sensitive msg error"));
    }
    try {
      msgService.setUpdatableMsg((WxMaUpdatableMsg) null);
      fail("Expected null msg rejection");
    } catch (WxErrorException e) {
      assertTrue(e.getMessage().contains("msg"));
    }

    WxMaEmployeeRelationServiceImpl employeeService = new WxMaEmployeeRelationServiceImpl(client);
    when(client.post(eq("https://api.weixin.qq.com/wxa/business/unbinduserb2cauthinfo"), anyString()))
      .thenReturn("{\"errcode\":0}")
      .thenThrow(new WxErrorException(new WxError(40003, "openid=o-emp-secret failed")));
    employeeService.unbindEmployee(WxMaUnbindEmployeeRequest.newBuilder()
      .openidList(Collections.singletonList("o-emp-secret")).build());
    try {
      employeeService.unbindEmployee(WxMaUnbindEmployeeRequest.newBuilder()
        .openidList(Collections.singletonList("o-emp-secret")).build());
      fail("Expected sanitized exception");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("o-emp-secret"));
    }
  }

  @Test
  public void testUserCheckSessionAndMarketingContracts() throws Exception {
    WxMaService client = mock(WxMaService.class);
    when(client.get(anyString(), isNull()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}")
      .thenThrow(new WxErrorException(new WxError(87009, "openid=o&bad invalid signature")));

    WxMaUserServiceImpl userService = new WxMaUserServiceImpl(client);
    assertTrue(userService.checkSessionKey("o+1/2=3", "sk-1"));
    ArgumentCaptor<String> checkUrl = ArgumentCaptor.forClass(String.class);
    verify(client).get(checkUrl.capture(), isNull());
    assertTrue(checkUrl.getValue().contains("openid=o%2B1%2F2%3D3"));

    try {
      userService.checkSessionKey(" ", "sk-1");
      fail("Expected blank openid rejection");
    } catch (WxErrorException e) {
      assertTrue(e.getMessage().contains("openid"));
    }
    try {
      userService.resetUserSessionKey(null, "sk-1");
      fail("Expected null openid rejection for resetUserSessionKey");
    } catch (WxErrorException e) {
      assertTrue(e.getMessage().contains("openid"));
    }
    try {
      userService.resetUserSessionKey("o-1", " ");
      fail("Expected blank sessionKey rejection for resetUserSessionKey");
    } catch (WxErrorException e) {
      assertTrue(e.getMessage().contains("sessionKey"));
    }
    try {
      userService.checkSessionKey("o-1", "sk-1");
      fail("Expected sanitized checkSessionKey exception");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 87009);
      assertFalse(e.getMessage().contains("o&bad"));
    }

    WxMaMarketingServiceImpl marketingService = new WxMaMarketingServiceImpl(client);
    when(client.post(
      "https://api.weixin.qq.com/marketing/user_action_sets/add?version=v1.0",
      "{\"type\":\"WECHAT_MINI_PROGRAM\"}"))
      .thenReturn("{\"errcode\":0,\"data\":{\"user_action_set_id\":98765}}");
    assertEquals(marketingService.addUserActionSets("WECHAT_MINI_PROGRAM", null, null), 98765L);

    WxMaUserAction action = WxMaUserAction.builder()
      .url("https://mp.example.com")
      .actionTime(1700000000)
      .actionType("COMPLETE_ORDER")
      .clickId("clk-1")
      .actionParam(100)
      .build();
    when(client.post(
      eq("https://api.weixin.qq.com/marketing/user_actions/add?version=v1.0"),
      anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}")
      .thenThrow(new WxErrorException(new WxError(40001, "ad token leaked")));
    assertEquals(marketingService.addUserAction(Collections.singletonList(action), 98765L),
      "{\"errcode\":0,\"errmsg\":\"ok\"}");

    try {
      marketingService.addUserAction(Collections.singletonList(action), 98765L);
      fail("Expected sanitized marketing exception");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("ad token leaked"));
    }
    try {
      marketingService.addUserActionSets(" ", "n", "d");
      fail("Expected blank type rejection");
    } catch (WxErrorException e) {
      assertTrue(e.getMessage().contains("type"));
    }
    try {
      marketingService.addUserAction(Collections.<WxMaUserAction>emptyList(), 98765L);
      fail("Expected empty actions rejection");
    } catch (WxErrorException e) {
      assertTrue(e.getMessage().contains("actions"));
    }

    when(client.get("https://api.weixin.qq.com/marketing/user_action_sets/get", "version=v1.0"))
      .thenReturn("{\"errcode\":0,\"data\":{\"list\":[]}}");
    List<WxMaUserActionSet> sets = marketingService.getUserActionSets(null);
    assertTrue(sets.isEmpty());
  }

  private void assertSerializable(Serializable obj) throws IOException {
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
      oos.writeObject(obj);
    }
    assertTrue(baos.toByteArray().length > 0);
  }
}
