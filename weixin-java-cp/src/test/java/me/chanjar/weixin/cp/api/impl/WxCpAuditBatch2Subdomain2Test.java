package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.bean.menu.WxMenu;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.HttpClientType;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.RequestHttp;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpAgent;
import me.chanjar.weixin.cp.bean.WxCpChat;
import me.chanjar.weixin.cp.bean.WxCpOauth2UserInfo;
import me.chanjar.weixin.cp.bean.WxCpUserDetail;
import me.chanjar.weixin.cp.bean.media.MediaUploadByUrlReq;
import me.chanjar.weixin.cp.bean.media.MediaUploadByUrlResult;
import me.chanjar.weixin.cp.bean.message.WxCpSchoolContactMessageSendResult;
import me.chanjar.weixin.cp.bean.workbench.WxCpSecondVerificationInfo;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.File;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 第二批企业微信路径审计子域2（身份验证/消息推送与群聊/应用与菜单/素材管理）离线单元测试.
 */
public class WxCpAuditBatch2Subdomain2Test {
  private WxCpService cpService;
  private WxCpOAuth2ServiceImpl oauth2Service;
  private WxCpChatServiceImpl chatService;
  private WxCpMessageServiceImpl messageService;
  private WxCpTaskCardServiceImpl taskCardService;
  private WxCpMenuServiceImpl menuService;
  private WxCpMediaServiceImpl mediaService;
  private WxCpAgentWorkBenchServiceImpl workBenchService;

