package example.wxjava;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.security.WxMaMsgSecCheckCheckRequest;
import cn.binarywang.wx.miniapp.bean.security.WxMaMsgSecCheckCheckResponse;
import com.google.gson.Gson;
import example.wxjava.MiniappContentService.Decision;
import example.wxjava.MiniappContentService.Drafts;
import example.wxjava.MiniappContentService.Snapshot;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class MiniappContentTest {
  private static final String URL = "/wechat/miniapp/drafts/item/submit";
  private static final Snapshot DRAFT = new Snapshot(7L, "author", 2, " original ");

  private static MockMvc endpoint(WxMaService wx, Drafts drafts) {
    when(wx.getWxMaConfig().getAppid()).thenReturn("app");
    return MockMvcBuilders.standaloneSetup(
        new MiniappContentController(new MiniappContentService(wx, drafts))).build();
  }

  private static WxMaMsgSecCheckCheckResponse response(String json) {
    return new Gson().fromJson(json, WxMaMsgSecCheckCheckResponse.class);
  }

  @Test
  public void publishesOnlyTheReviewedRevision() throws Exception {
    WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    Drafts drafts = mock(Drafts.class);
    MockMvc mvc = endpoint(wx, drafts);
    when(drafts.load("app", "user", "item")).thenReturn(DRAFT);
    when(drafts.apply("app", "user", "item", 7L, Decision.PUBLISHED)).thenReturn(false, true);
    when(wx.getSecurityService().checkMessage(any(WxMaMsgSecCheckCheckRequest.class)))
        .thenReturn(response("{\"errcode\":0,\"result\":{\"suggest\":\"pass\"}}"));
    mvc.perform(post(URL).principal(() -> "user")).andExpect(status().isConflict()).andExpect(content().string(""));
    mvc.perform(post(URL).principal(() -> "user").param("openid", "other").param("content", "replacement"))
        .andExpect(status().isOk()).andExpect(content().string("{\"decision\":\"PUBLISHED\"}"));
    verify(wx.getSecurityService(), times(2)).checkMessage(WxMaMsgSecCheckCheckRequest.builder()
        .version("2").openid("author").scene(2).content(" original ").build());
    verify(drafts, times(2)).apply("app", "user", "item", 7L, Decision.PUBLISHED);
  }

  @Test
  public void skipsUnauthorizedAndInvalidDrafts() throws Exception {
    WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    Drafts drafts = mock(Drafts.class);
    MockMvc mvc = endpoint(wx, drafts);
    mvc.perform(post(URL)).andExpect(status().isUnauthorized());
    verifyNoInteractions(drafts);
    when(drafts.load("app", "user", "item")).thenReturn(null, new Snapshot(7, " ", 1, "text"),
        new Snapshot(7, "author", 2, " "), new Snapshot(7, "author", 0, "text"));
    for (int i = 0; i < 4; i++) {
      mvc.perform(post(URL).principal(() -> "user")).andExpect(status().isConflict());
    }
    verify(wx.getSecurityService(), never()).checkMessage(any(WxMaMsgSecCheckCheckRequest.class));
    verify(drafts, never()).apply(any(), any(), any(), anyLong(), any());
  }

  @Test
  public void honorsOverallSuggestionEvenWhenDetailPasses() throws Exception {
    for (String suggestion : new String[]{"review", "risky"}) {
      WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
      Drafts drafts = mock(Drafts.class);
      MockMvc mvc = endpoint(wx, drafts);
      Decision expected = "review".equals(suggestion) ? Decision.REVIEW : Decision.REJECTED;
      when(drafts.load("app", "user", "item")).thenReturn(DRAFT);
      when(drafts.apply("app", "user", "item", 7L, expected)).thenReturn(true);
      when(wx.getSecurityService().checkMessage(any(WxMaMsgSecCheckCheckRequest.class)))
          .thenReturn(response("{\"errcode\":0,\"detail\":[{\"suggest\":\"pass\"}],\"result\":{\"suggest\":\"" + suggestion + "\"}}"));
      mvc.perform(post(URL).principal(() -> "user")).andExpect(status().isOk())
          .andExpect(content().string("{\"decision\":\"" + expected.name() + "\"}"));
      verify(drafts).apply("app", "user", "item", 7L, expected);
      verify(drafts, never()).apply(any(), any(), any(), anyLong(), eq(Decision.PUBLISHED));
    }
  }

  @Test
  public void leavesDraftPendingWhenResultIsUncertain() throws Exception {
    WxMaService wx = mock(WxMaService.class, RETURNS_DEEP_STUBS);
    Drafts drafts = mock(Drafts.class);
    MockMvc mvc = endpoint(wx, drafts);
    when(drafts.load("app", "user", "item")).thenReturn(DRAFT);
    when(wx.getSecurityService().checkMessage(any(WxMaMsgSecCheckCheckRequest.class)))
        .thenReturn(null, response("{\"errcode\":0}"), response("{\"result\":{\"suggest\":\"pass\"}}"),
            response("{\"errcode\":1,\"result\":{\"suggest\":\"pass\"}}"),
            response("{\"errcode\":0,\"result\":{\"suggest\":\"PASS\"}}"))
        .thenThrow(new WxErrorException("private"));
    for (int i = 0; i < 6; i++) {
      mvc.perform(post(URL).principal(() -> "user")).andExpect(status().isBadGateway()).andExpect(content().string(""));
    }
    verify(wx.getSecurityService(), times(6)).checkMessage(any(WxMaMsgSecCheckCheckRequest.class));
    verify(drafts, never()).apply(any(), any(), any(), anyLong(), any());
  }
}
