package example;

import cn.binarywang.wx.miniapp.api.WxMaSecurityService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.impl.WxMaSecurityServiceImpl;
import cn.binarywang.wx.miniapp.bean.security.WxMaMsgSecCheckCheckRequest;
import cn.binarywang.wx.miniapp.bean.security.WxMaMsgSecCheckCheckResponse;
import example.Drafts.Decision;
import example.Drafts.Snapshot;
import me.chanjar.weixin.common.error.WxErrorException;

import static cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants.SecCheck.MSG_SEC_CHECK_URL;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class ModerationAcceptance {
  private static final Snapshot FIRST = new Snapshot("author", 1, " 原文 A ");
  private static final Snapshot SECOND = new Snapshot("another", 2, "新内容");
  private static final String PASS = "{\"errcode\":0,\"result\":{\"suggest\":\"pass\"}}";
  private final WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
  private final WxErrorException timeout = new WxErrorException("mock");
  private final Drafts drafts;
  private int calls;

  private ModerationAcceptance(Snapshot draft) {
    drafts = new Drafts("app", "session", "draft", draft);
    when(wx.getWxMaConfig().getAppid()).thenReturn("app");
  }

  private boolean submit() throws WxErrorException {
    return ModerationAdapter.submit(wx, drafts, "session", "draft");
  }

  private void reject(String app, String session, String id, int loads) throws WxErrorException {
    when(wx.getWxMaConfig().getAppid()).thenReturn(app);
    WxMaSecurityService api = wx.getSecurityService();
    assertFalse(ModerationAdapter.submit(wx, drafts, session, id));
    assertEquals(drafts.loads, loads);
    assertEquals(drafts.writes, 0);
    verifyNoInteractions(api);
  }

  private void check(String json, Decision expected, boolean edit) throws Exception {
    Snapshot original = drafts.current;
    when(wx.getSecurityService()).thenReturn(new WxMaSecurityServiceImpl(wx));
    when(wx.post(anyString(), any(WxMaMsgSecCheckCheckRequest.class))).thenAnswer(call -> {
      calls++;
      assertEquals(drafts.loads, 1);
      assertEquals(drafts.writes, 0);
      assertEquals((String) call.getArgument(0), MSG_SEC_CHECK_URL);
      WxMaMsgSecCheckCheckRequest request = call.getArgument(1);
      assertEquals(request.getVersion(), "2");
      assertEquals(request.getOpenid(), original.openId);
      assertEquals(request.getContent(), original.text);
      assertEquals(request.getScene(), original.scene);
      if (edit) {
        drafts.current = SECOND;
      }
      if (json == null) {
        throw timeout;
      }
      return json;
    });
    if (json == null) {
      assertSame(expectThrows(WxErrorException.class, this::submit), timeout);
    } else {
      assertEquals(submit(), !edit && expected == Decision.PUBLISHED);
    }
    assertEquals(drafts.decision, edit ? null : expected);
    if (!edit && expected != null) {
      assertFalse(submit());
    }
    assertEquals(drafts.writes, expected == null ? 0 : 1);
    assertEquals(calls, 1);
  }

  private static void incomplete(Integer code, boolean missing) throws WxErrorException {
    ModerationAcceptance trial = new ModerationAcceptance(FIRST);
    WxMaMsgSecCheckCheckResponse response = WxMaMsgSecCheckCheckResponse.builder()
        .result(WxMaMsgSecCheckCheckResponse.ResultBean.builder().suggest("pass").build()).build();
    response.setErrcode(code);
    WxMaSecurityService api = trial.wx.getSecurityService();
    when(api.checkMessage(any(WxMaMsgSecCheckCheckRequest.class))).thenReturn(missing ? null : response);
    assertFalse(trial.submit());
    verify(api).checkMessage(any(WxMaMsgSecCheckCheckRequest.class));
    assertEquals(trial.drafts.writes, 0);
  }

  public static void main(String[] args) throws Exception {
    new ModerationAcceptance(FIRST).check(PASS, Decision.PUBLISHED, false);
    new ModerationAcceptance(FIRST).check(PASS, Decision.PUBLISHED, true);
    new ModerationAcceptance(SECOND).check("{\"errcode\":0,\"result\":{\"suggest\":\"review\"}}", Decision.REVIEW, false);
    new ModerationAcceptance(FIRST).check("{\"errcode\":0,\"result\":{\"suggest\":\"risky\"},"
        + "\"detail\":[{\"suggest\":\"pass\"}]}", Decision.REJECTED, false);
    new ModerationAcceptance(FIRST).check(null, null, false);
    for (String result : new String[]{"null", "{}", "{\"suggest\":\"PASS\"}", "{\"suggest\":\"unknown\"}"}) {
      new ModerationAcceptance(FIRST).check("{\"errcode\":0,\"result\":" + result + "}", null, false);
    }
    ModerationAcceptance error = new ModerationAcceptance(FIRST);
    when(error.wx.getSecurityService()).thenReturn(new WxMaSecurityServiceImpl(error.wx));
    when(error.wx.post(eq(MSG_SEC_CHECK_URL), any(WxMaMsgSecCheckCheckRequest.class)))
        .thenReturn(PASS.replace(":0", ":1"));
    assertThrows(WxErrorException.class, error::submit);
    assertEquals(error.drafts.writes, 0);
    verify(error.wx).post(eq(MSG_SEC_CHECK_URL), any(WxMaMsgSecCheckCheckRequest.class));
    incomplete(null, true);
    incomplete(null, false);
    incomplete(1, false);
    new ModerationAcceptance(FIRST).reject("other", "session", "draft", 1);
    new ModerationAcceptance(FIRST).reject("app", "other", "draft", 1);
    new ModerationAcceptance(FIRST).reject("app", "session", "other", 1);
    for (String blank : new String[]{null, "", " "}) {
      new ModerationAcceptance(FIRST).reject(blank, "session", "draft", 0);
      new ModerationAcceptance(FIRST).reject("app", blank, "draft", 0);
      new ModerationAcceptance(FIRST).reject("app", "session", blank, 0);
      new ModerationAcceptance(new Snapshot(blank, 1, "text")).reject("app", "session", "draft", 1);
      new ModerationAcceptance(new Snapshot("user", 1, blank)).reject("app", "session", "draft", 1);
    }
    for (Integer scene : new Integer[]{null, 0, 3}) {
      new ModerationAcceptance(new Snapshot("user", scene, "text")).reject("app", "session", "draft", 1);
    }
  }
}
