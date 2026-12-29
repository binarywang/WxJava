package cn.binarywang.wx.miniapp.api.impl;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertSame;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.redpacketcover.WxMaRedPacketCoverUrlResult;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

/** {@link WxMaRedPacketCoverServiceImpl} 单元测试。 */
public class WxMaRedPacketCoverServiceImplTest {

  private static final String COVER_URL =
      "https://api.weixin.qq.com/redpacketcover/wxapp/cover_url/get_by_token";

  @Test
  public void testGetRedPacketCoverUrl() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(COVER_URL, "{\"openid\":\"user-openid\",\"ctoken\":\"secret-ctoken\"}"))
        .thenReturn(
            "{\"data\":{\"url\":\"https://cover.weixin.qq.com/receive?token=1\"},"
                + "\"errcode\":0,\"errmsg\":\"success\"}");

    WxMaRedPacketCoverUrlResult result =
        new WxMaRedPacketCoverServiceImpl(service)
            .getRedPacketCoverUrl("user-openid", "secret-ctoken");
    assertNotNull(result.getData());
    assertEquals(result.getData().getUrl(), "https://cover.weixin.qq.com/receive?token=1");
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(COVER_URL));
  }

  @Test
  public void testGetRedPacketCoverUrlErrorSanitized() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(COVER_URL), anyString()))
        .thenReturn("{\"errcode\":9600004,\"errmsg\":\"ctoken secret-ctoken 错误\"}");
    try {
      new WxMaRedPacketCoverServiceImpl(service)
          .getRedPacketCoverUrl("user-openid", "secret-ctoken");
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 9600004);
      assertFalse(e.getMessage().contains("secret-ctoken"));
    }
  }

  @Test
  public void testServiceInstanceCached() {
    WxMaServiceImpl service = new WxMaServiceImpl();
    assertSame(service.getRedPacketCoverService(), service.getRedPacketCoverService());
  }
}
