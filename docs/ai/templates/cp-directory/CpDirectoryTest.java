package example.wxjava;

import example.wxjava.CpDirectoryService.Departments;
import example.wxjava.CpDirectoryService.Row;
import example.wxjava.CpDirectoryService.Scope;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpDepart;
import me.chanjar.weixin.cp.config.impl.WxCpDefaultConfigImpl;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.testng.Assert.*;

public class CpDirectoryTest {
  private static final String URL = "/wechat/cp/departments/sync";

  private static MockMvc endpoint(WxCpService wx, Departments store) {
    WxCpDefaultConfigImpl config = new WxCpDefaultConfigImpl();
    config.setCorpId("corp");
    config.setAgentId(7);
    when(wx.getWxCpConfigStorage()).thenReturn(config);
    return MockMvcBuilders.standaloneSetup(new CpDirectoryController(new CpDirectoryService(wx, store))).build();
  }

  private static WxCpDepart department(long id, long parent, String name) {
    WxCpDepart row = new WxCpDepart();
    row.setId(id);
    row.setParentId(parent);
    row.setName(name);
    return row;
  }

  @Test
  public void mergeOverlappingRootsOnceAndRejectStaleScope() throws Exception {
    WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    Departments store = mock(Departments.class);
    MockMvc mvc = endpoint(wx, store);
    Scope scope = new Scope("v1", Arrays.asList(8L, 8L, 9L));
    when(store.scope("admin", "corp", 7L)).thenReturn(scope);
    when(wx.getDepartmentService().list(8L)).thenReturn(Arrays.asList(
        department(9, 8, "Team"), department(8, 5, "Sales"), department(9, 8, "Team")));
    when(wx.getDepartmentService().list(9L)).thenReturn(Arrays.asList(department(9, 8, "Team")));
    when(store.merge(eq("admin"), eq("corp"), eq(7L), same(scope), anyMap())).thenAnswer(call -> {
      Map<Long, Row> rows = call.getArgument(4);
      assertEquals(rows.size(), 2);
      assertEquals(rows.get(8L).parentId, 5L);
      assertEquals(rows.get(9L).name, "Team");
      return true;
    }).thenReturn(false);
    mvc.perform(post(URL).principal(() -> "admin").param("departmentRoot", "1").param("corpId", "other"))
        .andExpect(status().isNoContent()).andExpect(content().string(""));
    verify(wx.getDepartmentService()).list(8L);
    verify(wx.getDepartmentService()).list(9L);
    verify(wx.getDepartmentService(), never()).list(1L);
    mvc.perform(post(URL).principal(() -> "admin")).andExpect(status().isConflict());
    verify(store, times(2)).merge(eq("admin"), eq("corp"), eq(7L), same(scope), anyMap());
  }

  @Test
  public void rejectInvalidRootsBeforeAnyRead() throws Exception {
    WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    Departments store = mock(Departments.class);
    MockMvc mvc = endpoint(wx, store);
    mvc.perform(post(URL)).andExpect(status().isUnauthorized());
    verifyNoInteractions(store);
    for (Scope invalid : new Scope[]{null, new Scope("", Arrays.asList(8L)),
        new Scope("v1", Collections.emptyList()), new Scope("v1", Arrays.asList(8L, null)),
        new Scope("v1", Arrays.asList(8L, 0L))}) {
      when(store.scope("admin", "corp", 7L)).thenReturn(invalid);
      mvc.perform(post(URL).principal(() -> "admin")).andExpect(status().isConflict());
    }
    verify(wx.getDepartmentService(), never()).list(any());
    verify(store, never()).merge(anyString(), anyString(), anyLong(), any(), anyMap());
  }

  @Test
  public void rejectMissingRootOrDisconnectedBranch() throws Exception {
    WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    Departments store = mock(Departments.class);
    MockMvc mvc = endpoint(wx, store);
    when(store.scope("admin", "corp", 7L)).thenReturn(new Scope("v1", Arrays.asList(8L)));
    WxCpDepart root = department(8, 5, "Sales");
    for (List<WxCpDepart> invalid : Arrays.asList(Collections.<WxCpDepart>emptyList(),
        Arrays.asList(department(9, 8, "Team")), Arrays.asList(root, department(9, 1, "Other")),
        Arrays.asList(root, department(9, 9, "Cycle")), Arrays.asList(root, department(9, 8, " ")))) {
      when(wx.getDepartmentService().list(8L)).thenReturn(invalid);
      mvc.perform(post(URL).principal(() -> "admin")).andExpect(status().isConflict());
    }
    verify(store, never()).merge(anyString(), anyString(), anyLong(), any(), anyMap());
  }

  @Test
  public void neverWritePartialResultsOnConflictCycleOrTimeout() throws Exception {
    WxCpService wx = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    Departments store = mock(Departments.class);
    MockMvc mvc = endpoint(wx, store);
    when(store.scope("admin", "corp", 7L)).thenReturn(new Scope("v1", Arrays.asList(8L, 9L)));
    when(wx.getDepartmentService().list(8L))
        .thenReturn(Arrays.asList(department(8, 1, "Sales"), department(9, 8, "Team")))
        .thenReturn(Arrays.asList(department(8, 9, "Sales")));
    when(wx.getDepartmentService().list(9L))
        .thenReturn(Arrays.asList(department(9, 8, "Conflict")))
        .thenReturn(Arrays.asList(department(9, 8, "Team")))
        .thenThrow(new WxErrorException("timeout"));
    mvc.perform(post(URL).principal(() -> "admin")).andExpect(status().isConflict());
    mvc.perform(post(URL).principal(() -> "admin")).andExpect(status().isConflict());
    mvc.perform(post(URL).principal(() -> "admin")).andExpect(status().isBadGateway()).andExpect(content().string(""));
    verify(store, never()).merge(anyString(), anyString(), anyLong(), any(), anyMap());
  }
}
