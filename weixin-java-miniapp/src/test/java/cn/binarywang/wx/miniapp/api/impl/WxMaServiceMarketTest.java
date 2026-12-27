package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaServiceMarketService;
import cn.binarywang.wx.miniapp.bean.WxMaServiceMarketRequest;
import cn.binarywang.wx.miniapp.bean.WxMaServiceMarketResult;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

public class WxMaServiceMarketTest {

  private static final String INVOKE = "https://api.weixin.qq.com/wxa/servicemarket";
  private static final String RETRIEVE = "https://api.weixin.qq.com/wxa/servicemarketretrieve";

  @Test
  public void sendsNestedServiceDataAndOmitsUnsetAsyncFlag() throws Exception {
    WxMaService service = mock(WxMaService.class);
    JsonObject data = new JsonObject();
    data.addProperty("image_type", 3);
    WxMaServiceMarketRequest request = new WxMaServiceMarketRequest().setService("svc")
      .setApi("ocr").setData(data).setClientMsgId("id");
    when(service.post(INVOKE, "{\"service\":\"svc\",\"api\":\"ocr\",\"data\":{\"image_type\":3},"
      + "\"client_msg_id\":\"id\"}")).thenReturn("{\"errcode\":0,\"data\":\"{\\\"ok\\\":true}\"}");
    WxMaServiceMarketResult result = new WxMaServiceMarketServiceImpl(service).invokeService(request);
    assertEquals(result.getData(), "{\"ok\":true}");
    assertNull(result.getRequestId());
  }

  @Test
  public void usesOnlyRequestIdToRetrieveAsyncDataAndPreservesPendingCode() throws Exception {
    WxMaService service = mock(WxMaService.class);
    WxMaServiceMarketService market = new WxMaServiceMarketServiceImpl(service);
    when(service.post(INVOKE, "{\"service\":\"svc\",\"api\":\"check\",\"data\":\"text\","
      + "\"client_msg_id\":\"test\",\"async\":true}")).thenReturn("{\"errcode\":0,\"request_id\":\"job\"}");
    when(service.post(RETRIEVE, "{\"request_id\":\"job\"}")).thenReturn("{\"errcode\":9301015}")
      .thenReturn("{\"errcode\":0,\"request_id\":\"job\",\"data\":\"done\"}");
    String id = market.invokeService(new WxMaServiceMarketRequest().setService("svc").setApi("check")
      .setData(new JsonPrimitive("text")).setClientMsgId("test").setAsync(true)).getRequestId();
    assertEquals(id, "job");
    try {
      market.retrieveServiceResult(id);
      fail("Expected pending result");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 9301015);
    }
    assertEquals(market.retrieveServiceResult(id).getData(), "done");
  }

  @Test
  public void exposesServiceAndProtectsBothOperations() {
    WxMaServiceImpl service = new WxMaServiceImpl();
    assertTrue(service.getServiceMarketService() instanceof WxMaServiceMarketServiceImpl);
    assertTrue(service.isSensitiveRequest(INVOKE));
    assertTrue(service.isSensitiveRequest(RETRIEVE));
  }
}
