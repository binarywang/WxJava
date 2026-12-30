package me.chanjar.weixin.mp.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.mp.api.WxMpQrcodeService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.qrcode.WxMpQrcodeJumpAddRequest;
import me.chanjar.weixin.mp.bean.qrcode.WxMpQrcodeJumpGetRequest;
import me.chanjar.weixin.mp.bean.qrcode.WxMpQrcodeJumpGetResult;
import me.chanjar.weixin.mp.enums.WxMpApiUrl;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;

/**
 * 服务号“扫二维码打开小程序”规则管理 4 个接口单元测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxMpQrcodeJumpServiceImplTest {

  @Test
  public void testGetQrcodeJumpWithNullAndPagedParams() throws Exception {
    WxMpService mpService = mock(WxMpService.class);
    when(mpService.post(any(WxMpApiUrl.class), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\","
        + "\"rule_list\":[{\"prefix\":\"http://weixin.qq.com/q/02P5KzM_xxxxx\",\"state\":2,\"path\":\"pages/index/index\"}],"
        + "\"qrcodejump_open\":1,\"list_size\":1,\"qrcodejump_pub_quota\":20,\"total_count\":10}");

    WxMpQrcodeService qrcodeService = new WxMpQrcodeServiceImpl(mpService);

    WxMpQrcodeJumpGetResult r1 = qrcodeService.getQrcodeJump(null);
    assertEquals(r1.getListSize(), Integer.valueOf(1));
    assertEquals(r1.getQrcodejumpPubQuota(), Integer.valueOf(20));
    assertEquals(r1.getTotalCount(), Integer.valueOf(10));
    assertEquals(r1.getRuleList().get(0).getState(), Integer.valueOf(2));

    WxMpQrcodeJumpGetResult r2 = qrcodeService.getQrcodeJump(WxMpQrcodeJumpGetRequest.builder()
      .appid("wxe5f52902cf4de896")
      .getType(2)
      .pageNum(1)
      .pageSize(20)
      .build());
    assertNotNull(r2);

    ArgumentCaptor<WxMpApiUrl> urlCaptor = ArgumentCaptor.forClass(WxMpApiUrl.class);
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(mpService, times(2)).post(urlCaptor.capture(), bodyCaptor.capture());

    assertEquals(urlCaptor.getAllValues().get(0).getUrl(null),
      "https://api.weixin.qq.com/cgi-bin/wxopen/qrcodejumpget");
    assertEquals(bodyCaptor.getAllValues().get(0), "{}");
    JsonObject secondBody = GsonParser.parse(bodyCaptor.getAllValues().get(1));
    assertEquals(secondBody.get("appid").getAsString(), "wxe5f52902cf4de896");
    assertEquals(secondBody.get("get_type").getAsInt(), 2);
    assertEquals(secondBody.get("page_num").getAsInt(), 1);
    assertEquals(secondBody.get("page_size").getAsInt(), 20);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testGetQrcodeJumpRejectsMissingPrefixListWhenGetTypeIs1() throws WxErrorException {
    WxMpQrcodeService qrcodeService = new WxMpQrcodeServiceImpl(mock(WxMpService.class));
    qrcodeService.getQrcodeJump(WxMpQrcodeJumpGetRequest.builder()
      .appid("wxe5f52902cf4de896")
      .getType(1)
      .build());
  }

  @Test
  public void testAddPublishAndDeleteQrcodeJump() throws Exception {
    WxMpService mpService = mock(WxMpService.class);
    when(mpService.post(any(WxMpApiUrl.class), anyString())).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxMpQrcodeService qrcodeService = new WxMpQrcodeServiceImpl(mpService);

    // 1. 服务号二维码规则新增
    qrcodeService.addQrcodeJump(WxMpQrcodeJumpAddRequest.builder()
      .prefix("http://weixin.qq.com/q/kZgfwMTm72Wxxxx")
      .appid("wxe5f52902cf4de896")
      .path("pages/index/index")
      .isEdit(0)
      .build());

    // 2. 普通二维码规则新增
    qrcodeService.addQrcodeJump(WxMpQrcodeJumpAddRequest.builder()
      .prefix("https://weixin.qq.com/qrcodejump")
      .path("pages/index/index")
      .isEdit(0)
      .openVersion(1)
      .permitSubRule(1)
      .debugUrl(Collections.singletonList("https://weixin.qq.com/qrcodejump?a=1"))
      .build());

    // 3. 发布规则
    qrcodeService.publishQrcodeJump("http://weixin.qq.com/q/kZgfwMTm72Wxxxx");

    // 4. 删除规则
    qrcodeService.deleteQrcodeJump("http://weixin.qq.com/q/kZgfwMTm72Wxxxx", "wxe5f52902cf4de896");

    ArgumentCaptor<WxMpApiUrl> urlCaptor = ArgumentCaptor.forClass(WxMpApiUrl.class);
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(mpService, times(4)).post(urlCaptor.capture(), bodyCaptor.capture());

    assertEquals(urlCaptor.getAllValues().get(0).getUrl(null),
      "https://api.weixin.qq.com/cgi-bin/wxopen/qrcodejumpadd");
    assertEquals(GsonParser.parse(bodyCaptor.getAllValues().get(0)).get("appid").getAsString(),
      "wxe5f52902cf4de896");
    assertEquals(urlCaptor.getAllValues().get(2).getUrl(null),
      "https://api.weixin.qq.com/cgi-bin/wxopen/qrcodejumppublish");
    assertEquals(urlCaptor.getAllValues().get(3).getUrl(null),
      "https://api.weixin.qq.com/cgi-bin/wxopen/qrcodejumpdelete");
    assertEquals(GsonParser.parse(bodyCaptor.getAllValues().get(3)).get("prefix").getAsString(),
      "http://weixin.qq.com/q/kZgfwMTm72Wxxxx");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testAddQrcodeJumpRejectsTooManyDebugUrls() throws WxErrorException {
    WxMpQrcodeService qrcodeService = new WxMpQrcodeServiceImpl(mock(WxMpService.class));
    qrcodeService.addQrcodeJump(WxMpQrcodeJumpAddRequest.builder()
      .prefix("https://weixin.qq.com/qrcodejump")
      .path("pages/index/index")
      .isEdit(0)
      .openVersion(1)
      .permitSubRule(1)
      .debugUrl(Arrays.asList("u1", "u2", "u3", "u4", "u5", "u6"))
      .build());
  }

  @Test(expectedExceptions = WxErrorException.class)
  public void testPublishQrcodeJumpPropagatesWxError() throws WxErrorException {
    WxMpService mpService = mock(WxMpService.class);
    when(mpService.post(any(WxMpApiUrl.class), anyString()))
      .thenThrow(new WxErrorException(new WxError(886000, "beyond publish count this month")));
    WxMpQrcodeService qrcodeService = new WxMpQrcodeServiceImpl(mpService);
    qrcodeService.publishQrcodeJump("http://weixin.qq.com/q/02P5KzM_xxxxx");
  }
}
