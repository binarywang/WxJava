package example.wxjava;

import example.wxjava.CpCustomersService.Grant;
import example.wxjava.CpCustomersService.Relations;
import example.wxjava.CpCustomersService.Removal;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.config.impl.WxCpDefaultConfigImpl;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.testng.Assert.*;

public class CpCustomersTest {
  private static final String REFRESH = "/wechat/cp/customer-links/members/ref/refresh";
  private static final String UNLINK = "/wechat/cp/customer-links/events/evt/unlink";

  private static MockMvc endpoint(WxCpService wx, Relations store) {
    WxCpDefaultConfigImpl config = new WxCpDefaultConfigImpl();
    config.setCorpId("corp");
    config.setAgentId(7);
    when(wx.getWxCpConfigStorage()).thenReturn(config);
    return MockMvcBuilders.standaloneSetup(new CpCustomersController(new CpCustomersService(wx, store))).build();
  }

  @Test
  public void mergeOnlyAuthorizedMemberAndRejectRevokedGrant() throws Exception {
    WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    Relations store = mock(Relations.class);
    MockMvc mvc = endpoint(wx, store);
    Grant grant = new Grant("corp", 7L, "ref", "alice", "v1");
    when(store.authorize("admin", "corp", 7L, "ref")).thenReturn(grant);
    when(wx.getExternalContactService().listExternalContacts("alice")).thenReturn(Arrays.asList("A", "a", "A"));
    Set<String> expected = new HashSet<>(Arrays.asList("A", "a"));
    when(store.merge("admin", grant, expected)).thenReturn(true, false);
    mvc.perform(post(REFRESH).principal(() -> "admin").param("userId", "bob").param("externalUserId", "other"))
        .andExpect(status().isNoContent()).andExpect(content().string(""));
    mvc.perform(post(REFRESH).principal(() -> "admin")).andExpect(status().isConflict());
    verify(wx.getExternalContactService(), times(2)).listExternalContacts("alice");
    verify(store, times(2)).merge("admin", grant, expected);
  }

  @Test
  public void rejectMismatchedBindingsBeforeQuery() throws Exception {
    WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    Relations store = mock(Relations.class);
    MockMvc mvc = endpoint(wx, store);
    mvc.perform(post(REFRESH)).andExpect(status().isUnauthorized());
    mvc.perform(post(UNLINK)).andExpect(status().isUnauthorized());
    verifyNoInteractions(store);
    for (Grant invalid : new Grant[]{null, new Grant("other", 7L, "ref", "alice", "v1"),
        new Grant("corp", 9L, "ref", "alice", "v1"), new Grant("corp", 7L, "other", "alice", "v1"),
        new Grant("corp", 7L, "ref", " ", "v1"), new Grant("corp", 7L, "ref", "alice", null)}) {
      when(store.authorize("admin", "corp", 7L, "ref")).thenReturn(invalid);
      mvc.perform(post(REFRESH).principal(() -> "admin")).andExpect(status().isConflict());
    }
    verify(wx.getExternalContactService(), never()).listExternalContacts(any());
    verify(store, never()).merge(any(), any(), any());
  }

  @Test
  public void noWriteOnEmptyIncompleteOrFailedQuery() throws Exception {
    WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    Relations store = mock(Relations.class);
    MockMvc mvc = endpoint(wx, store);
    when(store.authorize("admin", "corp", 7L, "ref")).thenReturn(new Grant("corp", 7L, "ref", "alice", "v1"));
    when(wx.getExternalContactService().listExternalContacts("alice")).thenReturn(Collections.emptyList())
        .thenReturn(null).thenReturn(Arrays.asList("A", " ")).thenThrow(new WxErrorException("denied"));
    mvc.perform(post(REFRESH).principal(() -> "admin")).andExpect(status().isNoContent());
    mvc.perform(post(REFRESH).principal(() -> "admin")).andExpect(status().isConflict());
    mvc.perform(post(REFRESH).principal(() -> "admin")).andExpect(status().isConflict());
    mvc.perform(post(REFRESH).principal(() -> "admin")).andExpect(status().isBadGateway());
    verify(store, never()).merge(any(), any(), any());
    verify(store, never()).unlink(any(), any());
  }

  @Test
  public void unlinkOnlyConfirmedMemberOnceWithoutRemoteWrite() throws Exception {
    WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    Relations store = mock(Relations.class);
    MockMvc mvc = endpoint(wx, store);
    Removal event = new Removal("corp", 7L, "evt", "alice", "shared");
    Set<String> members = new HashSet<>(Arrays.asList("alice", "bob"));
    when(store.confirmed("admin", "corp", 7L, "evt"))
        .thenReturn(new Removal("other", 7L, "evt", "alice", "shared"))
        .thenReturn(new Removal("corp", 7L, "wrong", "alice", "shared")).thenReturn(event).thenReturn(null);
    when(store.unlink("admin", event)).thenAnswer(call -> members.remove(event.userId));
    mvc.perform(post(UNLINK).principal(() -> "admin")).andExpect(status().isConflict());
    mvc.perform(post(UNLINK).principal(() -> "admin")).andExpect(status().isConflict());
    mvc.perform(post(UNLINK).principal(() -> "admin").param("userId", "bob")).andExpect(status().isNoContent());
    mvc.perform(post(UNLINK).principal(() -> "admin")).andExpect(status().isConflict());
    assertEquals(members, Collections.singleton("bob"));
    verify(store).unlink(eq("admin"), any());
    verify(wx.getExternalContactService(), never()).listExternalContacts(any());
  }
}
