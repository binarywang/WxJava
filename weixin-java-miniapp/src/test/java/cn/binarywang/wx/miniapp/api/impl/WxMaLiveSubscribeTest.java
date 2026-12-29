package cn.binarywang.wx.miniapp.api.impl;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.live.WxMaLiveFollowersResult;
import cn.binarywang.wx.miniapp.bean.live.WxMaLivePushMessageResult;
import com.google.gson.JsonObject;
import java.util.Arrays;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

/** 直播长期订阅管理接口单元测试。 */
public class WxMaLiveSubscribeTest {

  private static final String PUSH_MESSAGE_URL =
      "https://api.weixin.qq.com/wxa/business/push_message";
  private static final String GET_FOLLOWERS_URL =
      "https://api.weixin.qq.com/wxa/business/get_wxa_followers";

  @Test
  public void testPushMessage() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(PUSH_MESSAGE_URL), anyString()))
        .thenReturn("{\"message_id\":\"msg_123456\",\"errcode\":0,\"errmsg\":\"ok\"}");

    WxMaLivePushMessageResult result =
        new WxMaLiveServiceImpl(service).pushMessage(1001, Arrays.asList("openid1", "openid2"));
    assertEquals(result.getMessageId(), "msg_123456");
    assertEquals(result.getErrcode().intValue(), 0);
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(PUSH_MESSAGE_URL));

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(PUSH_MESSAGE_URL), captor.capture());
    JsonObject sent = GsonParser.parse(captor.getValue());
    assertEquals(sent.get("room_id").getAsInt(), 1001);
    assertEquals(sent.getAsJsonArray("user_openid").size(), 2);
    assertEquals(sent.getAsJsonArray("user_openid").get(0).getAsString(), "openid1");
  }

  @Test
  public void testPushMessageErrorSanitized() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(PUSH_MESSAGE_URL), anyString()))
        .thenReturn("{\"errcode\":9410006,\"errmsg\":\"openid1 所在直播间非直播中状态\"}");
    try {
      new WxMaLiveServiceImpl(service)
          .pushMessage(1001, Arrays.asList("openid1", "openid2"));
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 9410006);
      assertFalse(e.getMessage().contains("openid1"));
    }
  }

  @Test
  public void testGetFollowersFirstAndNextPage() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(GET_FOLLOWERS_URL), anyString()))
        .thenReturn(
            "{\"errcode\":0,\"errmsg\":\"ok\",\"page_break\":12345,"
                + "\"followers\":[{\"openid\":\"follower-1\",\"subscribe_time\":1700000000,"
                + "\"room_id\":1001,\"room_status\":101}]}");

    WxMaLiveFollowersResult firstPage = new WxMaLiveServiceImpl(service).getFollowers(null, null);
    assertEquals(firstPage.getPageBreak().longValue(), 12345L);
    assertEquals(firstPage.getFollowers().size(), 1);
    assertEquals(firstPage.getFollowers().get(0).getOpenid(), "follower-1");
    assertEquals(firstPage.getFollowers().get(0).getSubscribeTime().longValue(), 1700000000L);
    assertEquals(firstPage.getFollowers().get(0).getRoomId().intValue(), 1001);
    assertEquals(firstPage.getFollowers().get(0).getRoomStatus().intValue(), 101);
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(GET_FOLLOWERS_URL));

    new WxMaLiveServiceImpl(service).getFollowers(200, 12345L);
    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(service, org.mockito.Mockito.times(2)).post(eq(GET_FOLLOWERS_URL), captor.capture());
    assertEquals(captor.getAllValues().get(0), "{}");
    JsonObject nextBody = GsonParser.parse(captor.getAllValues().get(1));
    assertEquals(nextBody.get("limit").getAsInt(), 200);
    assertEquals(nextBody.get("page_break").getAsLong(), 12345L);
  }

  @Test
  public void testGetFollowersErrorSanitized() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(GET_FOLLOWERS_URL), anyString()))
        .thenReturn("{\"errcode\":40001,\"errmsg\":\"invalid follower-secret\"}");
    try {
      new WxMaLiveServiceImpl(service).getFollowers(200, 0L);
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40001);
      assertFalse(e.getMessage().contains("follower-secret"));
    }
  }
}
