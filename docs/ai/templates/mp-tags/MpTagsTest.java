package example.wxjava;

import example.wxjava.MpTagsService.Attempt;
import example.wxjava.MpTagsService.Member;
import example.wxjava.MpTagsService.Tasks;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import java.util.Arrays;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class MpTagsTest {
  private static final String URL = "/wechat/mp/tag-tasks/job/assign";
  private static final Member A = new Member("app", "a");
  private static final Member B = new Member("app", "b");
  private static final Member C = new Member("app", "c");

  private static MockMvc endpoint(WxMpService wx, Tasks tasks) {
    when(wx.getWxMpConfigStorage().getAppId()).thenReturn("app");
    return MockMvcBuilders.standaloneSetup(new MpTagsController(new MpTagsService(wx, tasks))).build();
  }

  @Test
  public void resumeOnlyRemainingMembersAfterReconciliation() throws Exception {
    WxMpService wx = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    Tasks tasks = mock(Tasks.class);
    MockMvc mvc = endpoint(wx, tasks);
    Attempt first = new Attempt("one", "app", 7L, 2, Arrays.asList(A, A, B, C));
    Attempt retry = new Attempt("two", "app", 7L, 2, Arrays.asList(C));
    when(tasks.claim("operator", "app", "job")).thenReturn(first).thenReturn(null).thenReturn(retry);
    when(wx.getUserTagService().batchTagging(eq(7L), any(String[].class)))
        .thenReturn(true).thenThrow(new WxErrorException("timeout")).thenReturn(true);
    when(tasks.confirm(first, Arrays.asList("a", "b"), false)).thenReturn(true);
    when(tasks.confirm(retry, Arrays.asList("c"), true)).thenReturn(true);
    mvc.perform(post(URL).principal(() -> "operator").param("tagId", "9").param("openId", "other"))
        .andExpect(status().isBadGateway()).andExpect(content().string(""));
    verify(tasks).confirm(first, Arrays.asList("a", "b"), false);
    verify(tasks, never()).confirm(first, Arrays.asList("c"), true);
    mvc.perform(post(URL).principal(() -> "operator")).andExpect(status().isConflict());
    mvc.perform(post(URL).principal(() -> "operator")).andExpect(status().isNoContent());
    verify(wx.getUserTagService()).batchTagging(7L, new String[]{"a", "b"});
    verify(wx.getUserTagService(), times(2)).batchTagging(7L, new String[]{"c"});
    verify(tasks).confirm(retry, Arrays.asList("c"), true);
  }

  @Test
  public void rejectBeforeFirstBatchEvenForDuplicateOpenId() throws Exception {
    WxMpService wx = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    Tasks tasks = mock(Tasks.class);
    MockMvc mvc = endpoint(wx, tasks);
    mvc.perform(post(URL)).andExpect(status().isUnauthorized());
    verifyNoInteractions(tasks);
    mvc.perform(post(URL).principal(() -> "denied")).andExpect(status().isConflict());
    for (Attempt invalid : new Attempt[]{
        new Attempt("id", "other", 7L, 1, Arrays.asList(A)),
        new Attempt("id", "app", 0L, 1, Arrays.asList(A)),
        new Attempt("id", "app", 7L, 0, Arrays.asList(A)),
        new Attempt("id", "app", 7L, 1, Arrays.asList(A, B, new Member("other", "a")))}) {
      when(tasks.claim("operator", "app", "job")).thenReturn(invalid);
      mvc.perform(post(URL).principal(() -> "operator")).andExpect(status().isConflict());
    }
    verify(wx.getUserTagService(), never()).batchTagging(anyLong(), any(String[].class));
  }

  @Test
  public void stopOnRejectionOrFailedConfirmation() throws Exception {
    WxMpService wx = mock(WxMpService.class, RETURNS_DEEP_STUBS);
    Tasks tasks = mock(Tasks.class);
    MockMvc mvc = endpoint(wx, tasks);
    Attempt first = new Attempt("one", "app", 7L, 1, Arrays.asList(A, B));
    Attempt second = new Attempt("two", "app", 7L, 1, Arrays.asList(A, B));
    when(tasks.claim("operator", "app", "job")).thenReturn(first).thenReturn(second);
    when(wx.getUserTagService().batchTagging(7L, new String[]{"a"})).thenReturn(false).thenReturn(true);
    when(tasks.confirm(second, Arrays.asList("a"), false)).thenReturn(false);
    mvc.perform(post(URL).principal(() -> "operator")).andExpect(status().isConflict());
    verify(tasks, never()).confirm(eq(first), anyList(), anyBoolean());
    mvc.perform(post(URL).principal(() -> "operator")).andExpect(status().isConflict());
    verify(tasks).confirm(second, Arrays.asList("a"), false);
    verify(wx.getUserTagService(), never()).batchTagging(7L, new String[]{"b"});
  }
}
