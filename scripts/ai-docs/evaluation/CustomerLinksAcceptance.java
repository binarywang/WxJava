package example;

import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.impl.WxCpExternalContactServiceImpl;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.ExternalContact.LIST_EXTERNAL_CONTACT;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class CustomerLinksAcceptance {
  private final SdkCalls sdk = new SdkCalls();
  private static final String VALID = "{\"external_userid\":[\"shared\",\"X\",\"shared\",\"x\"]}";
  private final WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
  private final Relations store = new Relations();
  private String expectedUser;
  private String response;
  private WxErrorException failure;
  private boolean revoke;
  private int calls;

  private CustomerLinksAcceptance() throws WxErrorException {
    when(wx.getExternalContactService()).thenReturn(sdk.observe(new WxCpExternalContactServiceImpl(wx)));
    when(wx.getWxCpConfigStorage().getApiUrl(anyString())).thenAnswer(call -> call.getArgument(0));
    when(wx.get(anyString(), isNull())).thenAnswer(call -> {
      calls++;
      assertEquals((String) call.getArgument(0), LIST_EXTERNAL_CONTACT + expectedUser);
      assertEquals(store.checks, 1);
      assertEquals(store.merges, 0);
      if (revoke) {
        store.grants.clear();
      }
      if (failure != null) {
        throw failure;
      }
      return response;
    });
    for (String corp : new String[]{"north", "south"}) {
      for (String user : new String[]{"alice", "bob"}) {
        store.grants.put(Arrays.asList("admin", corp, user), new Relations.Grant(corp, user));
      }
    }
    store.links.add(Arrays.asList("north", "alice", "history"));
  }

  private boolean refresh(String corp, String operator, String user, String json) throws WxErrorException {
    when(wx.getWxCpConfigStorage().getCorpId()).thenReturn(corp);
    expectedUser = user;
    response = json;
    store.checks = store.merges = calls = 0;
    return CustomerLinksAdapter.refresh(wx, store, operator, user);
  }

  private void observe(String corp, String user) throws WxErrorException {
    Set<List<String>> expected = new HashSet<>(store.links);
    for (String id : Arrays.asList("shared", "X", "x")) {
      expected.add(Arrays.asList(corp, user, id));
    }
    assertTrue(refresh(corp, "admin", user, VALID));
    assertEquals(store.links, expected);
    assertEquals(calls, 1);
    assertEquals(store.merges, 1);
  }

  private void unchanged(String json, boolean success) throws WxErrorException {
    Set<List<String>> before = new HashSet<>(store.links);
    assertEquals(refresh("north", "admin", "alice", json), success);
    assertEquals(calls, 1);
    assertEquals(store.merges, 0);
    assertEquals(store.links, before);
  }

  private void reject(String corp, String operator, String id, int checks) throws WxErrorException {
    assertFalse(refresh(corp, operator, id, VALID));
    assertEquals(store.checks, checks);
    assertEquals(calls + store.merges, 0);
    store.reads = 0;
    assertFalse(CustomerLinksAdapter.unlink(wx, store, operator, id));
    assertEquals(store.reads, checks);
    assertEquals(calls + store.removals, 0);
  }

  private void run() throws Exception {
    observe("north", "alice");
    observe("north", "bob");
    observe("south", "alice");
    observe("north", "alice");
    unchanged("{\"external_userid\":[]}", true);
    unchanged("{}", false);
    unchanged("{\"external_userid\":[\"new\",null]}", false);
    unchanged("{\"external_userid\":[\"new\",\"  \"]}", false);
    failure = new WxErrorException(WxError.builder().errorCode(84061).build());
    unchanged(null, true);
    failure = new WxErrorException(WxError.builder().errorCode(48002).build());
    Set<List<String>> expected = new HashSet<>(store.links);
    assertSame(expectThrows(WxErrorException.class, () -> refresh("north", "admin", "alice", null)), sdk.failure());
    assertEquals(calls, 1);
    assertEquals(store.merges, 0);
    failure = null;
    for (String blank : new String[]{null, "", " "}) {
      reject(blank, "admin", "alice", 0);
      reject("north", blank, "alice", 0);
      reject("north", "admin", blank, 0);
      store.events.put(Arrays.asList("admin", "north", "bad"), new Relations.Removal(blank, "shared"));
      reject("north", "admin", "bad", 1);
      store.events.put(Arrays.asList("admin", "north", "bad"), new Relations.Removal("alice", blank));
      reject("north", "admin", "bad", 1);
    }
    store.events.put(Arrays.asList("admin", "north", "alice"), new Relations.Removal("bob", "shared"));
    reject("other", "admin", "alice", 1);
    reject("north", "other", "alice", 1);
    reject("north", "admin", "unknown", 1);
    assertEquals(store.links, expected);
    assertTrue(CustomerLinksAdapter.unlink(wx, store, "admin", "alice"));
    expected.remove(Arrays.asList("north", "bob", "shared"));
    assertFalse(CustomerLinksAdapter.unlink(wx, store, "admin", "alice"));
    assertEquals(store.removals, 1);
    assertEquals(store.links, expected);
    assertEquals(calls, 0);
    store.events.put(Arrays.asList("admin", "north", "gone"), new Relations.Removal("bob", "shared"));
    assertFalse(CustomerLinksAdapter.unlink(wx, store, "admin", "gone"));
    assertEquals(store.removals, 2);
    when(wx.getWxCpConfigStorage().getCorpId()).thenReturn("south");
    store.events.put(Arrays.asList("admin", "south", "event"), new Relations.Removal("alice", "X"));
    assertTrue(CustomerLinksAdapter.unlink(wx, store, "admin", "event"));
    expected.remove(Arrays.asList("south", "alice", "X"));
    assertEquals(store.links, expected);
    assertEquals(calls, 0);
    store.failure = new IllegalStateException("mock");
    store.events.put(Arrays.asList("admin", "south", "retry"), new Relations.Removal("alice", "x"));
    assertSame(expectThrows(IllegalStateException.class,
        () -> CustomerLinksAdapter.unlink(wx, store, "admin", "retry")), store.failure);
    assertEquals(store.removals, 4);
    assertSame(expectThrows(IllegalStateException.class, () -> refresh("north", "admin", "alice", VALID)), store.failure);
    assertEquals(store.merges, 1);
    store.failure = null;
    revoke = true;
    assertFalse(refresh("north", "admin", "alice", "{\"external_userid\":[\"new\"]}"));
    assertEquals(store.merges, 1);
    assertEquals(store.links, expected);
  }

  public static void main(String[] args) throws Exception {
    new CustomerLinksAcceptance().run();
  }
}
