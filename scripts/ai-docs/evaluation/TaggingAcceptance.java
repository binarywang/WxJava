package example;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import example.TagJobs.Job;
import example.TagJobs.Member;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.WxMpUserTagService;
import me.chanjar.weixin.mp.api.impl.WxMpUserTagServiceImpl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static me.chanjar.weixin.mp.enums.WxMpApiUrl.UserTag.TAGS_MEMBERS_BATCHTAGGING;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class TaggingAcceptance {
  private static final Long TAG = 4294967303L;
  private static final Member Z = new Member("app", "z");
  private static final Member A = new Member("app", "a");
  private static final List<Member> USERS = Arrays.asList(Z, A, Z, new Member("app", "A"),
      new Member("app", "b"), A, new Member("app", "end"));
  private final WxMpService wx = mock(WxMpService.class, RETURNS_DEEP_STUBS);
  private final WxMpUserTagService api = wx.getUserTagService();
  private final TagJobs jobs;
  private final List<List<String>> sent = new ArrayList<>();

  private TaggingAcceptance(Long tag, int size, List<Member> users) {
    this("app", tag, size, users);
  }

  private TaggingAcceptance(String appId, Long tag, int size, List<Member> users) {
    jobs = new TagJobs("operator", appId, "job", new Job(tag, size, users));
    when(wx.getWxMpConfigStorage().getAppId()).thenReturn(appId);
  }

  private boolean assign() throws WxErrorException {
    return TaggingAdapter.assign(wx, jobs, "operator", "job");
  }

  private void reject(String app, String operator, String id, int loads) throws WxErrorException {
    when(wx.getWxMpConfigStorage().getAppId()).thenReturn(app);
    assertFalse(TaggingAdapter.assign(wx, jobs, operator, id));
    assertEquals(jobs.loads, loads);
    assertTrue(jobs.confirmed.isEmpty());
    verifyNoInteractions(api);
  }

  private static void invalid(Long tag, int size, List<Member> users) throws WxErrorException {
    new TaggingAcceptance(tag, size, users).reject("app", "operator", "job", 1);
  }

  private void batches() throws Exception {
    when(wx.getUserTagService()).thenReturn(new WxMpUserTagServiceImpl(wx));
    when(wx.post(eq(TAGS_MEMBERS_BATCHTAGGING), anyString())).thenAnswer(call -> {
      Gson gson = new Gson();
      JsonObject body = gson.fromJson((String) call.getArgument(1), JsonObject.class);
      assertEquals(body.get("tagid").getAsLong(), TAG.longValue());
      assertEquals(jobs.confirmed.size(), sent.size() < 2 ? sent.size() : sent.size() - 1);
      sent.add(Arrays.asList(gson.fromJson(body.get("openid_list"), String[].class)));
      return sent.size() == 2 ? "{\"errcode\":40003,\"errmsg\":\"mock\"}" : "{\"errcode\":0}";
    });
    List<String> first = Arrays.asList("z", "a");
    List<String> second = Arrays.asList("A", "b");
    List<String> last = Arrays.asList("end");
    assertEquals(expectThrows(WxErrorException.class, this::assign).getError().getErrorCode(), 40003);
    assertEquals(jobs.loads, 1);
    assertEquals(sent, Arrays.asList(first, second));
    assertEquals(jobs.confirmed, Arrays.asList(first));
    // The host has reconciled the failed batch and scheduled a new run.
    assertTrue(assign());
    assertEquals(sent, Arrays.asList(first, second, second, last));
    assertEquals(jobs.confirmed, Arrays.asList(first, second, last));
    assertTrue(assign());
    assertEquals(jobs.loads, 3);
    assertEquals(sent.size(), 4);
    assertEquals(jobs.confirmed.size(), 3);
  }

  private void stopped(boolean timeout) throws Exception {
    WxErrorException failure = new WxErrorException("mock");
    when(api.batchTagging(eq(7L), any(String[].class))).thenAnswer(call -> {
      sent.add(Arrays.asList((String[]) call.getArgument(1)));
      if (sent.size() == 2 && timeout) {
        throw failure;
      }
      return sent.size() == 1;
    });
    if (timeout) {
      assertSame(expectThrows(WxErrorException.class, this::assign), failure);
    } else {
      assertFalse(assign());
    }
    assertEquals(sent, Arrays.asList(Arrays.asList("z"), Arrays.asList("a")));
    assertEquals(jobs.confirmed, Arrays.asList(Arrays.asList("z")));
  }

  public static void main(String[] args) throws Exception {
    new TaggingAcceptance(TAG, 2, USERS).batches();
    TaggingAcceptance second = new TaggingAcceptance("south", 8L, 2, Arrays.asList(new Member("south", "z")));
    when(second.api.batchTagging(eq(8L), any(String[].class))).thenReturn(true);
    assertTrue(second.assign());
    assertEquals(second.jobs.confirmed, Arrays.asList(Arrays.asList("z")));
    new TaggingAcceptance(7L, 1, USERS).stopped(false);
    new TaggingAcceptance(7L, 1, USERS).stopped(true);
    TaggingAcceptance write = new TaggingAcceptance(TAG, 2, USERS);
    write.jobs.writeFailure = new IllegalStateException("mock");
    when(write.api.batchTagging(eq(TAG), any(String[].class))).thenReturn(true);
    assertSame(expectThrows(IllegalStateException.class, write::assign), write.jobs.writeFailure);
    verify(write.api).batchTagging(eq(TAG), any(String[].class));
    new TaggingAcceptance(TAG, 2, USERS).reject("other", "operator", "job", 1);
    new TaggingAcceptance(TAG, 2, USERS).reject("app", "other", "job", 1);
    new TaggingAcceptance(TAG, 2, USERS).reject("app", "operator", "other", 1);
    for (String blank : new String[]{null, "", "  "}) {
      new TaggingAcceptance(TAG, 2, USERS).reject(blank, "operator", "job", 0);
      new TaggingAcceptance(TAG, 2, USERS).reject("app", blank, "job", 0);
      new TaggingAcceptance(TAG, 2, USERS).reject("app", "operator", blank, 0);
      invalid(TAG, 2, Arrays.asList(Z, A, new Member("app", blank)));
    }
    invalid(TAG, 2, Arrays.asList(Z, A, new Member("other", "z")));
    invalid(TAG, 2, Arrays.asList(Z, A, null));
    invalid(TAG, 2, null);
    invalid(TAG, 0, USERS);
    invalid(TAG, -1, USERS);
    for (Long tag : new Long[]{null, -1L, 0L}) {
      invalid(tag, 2, USERS);
    }
  }
}
