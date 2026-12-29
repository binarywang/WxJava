package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaKefuService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.kefu.WxMaKfList;
import cn.binarywang.wx.miniapp.bean.kefu.WxMaKfOnlineList;
import cn.binarywang.wx.miniapp.bean.kefu.request.WxMaKfAccountRequest;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.Assert;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 小程序客服管理服务测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxMaKefuServiceImplTest {

  @Test
  public void testKfList() throws WxErrorException {
    WxMaService service = mock(WxMaService.class);
    when(service.get(anyString(), any())).thenReturn("{\"kf_list\":[]}");

    WxMaKefuService kefuService = new WxMaKefuServiceImpl(service);
    WxMaKfList result = kefuService.kfList();

    Assert.assertNotNull(result);
    Assert.assertNotNull(result.getKfList());
    Assert.assertEquals(result.getKfList().size(), 0);
  }

  @Test
  public void testKfAccountAdd() throws WxErrorException {
    WxMaService service = mock(WxMaService.class);
    when(service.post(anyString(), anyString())).thenReturn("{\"errcode\":0}");

    WxMaKefuService kefuService = new WxMaKefuServiceImpl(service);
    WxMaKfAccountRequest request = WxMaKfAccountRequest.builder()
        .kfAccount("test@kfaccount")
        .kfNick("测试客服")
        .kfPwd("password")
        .build();

    boolean result = kefuService.kfAccountAdd(request);
    Assert.assertTrue(result);
  }

  @Test
  public void testKfSessionCreate() throws WxErrorException {
    WxMaService service = mock(WxMaService.class);
    when(service.post(anyString(), anyString())).thenReturn("{\"errcode\":0}");

    WxMaKefuService kefuService = new WxMaKefuServiceImpl(service);
    boolean result = kefuService.kfSessionCreate("test_openid", "test@kfaccount");
    Assert.assertTrue(result);
  }

  @Test
  public void testKfOnlineList() throws WxErrorException {
    String url = "https://api.weixin.qq.com/cgi-bin/customservice/getonlinekflist";
    WxMaService service = mock(WxMaService.class);
    when(service.get(eq(url), isNull()))
        .thenReturn(
            "{\"kf_online_list\":[{\"kf_account\":\"test1@test\",\"status\":1,"
                + "\"kf_id\":\"1001\",\"accepted_case\":2,\"kf_openid\":\"kfopenid-secret\"}]}");
    when(service.get(eq(url), eq("business_id=biz-1")))
        .thenReturn("{\"errcode\":65400,\"errmsg\":\"api unauthorized kfopenid-secret\"}");

    WxMaKefuService kefuService = new WxMaKefuServiceImpl(service);
    WxMaKfOnlineList list = kefuService.kfOnlineList();
    Assert.assertEquals(list.getKfOnlineList().size(), 1);
    Assert.assertEquals(list.getKfOnlineList().get(0).getKfAccount(), "test1@test");
    Assert.assertEquals(list.getKfOnlineList().get(0).getStatus(), Integer.valueOf(1));
    Assert.assertEquals(list.getKfOnlineList().get(0).getKfId(), "1001");
    Assert.assertEquals(list.getKfOnlineList().get(0).getAcceptedCase(), Integer.valueOf(2));
    Assert.assertEquals(list.getKfOnlineList().get(0).getKfOpenid(), "kfopenid-secret");
    Assert.assertTrue(new WxMaServiceImpl().isSensitiveRequest(url));
    Assert.assertFalse(list.toString().contains("kfopenid-secret"));

    try {
      kefuService.kfOnlineList("biz-1");
      Assert.fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      Assert.assertEquals(e.getError().getErrorCode(), 65400);
      Assert.assertFalse(e.getMessage().contains("kfopenid-secret"));
    }
    verify(service).get(eq(url), eq("business_id=biz-1"));
  }
}