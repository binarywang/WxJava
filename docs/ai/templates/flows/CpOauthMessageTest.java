package example.wxjava;

import example.wxjava.CpMessageService.Notification;
import example.wxjava.CpMessageService.Outcome;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpOauth2UserInfo;
import me.chanjar.weixin.cp.bean.message.WxCpMessage;
import me.chanjar.weixin.cp.bean.message.WxCpMessageSendResult;
import me.chanjar.weixin.cp.config.impl.WxCpDefaultConfigImpl;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import java.net.URI;
import java.security.Principal;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.testng.Assert.*;

/** One browser, one authorized operator and one pending event addressed to a different member. */
public class CpOauthMessageTest {
  private static final class Host implements CpOauthService.Sessions, CpMessageService.Deliveries {
    final WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    final WxCpDefaultConfigImpl config = new WxCpDefaultConfigImpl();
    final MockHttpSession browser = new MockHttpSession();
    final Notification event = new Notification("claim", "recipient", "notice");
    final MockMvc mvc;
    String state;
    Principal operator;
    boolean claimed;
    Outcome outcome;

    Host() throws Exception {
      config.setCorpId("corp");
      config.setAgentId(7);
      when(wx.getWxCpConfigStorage()).thenReturn(config);
      when(wx.getOauth2Service().buildAuthorizationUrl(anyString(), anyString()))
          .thenReturn("https://example.org/authorize");
      when(wx.getOauth2Service().getUserInfo("ticket")).thenReturn(new WxCpOauth2UserInfo().setUserId("staff"));
      mvc = MockMvcBuilders.standaloneSetup(new CpOauthController(new CpOauthService(wx, this)),
          new CpMessageController(new CpMessageService(wx, this))).build();
      mvc.perform(get("/wechat/cp/login").session(browser)).andExpect(status().isFound());
      assertNotNull(state);
    }

    @Override
    public URI callback(String corpId, Long agentId) {
      return URI.create("https://example.org/wechat/cp/callback");
    }

    @Override
    public void save(String corpId, Long agentId, String session, String value, int seconds) {
      assertEquals(corpId, "corp");
      assertEquals(agentId.longValue(), 7L);
      assertEquals(session, browser.getId());
      state = value;
    }

    @Override
    public boolean consumeState(String corpId, Long agentId, String session, String value) {
      if (!"corp".equals(corpId) || !Long.valueOf(7).equals(agentId)
          || !browser.getId().equals(session) || !value.equals(state)) {
        return false;
      }
      state = null;
      return true;
    }

    @Override
    public boolean signIn(String session, String corpId, Long agentId, String userId) {
      if (!browser.getId().equals(session) || !"corp".equals(corpId)
          || !Long.valueOf(7).equals(agentId) || !"staff".equals(userId)) {
        return false;
      }
      browser.changeSessionId();
      operator = () -> "local-user";
      return true;
    }

    @Override
    public synchronized Notification claim(String user, String corpId, Long agentId, String eventId) {
      if (claimed || !"local-user".equals(user) || !"corp".equals(corpId)
          || !Long.valueOf(7).equals(agentId) || !"event".equals(eventId)) {
        return null;
      }
      claimed = true;
      return event;
    }

    @Override
    public void record(Notification notification, Outcome result) {
      assertSame(notification, event);
      outcome = result;
    }

    void complete(MockHttpSession session, String value, int expected) throws Exception {
      mvc.perform(get("/wechat/cp/callback").session(session).param("state", value).param("code", "ticket"))
          .andExpect(status().is(expected));
      verify(wx, never()).getMessageService();
    }

    void submit(int expected) throws Exception {
      MockHttpServletRequestBuilder request = post("/wechat/cp/events/event/send").session(browser)
          .param("userId", "@all").param("text", "ignored");
      if (operator != null) {
        request.principal(operator);
      }
      mvc.perform(request).andExpect(status().is(expected)).andExpect(content().string(""));
    }
  }

  @Test
  public void sendServerEventOnceAfterLogin() throws Exception {
    Host host = new Host();
    String state = host.state;
    host.complete(host.browser, state, 302);
    host.complete(host.browser, state, 400);
    verify(host.wx.getOauth2Service()).getUserInfo("ticket");
    WxCpMessageSendResult result = new WxCpMessageSendResult();
    result.setErrCode(0);
    when(host.wx.getMessageService().send(any(WxCpMessage.class))).thenReturn(result);
    host.submit(202);
    host.submit(409);
    ArgumentCaptor<WxCpMessage> sent = ArgumentCaptor.forClass(WxCpMessage.class);
    verify(host.wx.getMessageService()).send(sent.capture());
    assertEquals(sent.getValue().getToUser(), "recipient");
    assertEquals(sent.getValue().getContent(), "notice");
    assertEquals(host.outcome, Outcome.ACCEPTED);
  }

  @Test
  public void foreignBrowserCannotAuthorizeDelivery() throws Exception {
    Host host = new Host();
    host.complete(new MockHttpSession(), host.state, 400);
    host.submit(401);
    verify(host.wx.getOauth2Service(), never()).getUserInfo(anyString());
    assertFalse(host.claimed);
  }

  @Test
  public void changedApplicationCannotClaimEvent() throws Exception {
    Host host = new Host();
    host.complete(host.browser, host.state, 302);
    host.config.setAgentId(8);
    host.submit(409);
    verify(host.wx, never()).getMessageService();
    assertFalse(host.claimed);
  }

  @Test
  public void unknownDeliveryIsNotRetriedByRepeatedRequests() throws Exception {
    Host host = new Host();
    host.complete(host.browser, host.state, 302);
    when(host.wx.getMessageService().send(any(WxCpMessage.class))).thenThrow(new WxErrorException("timeout"));
    host.submit(502);
    host.submit(409);
    verify(host.wx.getMessageService()).send(any(WxCpMessage.class));
    assertEquals(host.outcome, Outcome.UNKNOWN);
  }
}
