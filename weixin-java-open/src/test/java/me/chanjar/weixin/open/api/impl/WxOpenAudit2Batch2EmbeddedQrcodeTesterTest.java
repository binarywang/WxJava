package me.chanjar.weixin.open.api.impl;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.open.api.WxOpenMaEmbeddedService;
import me.chanjar.weixin.open.api.WxOpenMaService;
import me.chanjar.weixin.open.bean.result.WxDownlooadQrcodeJumpResult;
import me.chanjar.weixin.open.bean.result.WxGetQrcodeJumpResult;
import me.chanjar.weixin.open.bean.result.WxOpenMaApplyLiveInfoResult;
import me.chanjar.weixin.open.bean.result.WxOpenMaBindTesterResult;
import me.chanjar.weixin.open.bean.result.WxOpenMaEmbeddedListResult;
import me.chanjar.weixin.open.bean.result.WxOpenMaShowItemResult;
import me.chanjar.weixin.open.bean.result.WxOpenMaTesterListResult;
import me.chanjar.weixin.open.bean.result.WxQrcodeJumpRule;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 开放平台审计清零 Batch2：半屏小程序、二维码规则、直播、体验者与扫码关注（项 18~32, 52~53）单元测试.
 */
public class WxOpenAudit2Batch2EmbeddedQrcodeTesterTest {

  @Test
  public void testEmbeddedServicePaginationAndValidation() throws Exception {
    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class);
    WxOpenMaEmbeddedServiceImpl embedded = new WxOpenMaEmbeddedServiceImpl(maService);

