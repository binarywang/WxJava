package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaOrderShippingService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.shop.request.shipping.*;
import cn.binarywang.wx.miniapp.bean.shop.response.WxMaFamousBrandStatusResponse;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.*;

public class WxMaOrderShippingApplicationTest {

  @Test
  public void applyFamousBrandUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/sec/famousbrand/apply";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaOrderShippingService api = new WxMaOrderShippingServiceImpl(service);
    WxMaBaseResponse result = api.applyFamousBrand(WxMaFamousBrandApplication.builder().applyFor(1).auditInfo(
      WxMaFamousBrandAuditInfo.builder().brandName("示例品牌").brandType(4).flagshipInWhichEcPlatform("示例平台")
        .ecPlatformProofList(Collections.singletonList("FAKE_PROOF")).otherMaterialList(Collections.singletonList("FAKE_OTHER")).build()).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"Application\":{\"apply_for\":1,\"audit_info\":{\"brand_name\":\"示例品牌\",\"brand_type\":4,"
        + "\"flagship_in_which_ec_platform\":\"示例平台\",\"ec_platform_proof_list\":[\"FAKE_PROOF\"],"
        + "\"other_material_list\":[\"FAKE_OTHER\"]}}}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void getFamousBrandApplyStatusUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/sec/famousbrand/get_status";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"progress\":{\"status\":2},\"application\":{\"apply_for\":1,\"status\":2,"
        + "\"audit_info\":{\"audit_reason\":\"资料不完整\"}}}");
    WxMaOrderShippingService api = new WxMaOrderShippingServiceImpl(service);
    WxMaFamousBrandStatusResponse result = api.getFamousBrandApplyStatus();
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{}"));
    assertEquals(result.getProgress().getStatus(), Integer.valueOf(2));
    assertEquals(result.getApplication().getApplyFor(), Integer.valueOf(1));
    assertEquals(result.getApplication().getAuditInfo().getAuditReason(), "资料不完整");
  }

  @Test
  public void applyTradeTypeChangeUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/wxa/sec/order/setwxatradetypecgi";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaOrderShippingService api = new WxMaOrderShippingServiceImpl(service);
    WxMaBaseResponse result = api.applyTradeTypeChange(WxMaTradeTypeApplication.builder().tradeType(3).reason("示例理由")
      .materialList(Collections.singletonList(WxMaTradeTypeApplication.Material.builder().type(2).mediaId("FAKE_VIDEO").build())).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"trade_type\":3,\"reason\":\"示例理由\",\"material_list\":[{\"type\":2,\"media_id\":\"FAKE_VIDEO\"}]}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }
}
