package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaLiveGoodsService;
import cn.binarywang.wx.miniapp.api.WxMaLiveMemberService;
import cn.binarywang.wx.miniapp.api.WxMaLiveService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.live.WxMaAssistantResult;
import cn.binarywang.wx.miniapp.bean.live.WxMaCreateRoomResult;
import cn.binarywang.wx.miniapp.bean.live.WxMaLiveAssistantInfo;
import cn.binarywang.wx.miniapp.bean.live.WxMaLiveGoodInfo;
import cn.binarywang.wx.miniapp.bean.live.WxMaLiveResult;
import cn.binarywang.wx.miniapp.bean.live.WxMaLiveRoomInfo;
import cn.binarywang.wx.miniapp.bean.live.WxMaLiveSharedCode;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

/**
 * 小程序直播（#2~#37）与 BaseWxMaServiceImpl.isSensitiveRequest 查询串剥离离线审计单测.
 */
public class WxMaLiveBatch3AuditTest {

  @Test
  public void shouldHandleAll36LiveApisWithValidationEncodingAndMasking() throws Exception {
    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> queryRef = new AtomicReference<>();
    AtomicReference<String> bodyRef = new AtomicReference<>();
    AtomicReference<String> respRef = new AtomicReference<>("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxMaService maService = mock(WxMaService.class);
    when(maService.post(anyString(), any(JsonObject.class))).thenAnswer(inv -> {
      String url = inv.getArgument(0);
      JsonObject obj = inv.getArgument(1);
      String body = obj == null ? null : obj.toString();
      uriRef.set(url);
      bodyRef.set(body);
      if (body != null && body.contains("trigger_sanitize")) {
        throw new WxErrorException("POST错误 access_token=tok_live_secret");
      }
      return respRef.get();
    });
    when(maService.post(anyString(), nullable(String.class))).thenAnswer(inv -> {
      String url = inv.getArgument(0);
      String body = inv.getArgument(1);
      uriRef.set(url);
      bodyRef.set(body);
      if (body != null && body.contains("trigger_sanitize")) {
        throw new WxErrorException("POST错误 access_token=tok_live_secret");
      }
      if (body != null && body.contains("trigger_300036")) {
        WxError err = new WxError(300036, "need auth");
        err.setJson("{\"errcode\":300036,\"qrcode_url\":\"https://mp.weixin.qq.com/secret_qr\"}");
        throw new WxErrorException(err);
      }
      return respRef.get();
    });
    when(maService.get(anyString(), nullable(String.class))).thenAnswer(inv -> {
      String url = inv.getArgument(0);
      String query = inv.getArgument(1);
      uriRef.set(url);
      queryRef.set(query);
      if (query != null && query.contains("trigger_sanitize")) {
        throw new WxErrorException("GET错误 access_token=tok_live_secret");
      }
      return respRef.get();
    });

    // #2~#8, #12, #22 直播商品管理
    WxMaLiveGoodsService goods = new WxMaLiveGoodsServiceImpl(maService);
    WxMaLiveGoodInfo goodInfo = new WxMaLiveGoodInfo();
    goodInfo.setName("直播商品1");
    respRef.set("{\"errcode\":0,\"goodsId\":101,\"auditId\":202}");
    assertEquals(goods.addGoods(goodInfo).getGoodsId(), Integer.valueOf(101));
    assertTrue(uriRef.get().endsWith("/wxaapi/broadcast/goods/add"));
    assertTrue(goods.resetAudit(202, 101));
    assertTrue(uriRef.get().endsWith("/wxaapi/broadcast/goods/resetaudit"));
    assertEquals(goods.auditGoods(101), "202");
    assertTrue(uriRef.get().endsWith("/wxaapi/broadcast/goods/audit"));
    assertTrue(goods.deleteGoods(101));
    assertTrue(uriRef.get().endsWith("/wxaapi/broadcast/goods/delete"));
    assertTrue(goods.updateGoods(goodInfo));
    assertTrue(uriRef.get().endsWith("/wxaapi/broadcast/goods/update"));
    assertNotNull(goods.getGoodsWareHouse(Collections.singletonList(101)));
    assertTrue(uriRef.get().endsWith("/wxa/business/getgoodswarehouse"));

    respRef.set("{\"errcode\":0,\"total\":1,\"goods\":[{\"goodsId\":101,\"coverImgUrl\":\"https://img/1.png\",\"priceType\":1,\"thirdPartyTag\":2}]}");
    WxMaLiveResult approved = goods.getApprovedGoods(null, null, null);
    assertEquals(approved.getGoods().get(0).getGoodsId(), Integer.valueOf(101));
    assertTrue(uriRef.get().endsWith("/wxaapi/broadcast/goods/getapproved"));

    assertTrue(goods.setKey(Collections.singletonList("k1")));
    assertTrue(uriRef.get().endsWith("/wxaapi/broadcast/goods/setkey"));
    respRef.set("{\"errcode\":0,\"vendorGoodsKey\":[\"k1\"]}");
    assertEquals(goods.getKey().get(0), "k1");
    assertTrue(uriRef.get().endsWith("/wxaapi/broadcast/goods/getkey"));

    expectThrows(WxErrorException.class, () -> goods.addGoods(null));
    expectThrows(WxErrorException.class, () -> goods.resetAudit(null, 1));
    expectThrows(WxErrorException.class, () -> goods.auditGoods(null));
    expectThrows(WxErrorException.class, () -> goods.deleteGoods(null));
    expectThrows(WxErrorException.class, () -> goods.updateGoods(null));
    expectThrows(WxErrorException.class, () -> goods.getGoodsWareHouse(null));
    expectThrows(WxErrorException.class, () -> goods.setKey(null));

    // #9~#11 直播角色管理（含 null 安全与 keyword URL 编码）
    WxMaLiveMemberService member = new WxMaLiveMemberServiceImpl(maService);
    respRef.set("{\"errcode\":0}");
    assertNotNull(member.addRole("wx_user_1", 1));
    assertTrue(uriRef.get().endsWith("/wxaapi/broadcast/role/addrole"));
    assertNotNull(member.deleteRole("wx_user_1", 1));
    assertTrue(uriRef.get().endsWith("/wxaapi/broadcast/role/deleterole"));

    respRef.set("{\"errcode\":0,\"list\":[{\"headingimg\":\"h\"}]}");
    JsonArray roleList = member.listByRole(null, null, null, "张三 & 1");
    assertEquals(roleList.size(), 1);
    assertTrue(uriRef.get().endsWith("/wxaapi/broadcast/role/getrolelist"));
    assertEquals(queryRef.get(), "keyword=%E5%BC%A0%E4%B8%89+%26+1");

    expectThrows(WxErrorException.class, () -> member.addRole(" ", 1));
    expectThrows(WxErrorException.class, () -> member.deleteRole(null, 1));
    WxErrorException roleErr = expectThrows(WxErrorException.class, () -> member.addRole("trigger_sanitize", 1));
    assertFalse(roleErr.getMessage().contains("tok_live_secret"));

    // #13~#37 直播间管理
    WxMaLiveService live = new WxMaLiveServiceImpl(maService);
    WxMaLiveRoomInfo roomInfo = new WxMaLiveRoomInfo();
    roomInfo.setName("直播间1");
    roomInfo.setAnchorWechat("anchor_wx_secret");
    roomInfo.setSubAnchorWechat("sub_wx_secret");
    roomInfo.setCreaterWechat("creater_wx_secret");
    assertFalse(roomInfo.toString().contains("anchor_wx_secret"));
    assertFalse(roomInfo.toString().contains("sub_wx_secret"));
    assertFalse(roomInfo.toString().contains("creater_wx_secret"));

    respRef.set("{\"errcode\":0,\"roomId\":99}");
    assertEquals(live.createRoom(roomInfo).getRoomId(), Integer.valueOf(99));
    assertTrue(uriRef.get().endsWith("/wxaapi/broadcast/room/create"));

    WxMaLiveRoomInfo authRoom = new WxMaLiveRoomInfo();
    authRoom.setName("trigger_300036");
    WxMaCreateRoomResult qrRes = live.createRoom(authRoom);
    assertEquals(qrRes.getQrcodeUrl(), "https://mp.weixin.qq.com/secret_qr");
    assertFalse(qrRes.toString().contains("secret_qr"));

    respRef.set("{\"errcode\":0}");
    assertTrue(live.editRoom(roomInfo));
    assertTrue(live.deleteRoom(99));
    assertTrue(live.addGoodsToRoom(99, Collections.singletonList(101)));
    assertTrue(live.updatefeedpublic(99, 1));
    assertTrue(live.updatereplay(99, 0));
    assertTrue(live.updatekf(99, 0));
    assertTrue(live.updatecomment(99, 0));
    assertTrue(live.onsale(99, 101, 1));
    assertTrue(live.deleteInRoom(99, 101));
    assertTrue(live.push(99, 101));
    assertTrue(live.sort(99, Collections.singletonList(Collections.singletonMap("goodsId", "101"))));

    respRef.set("{\"errcode\":0,\"url\":\"https://video.example/1.mp4\"}");
    assertEquals(live.getVideo(99, 101), "https://video.example/1.mp4");

    respRef.set("{\"errcode\":0,\"pushAddr\":\"rtmp://push.example/secret_key\"}");
    assertEquals(live.getPushUrl(99), "rtmp://push.example/secret_key");
    assertEquals(queryRef.get(), "roomId=99");

    respRef.set("{\"errcode\":0,\"cdnUrl\":\"https://cdn.example/secret_qr\",\"pagePath\":\"pages/live\",\"posterUrl\":\"https://poster.example/secret_p\"}");
    WxMaLiveSharedCode shared = live.getSharedCode(99, "a=1&b=2 3");
    assertEquals(queryRef.get(), "roomId=99&params=a%3D1%26b%3D2+3");
    assertFalse(shared.toString().contains("secret_qr"));
    assertFalse(shared.toString().contains("secret_p"));

    WxMaLiveAssistantInfo assistantInfo = new WxMaLiveAssistantInfo();
    assistantInfo.setUsername("asst_wx_secret");
    assistantInfo.setAlias("asst_alias_secret");
    assistantInfo.setOpenid("asst_op_secret");
    assertFalse(assistantInfo.toString().contains("asst_wx_secret"));
    assertFalse(assistantInfo.toString().contains("asst_op_secret"));

    respRef.set("{\"errcode\":0}");
    assertTrue(live.addAssistant(99, Collections.singletonList(assistantInfo)));
    assertTrue(live.modifyAssistant(99, "u1", "nick1"));
    assertTrue(live.removeAssistant(99, "u1"));
    respRef.set("{\"errcode\":0,\"list\":[{\"alias\":\"al_secret\",\"openid\":\"op_secret\"}]}");
    WxMaAssistantResult.Assistant asst = live.getAssistantList(99).get(0);
    assertEquals(asst.getOpenid(), "op_secret");
    assertFalse(asst.toString().contains("al_secret"));
    assertFalse(asst.toString().contains("op_secret"));

    respRef.set("{\"errcode\":0}");
    assertTrue(live.addSubanchor(99, "sub_u"));
    assertTrue(live.modifySubanchor(99, "sub_u"));
    assertTrue(live.deleteSubanchor(99));
    respRef.set("{\"errcode\":0,\"username\":\"sub_u\"}");
    assertEquals(live.getSubanchor(99), "sub_u");

    respRef.set("{\"errcode\":0,\"total\":1,\"room_info\":[{\"roomid\":99,\"anchor_wechat\":\"anch_secret\",\"creater_openid\":\"cr_op_secret\"}],"
      + "\"live_replay\":[{\"media_url\":\"https://replay.example/secret_video\"}]}");
    WxMaLiveResult liveInfoRes = live.getLiveInfo(0, 10);
    assertFalse(liveInfoRes.toString().contains("anch_secret"));
    assertFalse(liveInfoRes.toString().contains("cr_op_secret"));
    assertFalse(liveInfoRes.toString().contains("secret_video"));
    assertNotNull(live.getLiveReplay(99, 0, 10));

    expectThrows(WxErrorException.class, () -> live.createRoom(null));
    expectThrows(WxErrorException.class, () -> live.getPushUrl(null));
    expectThrows(WxErrorException.class, () -> live.getSharedCode(null, "a=1"));
    expectThrows(WxErrorException.class, () -> live.modifyAssistant(99, " ", "nick"));
    expectThrows(WxErrorException.class, () -> live.deleteSubanchor(null));
    // 触发脱敏分支
    WxErrorException liveSan = expectThrows(WxErrorException.class, () -> live.addSubanchor(99, "trigger_sanitize"));
    assertFalse(liveSan.getMessage().contains("tok_live_secret"));

    // P2: BaseWxMaServiceImpl.isSensitiveRequest 统一剥离 ? 查询串与直播敏感路由覆盖
    WxMaServiceHttpClientImpl sensitiveCheck = new WxMaServiceHttpClientImpl();
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/tcb/getqcloudtoken?access_token=t"));
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/tcb/databasequery?access_token=t"));
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/wxa/msg_sec_check?access_token=t"));
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/wxa/business/getliveinfo?access_token=t"));
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/wxa/business/getgoodswarehouse?access_token=t"));
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/wxaapi/broadcast/room/getpushurl?access_token=t"));
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/wxaapi/broadcast/role/getrolelist?access_token=t"));
  }
}