  @BeforeMethod
  public void setUp() {
    cpService = mock(WxCpService.class);
    RequestHttp requestHttp = mock(RequestHttp.class);
    when(requestHttp.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(cpService.getRequestHttp()).thenReturn(requestHttp);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cpService.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(invocation -> "https://api.test" + invocation.getArgument(0));
    when(config.getAgentId()).thenReturn(100001L);
    oauth2Service = new WxCpOAuth2ServiceImpl(cpService);
    chatService = new WxCpChatServiceImpl(cpService);
    messageService = new WxCpMessageServiceImpl(cpService);
    taskCardService = new WxCpTaskCardServiceImpl(cpService);
    menuService = new WxCpMenuServiceImpl(cpService);
    mediaService = new WxCpMediaServiceImpl(cpService);
    workBenchService = new WxCpAgentWorkBenchServiceImpl(cpService);
  }

  @Test
  public void testOAuth2UserDocTicketEncodingAndTfaInfoUserIdMapping() throws Exception {
    when(cpService.get(anyString(), isNull())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"userid\":\"secret_uid\",\"user_ticket\":\"secret_ut\","
        + "\"user_doc_ticket\":\"secret_doc_ticket\"}");

    WxCpOauth2UserInfo info = oauth2Service.getUserInfo(100001L, "c+1/2");
    verify(cpService).get(eq("https://api.test/cgi-bin/user/getuserinfo?code=c%2B1%2F2&agentid=100001"), isNull());
    assertEquals(info.getUserDocTicket(), "secret_doc_ticket");
    assertFalse(info.toString().contains("secret_uid"));
    assertFalse(info.toString().contains("secret_doc_ticket"));

    WxCpOauth2UserInfo legacy = new WxCpOauth2UserInfo("oid", "dev", "uid", "ut", "1800", "ext", "par", "stu");
    assertEquals(legacy.getExternalUserId(), "ext");

    when(cpService.post(anyString(), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"userid\":\"secret_tfa_uid\",\"tfa_code\":\"secret_tfa_code\"}");
    WxCpSecondVerificationInfo tfa = oauth2Service.getTfaInfo("code_1");
    assertEquals(tfa.getUserId(), "secret_tfa_uid");
    assertEquals(tfa.getTfaCode(), "secret_tfa_code");
    assertFalse(tfa.toString().contains("secret_tfa_uid"));
    assertFalse(tfa.toString().contains("secret_tfa_code"));

    try {
      oauth2Service.getUserInfo(null, "code");
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }
    try {
      oauth2Service.getUserDetail(" ");
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }

    when(cpService.post(anyString(), anyString()))
      .thenThrow(new WxErrorException(new WxError(40001, "leak_tfa_code_abc")));
    try {
      oauth2Service.getTfaInfo("code_2");
      fail("Expected WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40001);
      assertFalse(e.getMessage().contains("leak_tfa_code_abc"));
    }
  }

  @Test
  public void testChatTypeEncodingValidationAndMessageRecall() throws Exception {
    when(cpService.get(anyString(), isNull())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"chat_info\":{\"chatid\":\"c1\",\"name\":\"家校群\","
        + "\"owner\":\"secret_owner\",\"userlist\":[\"secret_u1\",\"secret_u2\"],\"chat_type\":1}}");

    WxCpChat chat = chatService.get("chat+1/a");
    verify(cpService).get(eq("https://api.test/cgi-bin/appchat/get?chatid=chat%2B1%2Fa"), isNull());
    assertEquals(chat.getChatType(), Integer.valueOf(1));
    assertFalse(chat.toString().contains("secret_owner"));
    assertFalse(chat.toString().contains("secret_u1"));

    JsonObject serialized = GsonParser.parse(me.chanjar.weixin.cp.util.json.WxCpGsonBuilder.create().toJson(chat));
    assertEquals(serialized.get("chat_type").getAsInt(), 1);

    try {
      chatService.create("群", "o1", Collections.emptyList(), null);
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }
    try {
      messageService.recall(" ");
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }
    try {
      taskCardService.updateTemplateCardButton(null, null, null, 0, " ", "已读");
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testMenuMediaAndWorkBenchValidationEncoding() throws Exception {
    try {
      menuService.get(null);
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }
    try {
      menuService.create(100001L, (WxMenu) null);
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }
    try {
      workBenchService.getWorkBenchData(100001L, " ");
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }

    mediaService.download("media+id/1");
    verify(cpService).execute(any(RequestExecutor.class),
      eq("https://api.test/cgi-bin/media/get"), eq("media_id=media%2Bid%2F1"));

    try {
      mediaService.uploadByUrl(" ");
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }
    try {
      mediaService.uploadImg(null);
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }
  }

  @Test
  public void testSubdomain2BeansSerializableAndDesensitizedToString() {
    WxCpUserDetail detail = new WxCpUserDetail();
    detail.setUserId("secret_detail_uid");
    detail.setMobile("13800138000");
    detail.setEmail("secret_detail@example.com");
    assertFalse(detail.toString().contains("secret_detail_uid"));
    assertFalse(detail.toString().contains("13800138000"));

    WxCpAgent agent = new WxCpAgent();
    WxCpAgent.Users users = new WxCpAgent.Users();
    WxCpAgent.User u = new WxCpAgent.User();
    u.setUserId("secret_agent_uid");
    users.setUsers(Collections.singletonList(u));
    agent.setAllowUserInfos(users);
    agent.setAllowParties(new WxCpAgent.Parties());
    agent.setAllowTags(new WxCpAgent.Tags());
    assertTrue(agent.getAllowParties() instanceof Serializable);
    assertTrue(agent.getAllowTags() instanceof Serializable);
    assertFalse(agent.toString().contains("secret_agent_uid"));
    assertFalse(users.toString().contains("secret_agent_uid"));
    assertFalse(u.toString().contains("secret_agent_uid"));

    WxCpSchoolContactMessageSendResult schoolSendResult = new WxCpSchoolContactMessageSendResult();
    schoolSendResult.setInvalidParentUserId(new String[]{"secret_par"});
    schoolSendResult.setInvalidStudentUserId(new String[]{"secret_stu"});
    assertFalse(schoolSendResult.toString().contains("secret_par"));
    assertFalse(schoolSendResult.toString().contains("secret_stu"));

    MediaUploadByUrlReq req = new MediaUploadByUrlReq();
    req.setUrl("https://cdn.secret/video.mp4?sign=xyz");
    assertTrue(req instanceof Serializable);
    assertFalse(req.toString().contains("cdn.secret"));

    MediaUploadByUrlResult res = new MediaUploadByUrlResult();
    MediaUploadByUrlResult.Detail d = new MediaUploadByUrlResult.Detail();
    d.setMediaId("media_1");
    res.setDetail(d);
    assertNotNull(res.getDetail());
    assertTrue(d instanceof Serializable);
  }
}
