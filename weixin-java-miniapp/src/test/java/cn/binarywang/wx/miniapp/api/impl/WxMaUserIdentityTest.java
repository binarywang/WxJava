package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaCheckEncryptedDataResult;
import cn.binarywang.wx.miniapp.bean.WxMaPluginOpenPidResult;
import cn.binarywang.wx.miniapp.bean.WxMaSoterSignatureResult;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

public class WxMaUserIdentityTest {

  @Test
  public void exchangesPluginLoginCodeOnce() throws Exception {
    WxMaService service = mock(WxMaService.class);
    String url = "https://api.weixin.qq.com/wxa/getpluginopenpid";
    when(service.post(url, "{\"code\":\"plugin-code\"}"))
      .thenReturn("{\"errcode\":0,\"openpid\":\"plugin-user\"}")
      .thenReturn("{\"errcode\":40029,\"errmsg\":\"invalid code\"}");
    WxMaUserServiceImpl users = new WxMaUserServiceImpl(service);
    WxMaPluginOpenPidResult result = users.getPluginOpenPid("plugin-code");
    assertEquals(result.getOpenPid(), "plugin-user");
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(url));
    try {
      users.getPluginOpenPid("plugin-code");
      fail("Expected expired code");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40029);
    }
  }

  @Test
  public void readsDocumentedVaildSpellingAndPreservesInvalidResult() throws Exception {
    WxMaService service = mock(WxMaService.class);
    String url = "https://api.weixin.qq.com/wxa/business/checkencryptedmsg";
    String hash = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
    when(service.post(url, "{\"encrypted_msg_hash\":\"" + hash + "\"}"))
      .thenReturn("{\"errcode\":0,\"vaild\":true,\"create_time\":3000000000}")
      .thenReturn("{\"errcode\":0,\"valid\":false}");
    WxMaUserServiceImpl users = new WxMaUserServiceImpl(service);
    WxMaCheckEncryptedDataResult result = users.checkEncryptedData(hash);
    assertTrue(result.getValid());
    assertEquals(result.getCreateTime().longValue(), 3000000000L);
    assertFalse(users.checkEncryptedData(hash).getValid());
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(url));
  }

  @Test
  public void sendsOriginalSoterJsonAsStringWithoutReformatting() throws Exception {
    WxMaService service = mock(WxMaService.class);
    String url = "https://api.weixin.qq.com/cgi-bin/soter/verify_signature";
    String body = "{\"openid\":\"test-user\",\"json_string\":\"{ \\\"key\\\" : 1 }\",\"json_signature\":\"sig\"}";
    when(service.post(url, body)).thenReturn("{\"errcode\":0,\"is_ok\":false}");
    WxMaSoterSignatureResult result = new WxMaUserServiceImpl(service)
      .verifySoterSignature("test-user", "{ \"key\" : 1 }", "sig");
    assertFalse(result.getOk());
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(url));
  }
}
