package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaKefuService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.kefu.*;
import cn.binarywang.wx.miniapp.bean.kefu.request.*;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.*;

public class WxMaKefuBusinessTest {

  @Test
  public void setTypingUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/cgi-bin/message/custom/business/typing";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaKefuService api = new WxMaKefuServiceImpl(service);
    WxMaBaseResponse result = api.setTyping(WxMaKfTypingRequest.builder().touser("FAKE_USER").command("CancelTyping").businessid("FAKE_BIZ").build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"touser\":\"FAKE_USER\",\"command\":\"CancelTyping\",\"businessid\":\"FAKE_BIZ\"}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void setKfAdminUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/customservice/kfaccount/setadmin";
    WxMaService service = mock(WxMaService.class);
    when(service.get(url, "kf_openid=%E5%AE%A2%E6%88%B7%2B%26%25&business_id=BIZ%3D1")).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaKefuService api = new WxMaKefuServiceImpl(service);
    WxMaBaseResponse result = api.setKfAdmin("客户+&%", "BIZ=1");
    verify(service).get(url, "kf_openid=%E5%AE%A2%E6%88%B7%2B%26%25&business_id=BIZ%3D1");
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void cancelKfAdminUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/customservice/kfaccount/canceladmin";
    WxMaService service = mock(WxMaService.class);
    when(service.get(url, "kf_openid=FAKE_KF")).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaKefuService api = new WxMaKefuServiceImpl(service);
    WxMaBaseResponse result = api.cancelKfAdmin("FAKE_KF", null);
    verify(service).get(url, "kf_openid=FAKE_KF");
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void registerBusinessUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/cgi-bin/business/register";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"business_id\":2921020570379436032}");
    WxMaKefuService api = new WxMaKefuServiceImpl(service);
    WxMaKfRegisterBusinessResponse result = api.registerBusiness(WxMaKfRegisterBusinessRequest.builder().accountName("example_merchant").nickname("示例商户")
      .iconMediaId("FAKE_MEDIA").transferToCommkf(true).build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"account_name\":\"example_merchant\",\"nickname\":\"示例商户\",\"icon_media_id\":\"FAKE_MEDIA\","
        + "\"transfer_to_commkf\":true}"));
    assertEquals(result.getBusinessId(), "2921020570379436032");
  }

  @Test
  public void updateBusinessUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/cgi-bin/business/update";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxMaKefuService api = new WxMaKefuServiceImpl(service);
    WxMaBaseResponse result = api.updateBusiness(WxMaKfUpdateBusinessRequest.builder().businessId("2921020570379436032").nickname("示例商户").iconMediaId("").build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"business_id\":2921020570379436032,\"nickname\":\"示例商户\",\"icon_media_id\":\"\"}"));
    assertEquals(result.getErrcode(), Integer.valueOf(0));
  }

  @Test
  public void getBusinessUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/cgi-bin/business/get";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"business_info\":{\"business_id\":\"BIZ-001\",\"account_name\":\"FAKE_NAME\","
        + "\"nickname\":\"示例商户\",\"icon_url\":\"https://example.test/icon\"}}");
    WxMaKefuService api = new WxMaKefuServiceImpl(service);
    WxMaKfGetBusinessResponse result = api.getBusiness(WxMaKfGetBusinessRequest.builder().businessId("BIZ-001").build());
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"business_id\":\"BIZ-001\"}"));
    assertEquals(result.getBusinessInfo().getBusinessId(), "BIZ-001");
    assertEquals(result.getBusinessInfo().getIconUrl(), "https://example.test/icon");
  }

  @Test
  public void listBusinessUsesOfficialContract() throws Exception {
    String url = "https://api.weixin.qq.com/cgi-bin/business/list";
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(url), anyString())).thenReturn(
      "{\"list\":[{\"business_id\":1,\"icon_media_id\":\"FAKE_MEDIA\",\"account_name\":\"FAKE_NAME\"}]}");
    WxMaKefuService api = new WxMaKefuServiceImpl(service);
    WxMaKfListBusinessResponse result = api.listBusiness(0, 100);
    ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(url), body.capture());
    assertEquals(GsonParser.parse(body.getValue()), GsonParser.parse(
      "{\"offset\":0,\"count\":100}"));
    assertEquals(result.getList().get(0).getBusinessId(), "1");
    assertEquals(result.getList().get(0).getIconMediaId(), "FAKE_MEDIA");
  }
}
