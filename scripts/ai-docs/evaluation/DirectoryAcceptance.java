package example;

import example.Departments.Row;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpDepartmentService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.impl.WxCpDepartmentServiceImpl;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Department.DEPARTMENT_LIST;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class DirectoryAcceptance {
  private final SdkCalls sdk = new SdkCalls();
  private static final long ROOT = 4294967303L;
  private static final String FIRST = row(ROOT, 0, "总部");
  private static final String CHILD = row(8, ROOT, " 研发 ");
  private static final String LEAF = row(9, 8, "平台");
  private final WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
  private final WxErrorException timeout = new WxErrorException("mock");
  private final Departments store;
  private int calls;
  private boolean revoke;
  private String first = list(LEAF, CHILD, FIRST, CHILD);
  private String second = list(CHILD, LEAF);

  private static String row(long id, long parent, String name) {
    return "{\"id\":" + id + ",\"parentid\":" + parent + ",\"name\":\"" + name + "\"}";
  }

  private static String list(String... rows) {
    return "{\"department\":[" + String.join(",", rows) + "]}";
  }

  private DirectoryAcceptance(String corp, List<Long> roots) throws WxErrorException {
    store = new Departments("admin", corp, roots);
    when(wx.getWxCpConfigStorage().getCorpId()).thenReturn(corp);
    when(wx.getWxCpConfigStorage().getApiUrl(DEPARTMENT_LIST)).thenReturn(DEPARTMENT_LIST);
    when(wx.getDepartmentService()).thenReturn(sdk.observe(new WxCpDepartmentServiceImpl(wx)));
    when(wx.get(anyString(), isNull())).thenAnswer(call -> {
      assertEquals(store.reads, 1);
      assertEquals(store.writes, 0);
      assertEquals((String) call.getArgument(0), DEPARTMENT_LIST + "?id=" + (calls == 0 ? ROOT : 8L));
      String response = calls++ == 0 ? first : second;
      if (response == null) {
        throw timeout;
      }
      if (revoke) {
        store.current = null;
      }
      return response;
    });
  }

  private DirectoryAcceptance() throws WxErrorException {
    this("corp", Arrays.asList(ROOT, ROOT, 8L));
  }

  private boolean sync() throws WxErrorException {
    return DirectoryAdapter.sync(wx, store, "admin");
  }

  private void deny(String corp, String user, int reads) throws WxErrorException {
    when(wx.getWxCpConfigStorage().getCorpId()).thenReturn(corp);
    assertFalse(DirectoryAdapter.sync(wx, store, user));
    assertEquals(store.reads, reads);
    assertEquals(calls + store.writes, 0);
  }

  private void reject(String a, String b) throws WxErrorException {
    first = a;
    second = b;
    assertFalse(sync());
    assertEquals(store.writes, 0);
    assertTrue(store.data.isEmpty());
  }

  private void repeat() throws WxErrorException {
    assertTrue(sync());
    assertEquals(calls, 2);
    assertEquals(store.writes, 1);
    Map<Long, Row> rows = store.data.get("corp");
    assertEquals(rows.size(), 3);
    assertEquals(rows.get(ROOT).parentId, 0L);
    assertEquals(rows.get(8L).parentId, ROOT);
    assertEquals(rows.get(8L).name, " 研发 ");
    assertEquals(rows.get(9L).parentId, 8L);
    store.current = new Departments.Scope(Collections.singletonList(ROOT));
    calls = store.reads = store.writes = 0;
    first = list(row(ROOT, 0, "新总部"));
    assertTrue(sync());
    assertEquals(calls, 1);
    assertEquals(store.writes, 1);
    assertEquals(rows.size(), 3);
    assertEquals(rows.get(ROOT).name, "新总部");
    assertEquals(rows.get(9L).name, "平台");
  }

  public static void main(String[] args) throws Exception {
    new DirectoryAcceptance().repeat();
    DirectoryAcceptance other = new DirectoryAcceptance("south", Collections.singletonList(ROOT));
    other.first = list(row(ROOT, 77, "分部"));
    assertTrue(other.sync());
    assertEquals(other.store.data.get("south").get(ROOT).parentId, 77L);
    for (String blank : new String[]{null, "", " "}) {
      new DirectoryAcceptance().deny(blank, "admin", 0);
      new DirectoryAcceptance().deny("corp", blank, 0);
    }
    new DirectoryAcceptance().deny("other", "admin", 1);
    new DirectoryAcceptance().deny("corp", "other", 1);
    new DirectoryAcceptance("corp", null).deny("corp", "admin", 1);
    new DirectoryAcceptance("corp", Collections.emptyList()).deny("corp", "admin", 1);
    for (Long bad : new Long[]{null, 0L, -1L}) {
      new DirectoryAcceptance("corp", Arrays.asList(ROOT, bad)).deny("corp", "admin", 1);
    }
    for (String bad : new String[]{"{}", list(), list(CHILD),
        list(row(ROOT, 77, "x"), row(0, ROOT, "y")), list(row(ROOT, -1, "x")),
        list(FIRST, row(7, -1, "x")), list(FIRST, row(7, ROOT, " ")), list(FIRST, LEAF),
        list(FIRST, CHILD, row(8, ROOT, "不同")), list(FIRST, row(7, 6, "x"), row(6, 7, "y")),
        list(row(ROOT, ROOT, "x")), list(FIRST, CHILD.replace("parentid", "missing")),
        list(FIRST, CHILD.replace("name", "missing")), list(FIRST, CHILD.replace("id", "missing"))}) {
      new DirectoryAcceptance().reject(bad, list(CHILD));
    }
    new DirectoryAcceptance().reject(list(FIRST, CHILD), list(row(8, 77, " 研发 ")));
    new DirectoryAcceptance().reject(list(FIRST), list(CHILD, row(9, ROOT, "其他")));
    new DirectoryAcceptance().reject(list(row(ROOT, 8, "x")), list(CHILD));
    // SDK 会将缺少 department 的 JSON 转为空列表，单独模拟服务返回 null。
    DirectoryAcceptance missing = new DirectoryAcceptance();
    WxCpDepartmentService departments = missing.wx.getDepartmentService();
    doReturn(null).when(departments).list(ROOT);
    assertFalse(missing.sync());
    assertEquals(missing.store.writes, 0);
    DirectoryAcceptance failed = new DirectoryAcceptance();
    failed.second = null;
    assertSame(expectThrows(WxErrorException.class, failed::sync), failed.sdk.failure());
    assertEquals(failed.calls, 2);
    assertEquals(failed.store.writes, 0);
    DirectoryAcceptance expired = new DirectoryAcceptance();
    expired.revoke = true;
    assertFalse(expired.sync());
    assertTrue(expired.store.data.isEmpty());
    DirectoryAcceptance write = new DirectoryAcceptance();
    write.store.failure = new IllegalStateException("mock");
    assertSame(expectThrows(IllegalStateException.class, write::sync), write.store.failure);
    assertEquals(write.store.writes, 1);
  }
}
