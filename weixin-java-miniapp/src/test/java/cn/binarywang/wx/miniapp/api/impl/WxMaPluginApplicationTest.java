package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaPluginApplicationListResult;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class WxMaPluginApplicationTest {

  private static final String URL = "https://api.weixin.qq.com/wxa/devplugin";

  @Test
  public void listsConsumersAndNestedCategories() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(URL, "{\"action\":\"dev_apply_list\",\"page\":2,\"num\":10}"))
      .thenReturn("{\"errcode\":0,\"apply_list\":[{\"appid\":\"app\",\"status\":1,\"nickname\":\"测试\","
        + "\"headimgurl\":\"img\",\"reason\":\"申请\",\"apply_url\":\"code\",\"create_time\":\"1600000000\","
        + "\"categories\":[{\"first\":\"一级\",\"second\":\"二级\"}]}]}");
    WxMaPluginApplicationListResult.Application app = new WxMaPluginServiceImpl(service)
      .getPluginApplicationList(2, 10).getApplyList().get(0);
    assertEquals(app.getAppId(), "app");
    assertEquals(app.getStatus().intValue(), 1);
    assertEquals(app.getCreateTime(), "1600000000");
    assertEquals(app.getCategories().get(0).getSecond(), "二级");
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(URL));
  }

  @Test
  public void sendsApplicantIdAndRejectReasonOnlyWhenNeeded() throws Exception {
    WxMaService service = mock(WxMaService.class);
    String approve = "{\"action\":\"dev_agree\",\"appid\":\"one\"}";
    String reject = "{\"action\":\"dev_refuse\",\"appid\":\"two\",\"reason\":\"说明\"}";
    String delete = "{\"action\":\"dev_delete\",\"appid\":\"two\"}";
    when(service.post(URL, approve)).thenReturn("{\"errcode\":0}");
    when(service.post(URL, reject)).thenReturn("{\"errcode\":0}");
    when(service.post(URL, delete)).thenReturn("{\"errcode\":0}");
    WxMaPluginServiceImpl plugins = new WxMaPluginServiceImpl(service);
    plugins.approvePluginApplication("one");
    plugins.rejectPluginApplication("two", "说明");
    plugins.deleteRejectedPluginApplication("two");
    verify(service).post(URL, approve);
    verify(service).post(URL, reject);
    verify(service).post(URL, delete);
  }

  @Test(expectedExceptions = WxErrorException.class)
  public void rejectsFailedStatusChange() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(URL), anyString())).thenReturn("{\"errcode\":40001,\"errmsg\":\"failure\"}");
    new WxMaPluginServiceImpl(service).approvePluginApplication("one");
  }
}
