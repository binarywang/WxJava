package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.report.WxCpGridCategoryList;
import me.chanjar.weixin.cp.bean.report.WxCpGridCategoryResult;
import me.chanjar.weixin.cp.bean.report.WxCpGridMembership;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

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
}
