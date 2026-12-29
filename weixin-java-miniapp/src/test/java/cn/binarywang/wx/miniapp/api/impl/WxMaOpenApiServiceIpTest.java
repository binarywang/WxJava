package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.common.bean.WxNetCheckResult;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;

public class WxMaOpenApiServiceIpTest {
  private static final String URL = "https://api.weixin.qq.com/cgi-bin/get_api_domain_ip";
  private static final String GET_CALLBACK_IP_URL =
      "https://api.weixin.qq.com/cgi-bin/getcallbackip";
  private static final String CALLBACK_CHECK_URL =
      "https://api.weixin.qq.com/cgi-bin/callback/check";

  @Test
  public void acceptsIpListWithAndWithoutErrorCode() throws Exception {
    WxMaService client = mock(WxMaService.class);
    when(client.get(URL, null)).thenReturn("{\"ip_list\":[\"192.0.2.1\",\"198.51.100.0/24\"]}",
      "{\"errcode\":0,\"ip_list\":[]}");
    WxMaOpenApiServiceImpl api = new WxMaOpenApiServiceImpl(client);
    assertEquals(api.getApiDomainIp(), new String[]{"192.0.2.1", "198.51.100.0/24"});
    assertEquals(api.getApiDomainIp().length, 0);
  }

  @Test(expectedExceptions = WxErrorException.class)
  public void rejectsErrorResponse() throws Exception {
    WxMaService client = mock(WxMaService.class);
    when(client.get(URL, null)).thenReturn("{\"errcode\":40013,\"errmsg\":\"test\"}");
    new WxMaOpenApiServiceImpl(client).getApiDomainIp();
  }

  @Test
  public void testGetCallbackIp() throws Exception {
    WxMaService client = mock(WxMaService.class);
    when(client.get(GET_CALLBACK_IP_URL, null))
        .thenReturn("{\"ip_list\":[\"106.55.206.146\",\"106.55.206.211\"]}");
    WxMaOpenApiServiceImpl api = new WxMaOpenApiServiceImpl(client);
    assertEquals(api.getCallbackIp(), new String[]{"106.55.206.146", "106.55.206.211"});
  }

  @Test(expectedExceptions = WxErrorException.class)
  public void testGetCallbackIpError() throws Exception {
    WxMaService client = mock(WxMaService.class);
    when(client.get(GET_CALLBACK_IP_URL, null))
        .thenReturn("{\"errcode\":40013,\"errmsg\":\"invalid appid\"}");
    new WxMaOpenApiServiceImpl(client).getCallbackIp();
  }

  @Test
  public void testNetCheck() throws Exception {
    WxMaService client = mock(WxMaService.class);
    when(client.post(eq(CALLBACK_CHECK_URL), anyString()))
        .thenReturn(
            "{\"dns\":[{\"ip\":\"111.161.64.40\",\"real_operator\":\"UNICOM\"}],"
                + "\"ping\":[{\"ip\":\"111.161.64.40\",\"from_operator\":\"UNICOM\","
                + "\"package_loss\":\"0%\",\"time\":\"23.079ms\"}]}");

    WxNetCheckResult result =
        new WxMaOpenApiServiceImpl(client)
            .netCheck(WxConsts.NetCheckArgs.ACTIONALL, WxConsts.NetCheckArgs.OPERATORDEFAULT);
    assertEquals(result.getDnsInfos().size(), 1);
    assertEquals(result.getDnsInfos().get(0).getIp(), "111.161.64.40");
    assertEquals(result.getDnsInfos().get(0).getRealOperator(), "UNICOM");
    assertEquals(result.getPingInfos().size(), 1);
    assertEquals(result.getPingInfos().get(0).getPackageLoss(), "0%");
    assertEquals(result.getPingInfos().get(0).getTime(), "23.079ms");

    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(client).post(eq(CALLBACK_CHECK_URL), body.capture());
    JsonObject sent = GsonParser.parse(body.getValue());
    assertEquals(sent.get("action").getAsString(), "all");
    assertEquals(sent.get("check_operator").getAsString(), "DEFAULT");
  }

  @Test(expectedExceptions = WxErrorException.class)
  public void testNetCheckError() throws Exception {
    WxMaService client = mock(WxMaService.class);
    when(client.post(eq(CALLBACK_CHECK_URL), anyString()))
        .thenReturn("{\"errcode\":40202,\"errmsg\":\"invalid action\"}");
    new WxMaOpenApiServiceImpl(client).netCheck("bad", "DEFAULT");
  }
}
