package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.report.WxCpGridCategoryList;
import me.chanjar.weixin.cp.bean.report.WxCpGridCategoryResult;
import me.chanjar.weixin.cp.bean.report.WxCpGridList;
import me.chanjar.weixin.cp.bean.report.WxCpGridMembership;
import me.chanjar.weixin.cp.bean.report.WxCpGridRequest;
import me.chanjar.weixin.cp.bean.report.WxCpGridResult;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static java.util.Collections.emptyList;
import static java.util.Collections.nCopies;
import static java.util.Collections.singletonList;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpGridServiceTest {
  private WxCpService cp;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
  }

  @Test
  public void preservesMembershipsAndDistinctRoles() throws Exception {
    String url = "https://api.test/cgi-bin/report/grid/get_user_grid_info";
    when(cp.post(url, "{\"userid\":\"member\"}")).thenReturn("{\"errcode\":0,"
      + "\"manage_grids\":[{\"grid_id\":\"001\",\"grid_name\":\"甲\"}],"
      + "\"joined_grids\":[{\"grid_id\":\"001\"},{\"grid_id\":\"002\"}]}");
    WxCpGridMembership result = new WxCpGridServiceImpl(cp).getUserGridInfo("member");
    assertTrue(result.success());
    assertEquals(result.getManageGrids().get(0).getGridName(), "甲");
    assertEquals(result.getJoinedGrids().size(), 2);
    assertEquals(result.getJoinedGrids().get(1).getGridId(), "002");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsBlankUser() throws Exception {
    new WxCpGridServiceImpl(cp).getUserGridInfo(" ");
  }

  @Test
  public void createsBothCategoryLevels() throws Exception {
    String url = "https://api.test/cgi-bin/report/grid/add_cata";
    WxCpGridServiceImpl service = new WxCpGridServiceImpl(cp);
    when(cp.post(url, "{\"category_name\":\"设备\",\"level\":1}"))
      .thenReturn("{\"errcode\":0,\"category_id\":\"001\"}");
    when(cp.post(url, "{\"category_name\":\"照明\",\"level\":2,\"parent_category_id\":\"001\"}"))
      .thenReturn("{\"errcode\":0,\"category_id\":\"002\"}");
    WxCpGridCategoryResult result = service.addCategory("设备", 1, "ignored");
    assertEquals(result.getCategoryId(), "001");
    assertEquals(service.addCategory("照明", 2, result.getCategoryId()).getCategoryId(), "002");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void requiresParentForSecondLevel() throws Exception {
    new WxCpGridServiceImpl(cp).addCategory("name", 2, null);
  }

  @Test
  public void updatesNameAndParent() throws Exception {
    String url = "https://api.test/cgi-bin/report/grid/update_cata";
    String json = "{\"category_name\":\"照明\",\"level\":2,\"parent_category_id\":\"002\",\"category_id\":\"003\"}";
    when(cp.post(url, json)).thenReturn("{\"errcode\":0}");
    assertTrue(new WxCpGridServiceImpl(cp).updateCategory("003", "照明", 2, "002").success());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsLongNames() throws Exception {
    new WxCpGridServiceImpl(cp).updateCategory("001", "1234567890123456789012345678901", 1, null);
  }

  @Test
  public void deletesByCategoryId() throws Exception {
    String url = "https://api.test/cgi-bin/report/grid/delete_cata";
    when(cp.post(url, "{\"category_id\":\"003\"}")).thenReturn("{\"errcode\":0}");
    assertTrue(new WxCpGridServiceImpl(cp).deleteCategory("003").success());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void requiresCategoryId() throws Exception {
    new WxCpGridServiceImpl(cp).deleteCategory(null);
  }

  @Test
  public void listsCategoriesWithEitherDocumentedKey() throws Exception {
    for (String key : new String[]{"category_list", "cata_list"}) {
      when(cp.post("https://api.test/cgi-bin/report/grid/list_cata", "{}")).thenReturn("{\"errcode\":0,\"" + key
        + "\":[{\"category_id\":\"001\",\"level\":1},"
        + "{\"category_id\":\"002\",\"level\":2,\"category_name\":\"照明\",\"parent_category_id\":\"001\"}]}");
      WxCpGridCategoryList result = new WxCpGridServiceImpl(cp).listCategories();
      assertNull(result.getCategoryList().get(0).getParentCategoryId());
      assertEquals(result.getCategoryList().get(1).getCategoryName(), "照明");
      assertEquals(result.getCategoryList().get(1).getParentCategoryId(), "001");
    }
  }

  private WxCpGridRequest grid() {
    return new WxCpGridRequest().setGridName("一区").setGridParentId("001").setGridAdmin(singletonList("admin"));
  }

  @Test
  public void addGrid() throws Exception {
    when(cp.post("https://api.test/cgi-bin/report/grid/add", "{\"grid_name\":\"一区\","
      + "\"grid_parent_id\":\"001\",\"grid_admin\":[\"admin\"],\"grid_member\":[\"unknown\"]}"))
      .thenReturn("{\"errcode\":0,\"grid_id\":\"002\",\"invalid_userids\":[\"unknown\"]}");
    WxCpGridResult result = new WxCpGridServiceImpl(cp).addGrid(grid().setGridMember(singletonList("unknown")));
    assertEquals(result.getGridId(), "002");
    assertEquals(result.getInvalidUserIds(), singletonList("unknown"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectTooManyGridAdmins() throws Exception {
    new WxCpGridServiceImpl(cp).addGrid(grid().setGridAdmin(nCopies(21, "admin")));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectTooManyGridMembers() throws Exception {
    new WxCpGridServiceImpl(cp).addGrid(grid().setGridMember(nCopies(101, "member")));
  }

  @Test
  public void updateGrid() throws Exception {
    String url = "https://api.test/cgi-bin/report/grid/update";
    String start = "{\"grid_name\":\"一区\",\"grid_parent_id\":\"001\",\"grid_admin\":[\"admin\"],";
    when(cp.post(url, start + "\"grid_id\":\"002\"}"))
      .thenReturn("{\"errcode\":0,\"invalid_userids\":[\"admin\"]}");
    WxCpGridResult result = new WxCpGridServiceImpl(cp).updateGrid("002", grid());
    assertEquals(result.getInvalidUserIds(), singletonList("admin"));
    when(cp.post(url, start + "\"grid_member\":[],\"grid_id\":\"002\"}"))
      .thenReturn("{\"errcode\":0,\"invalid_userids\":[]}");
    result = new WxCpGridServiceImpl(cp).updateGrid("002", grid().setGridMember(emptyList()));
    assertTrue(result.getInvalidUserIds().isEmpty());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void requireGridIdForUpdate() throws Exception {
    new WxCpGridServiceImpl(cp).updateGrid("", grid());
  }

  @Test
  public void deleteGrid() throws Exception {
    String url = "https://api.test/cgi-bin/report/grid/delete";
    when(cp.post(url, "{\"grid_id\":\"002\"}")).thenReturn("{\"errcode\":0}");
    assertTrue(new WxCpGridServiceImpl(cp).deleteGrid("002").success());
    when(cp.post(url, "{\"grid_id\":\"\"}")).thenReturn("{\"errcode\":0}");
    assertTrue(new WxCpGridServiceImpl(cp).deleteGrid("").success());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void neverDefaultDeletionToRoot() throws Exception {
    new WxCpGridServiceImpl(cp).deleteGrid(null);
  }

  @Test
  public void listGrids() throws Exception {
    String url = "https://api.test/cgi-bin/report/grid/list";
    when(cp.post(url, "{}")).thenReturn("{\"errcode\":0,\"grid_list\":[{\"grid_id\":\"001\",\"grid_name\":1}]}");
    WxCpGridList.Grid root = new WxCpGridServiceImpl(cp).listGrids(null).getGridList().get(0);
    assertEquals(root.getGridName(), "1");
    when(cp.post(url, "{\"grid_id\":\"001\"}")).thenReturn("{\"errcode\":0,\"grid_list\":[{\"grid_id\":\"002\","
      + "\"grid_name\":\"一区\",\"grid_parent_id\":\"001\",\"grid_admin\":[\"admin\"],\"grid_member\":[\"member\"]}]}");
    WxCpGridList.Grid child = new WxCpGridServiceImpl(cp).listGrids(root.getGridId()).getGridList().get(0);
    assertEquals(child.getGridId(), "002");
    assertEquals(child.getGridName(), "一区");
    assertEquals(child.getGridParentId(), root.getGridId());
    assertEquals(child.getGridAdmin(), singletonList("admin"));
    assertEquals(child.getGridMember(), singletonList("member"));
  }
}
