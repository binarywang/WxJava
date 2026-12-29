package cn.binarywang.wx.miniapp.api.impl;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.cloud.WxCloudGetOpenDataResult;
import cn.binarywang.wx.miniapp.bean.cloud.WxCloudGetVoIPSignResult;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import com.google.gson.JsonObject;
import java.util.Collections;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

/** 云开发扩展接口单元测试。 */
public class WxMaCloudServiceExtendedTest {

  private static final String GET_OPEN_DATA_URL = "https://api.weixin.qq.com/wxa/getopendata";
  private static final String GET_VOIP_SIGN_URL = "https://api.weixin.qq.com/wxa/getvoipsign";
  private static final String ADD_DELAYED_TASK_URL =
      "https://api.weixin.qq.com/tcb/adddelayedfunctiontask";

  @Test
  public void testGetOpenDataWithOpenId() throws Exception {
    WxMaService service = mock(WxMaService.class);
    String urlWithOpenId = GET_OPEN_DATA_URL + "?openid=user-openid";
    when(service.post(urlWithOpenId, "{\"cloudid_list\":[\"cloud-id-1\"]}"))
        .thenReturn(
            "{\"errcode\":0,\"errmsg\":\"ok\","
                + "\"data_list\":[{\"cloud_id\":\"cloud-id-1\",\"json\":\"{\\\"phone\\\":\\\"13800000000\\\"}\"}]}");

    WxCloudGetOpenDataResult result =
        new WxMaCloudServiceImpl(service)
            .getOpenData(Collections.singletonList("cloud-id-1"), "user-openid");
    assertEquals(result.getDataList().size(), 1);
    assertEquals(result.getDataList().get(0).getCloudId(), "cloud-id-1");
    assertEquals(result.getDataList().get(0).getJson(), "{\"phone\":\"13800000000\"}");
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(GET_OPEN_DATA_URL));
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(urlWithOpenId));
  }

  @Test
  public void testGetOpenDataWithoutOpenIdAndErrorSanitized() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(GET_OPEN_DATA_URL), anyString()))
        .thenReturn("{\"errcode\":-601007,\"errmsg\":\"cloud-id-secret invalid\"}");
    try {
      new WxMaCloudServiceImpl(service)
          .getOpenData(Collections.singletonList("cloud-id-1"), null);
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), -601007);
      assertFalse(e.getMessage().contains("cloud-id-secret"));
    }
  }

  @Test
  public void testGetVoIPSign() throws Exception {
    WxMaService service = mock(WxMaService.class);
    String urlWithOpenId = GET_VOIP_SIGN_URL + "?openid=user-openid";
    when(service.post(eq(urlWithOpenId), anyString()))
        .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"signature\":\"voip-sig-xyz\"}");

    WxCloudGetVoIPSignResult result =
        new WxMaCloudServiceImpl(service)
            .getVoIPSign("room-01", 1700000000L, "nonce-123", "user-openid");
    assertEquals(result.getSignature(), "voip-sig-xyz");
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(GET_VOIP_SIGN_URL));
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(urlWithOpenId));

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    org.mockito.Mockito.verify(service).post(eq(urlWithOpenId), captor.capture());
    JsonObject sent = GsonParser.parse(captor.getValue());
    assertEquals(sent.get("group_id").getAsString(), "room-01");
    assertEquals(sent.get("timestamp").getAsLong(), 1700000000L);
    assertEquals(sent.get("nonce").getAsString(), "nonce-123");
  }

  @Test
  public void testGetVoIPSignErrorSanitized() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(GET_VOIP_SIGN_URL), anyString()))
        .thenReturn("{\"errcode\":40097,\"errmsg\":\"nonce-secret invalid\"}");
    try {
      new WxMaCloudServiceImpl(service)
          .getVoIPSign("room-01", 1700000000L, "nonce-secret", null);
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40097);
      assertFalse(e.getMessage().contains("nonce-secret"));
    }
  }

  @Test
  public void testAddDelayedFunctionTask() throws Exception {
    WxMaService service = mock(WxMaService.class);
    WxMaConfig config = mock(WxMaConfig.class);
    when(service.getWxMaConfig()).thenReturn(config);
    when(config.getCloudEnv()).thenReturn("default-env-1");
    when(service.post(eq(ADD_DELAYED_TASK_URL), anyString()))
        .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxMaBaseResponse result =
        new WxMaCloudServiceImpl(service).addDelayedFunctionTask("echo", "{\"test\":true}", 10L);
    assertEquals(result.getErrcode().intValue(), 0);

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    org.mockito.Mockito.verify(service).post(eq(ADD_DELAYED_TASK_URL), captor.capture());
    JsonObject sent = GsonParser.parse(captor.getValue());
    assertEquals(sent.get("env").getAsString(), "default-env-1");
    assertEquals(sent.get("function_name").getAsString(), "echo");
    assertEquals(sent.get("data").getAsString(), "{\"test\":true}");
    assertEquals(sent.get("delay_time").getAsLong(), 10L);
  }
}