    when(maService.get(eq(WxOpenMaEmbeddedService.API_GET_EMBEDDED_LIST + "?start=0&num=20"), eq(null)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"embedded_flag\":1,\"wxa_embedded_list\":[{\"appid\":\"wxemb1\",\"status\":\"2\"}]}");
    WxOpenMaEmbeddedListResult listRes = embedded.getEmbeddedList(-1, 20);
    assertEquals(listRes.getEmbeddedFlag(), Integer.valueOf(1));
    assertEquals(roundTripSerialize(listRes).getEmbeddedList().get(0).getAppId(), "wxemb1");

    when(maService.get(eq(WxOpenMaEmbeddedService.API_GET_OWN_LIST + "?start=0&num=1000"), eq(null)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"embedded_flag\":0,\"wxa_embedded_list\":[]}");
    assertEquals(embedded.getOwnList(null, 2000).getEmbeddedFlag(), Integer.valueOf(0));

    when(maService.post(anyString(), any(JsonObject.class))).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    embedded.addEmbedded("wxemb1", "合作需要");
    embedded.deleteEmbedded("wxemb1");
    embedded.deleteAuthorizedEmbedded("wxemb1");
    embedded.setAuthorizedEmbedded(1);
    assertTrue(WxOpenMaEmbeddedService.class.getMethod("getEmbeddedList", Integer.class, Integer.class).isDefault());
  }

  @Test
  public void testQrcodeJumpLiveShowItemAndTesterSanitization() throws Exception {
    WxOpenMaServiceImpl maService = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);

    assertTrue(maService.isSensitiveRequest(WxOpenMaService.API_BIND_TESTER));
    assertTrue(maService.isSensitiveRequest(WxOpenMaService.API_UNBIND_TESTER));
    assertTrue(maService.isSensitiveRequest(WxOpenMaService.API_GET_TESTERLIST));
    assertTrue(maService.isSensitiveRequest(WxOpenMaService.API_QRCODE_JUMP_DOWNLOAD));

    // 二维码规则新增（含服务号 appid）、分页查询（total_count）、校验文件脱敏、带 appid 删除及发布
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}").when(maService).post(eq(WxOpenMaService.API_QRCODE_JUMP_ADD), anyString());
    WxQrcodeJumpRule rule = new WxQrcodeJumpRule();
    rule.setPrefix("https://mp.weixin.qq.com/q/123");
    rule.setAppId("wxsub1");
    rule.setPath("pages/index/index");
    rule.setIsEdit("0");
    assertTrue(maService.addQrcodeJump(rule).isSuccess());
    ArgumentCaptor<String> addBody = ArgumentCaptor.forClass(String.class);
    verify(maService).post(eq(WxOpenMaService.API_QRCODE_JUMP_ADD), addBody.capture());
    assertEquals(JsonParser.parseString(addBody.getValue()).getAsJsonObject().get("appid").getAsString(), "wxsub1");

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"rule_list\":[],\"total_count\":42,\"list_size\":0}")
      .when(maService).post(eq(WxOpenMaService.API_QRCODE_JUMP_GET), anyString());
    WxGetQrcodeJumpResult getJumpRes = maService.getQrcodeJump("wxsub1", 2, null, 1, 20);
    assertEquals(roundTripSerialize(getJumpRes).getTotalCount(), Integer.valueOf(42));

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"file_name\":\"qr.txt\",\"file_content\":\"secret-qr-content\"}")
      .when(maService).post(eq(WxOpenMaService.API_QRCODE_JUMP_DOWNLOAD), anyString());
    WxDownlooadQrcodeJumpResult dlJump = maService.downloadQrcodeJump();
    assertEquals(dlJump.getFileName(), "qr.txt");
    assertFalse(dlJump.toString().contains("secret-qr-content"));

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}").when(maService).post(eq(WxOpenMaService.API_QRCODE_JUMP_DELETE), anyString());
    assertTrue(maService.deleteQrcodeJump("https://mp.weixin.qq.com/q/123", "wxsub1").isSuccess());
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}").when(maService).post(eq(WxOpenMaService.API_QRCODE_JUMP_PUBLISH), anyString());
    assertTrue(maService.publishQrcodeJump("https://mp.weixin.qq.com/q/123").isSuccess());

    // 直播开通
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"action\":\"apply\"}")
      .when(maService).post(eq(WxOpenMaService.API_WX_APPLY_LIVE_INFO), anyString());
    WxOpenMaApplyLiveInfoResult liveRes = maService.applyLiveInfo();
    assertEquals(roundTripSerialize(liveRes).getAction(), "apply");

    // 体验者绑定/列表/解绑敏感字段脱敏与异常脱敏
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"userstr\":\"secret_userstr_1\"}")
      .when(maService).post(eq(WxOpenMaService.API_BIND_TESTER), anyString());
    WxOpenMaBindTesterResult bindRes = maService.bindTester("wx_user_1");
    assertEquals(bindRes.getUserstr(), "secret_userstr_1");
    assertFalse(bindRes.toString().contains("secret_userstr_1"));

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"members\":[{\"userstr\":\"secret_member_str\"}]}")
      .when(maService).post(eq(WxOpenMaService.API_GET_TESTERLIST), anyString());
    WxOpenMaTesterListResult testerList = maService.getTesterList();
    assertEquals(roundTripSerialize(testerList).getMembersList().get(0).getUserstr(), "secret_member_str");
    assertFalse(testerList.toString().contains("secret_member_str"));
    assertFalse(testerList.getMembersList().get(0).toString().contains("secret_member_str"));

    doThrow(new WxErrorException(new WxError(85004, "bad secret_userstr_1")))
      .when(maService).post(eq(WxOpenMaService.API_UNBIND_TESTER), anyString());
    try {
      maService.unbindTesterByUserStr("secret_userstr_1");
      fail("预期抛出脱敏异常");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 85004);
      assertFalse(e.getMessage().contains("secret_userstr_1"));
    }

    // 扫码关注公众号
    doReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"can_open\":1,\"is_open\":1,\"appid\":\"wxmp1\",\"nickname\":\"公众号\"}")
      .when(maService).get(WxOpenMaService.API_GET_SHOW_WXA_ITEM, null);
    WxOpenMaShowItemResult showItem = maService.getShowWxaItem();
    assertEquals(showItem.getAppid(), "wxmp1");

    doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}").when(maService).post(eq(WxOpenMaService.API_UPDATE_SHOW_WXA_ITEM), anyString());
    assertTrue(maService.updateShowWxaItem(0, null).isSuccess());
    ArgumentCaptor<String> updateShowBody = ArgumentCaptor.forClass(String.class);
    verify(maService).post(eq(WxOpenMaService.API_UPDATE_SHOW_WXA_ITEM), updateShowBody.capture());
    assertFalse(JsonParser.parseString(updateShowBody.getValue()).getAsJsonObject().has("appid"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testSetAuthorizedEmbeddedRejectsInvalidFlag() throws Exception {
    new WxOpenMaEmbeddedServiceImpl(mock(WxOpenMaServiceImpl.class)).setAuthorizedEmbedded(3);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testUpdateShowWxaItemRequiresAppIdWhenOpening() throws Exception {
    mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS).updateShowWxaItem(1, " ");
  }

  @SuppressWarnings("unchecked")
  private static <T> T roundTripSerialize(T obj) throws Exception {
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
      oos.writeObject(obj);
    }
    try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
      return (T) ois.readObject();
    }
  }
}
