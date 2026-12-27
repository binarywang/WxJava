package me.chanjar.weixin.open.api.impl;

import me.chanjar.weixin.open.bean.result.*;
import org.testng.annotations.Test;

import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxOpenMaWeDataUserTest {
  private static final String BASE = "https://api.weixin.qq.com/wedata/wedata_";

  @Test
  public void assignsPermissionsWithOnlyRequiredFields() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doReturn("{\"errcode\":0,\"perm\":[{\"perm_id\":\"001\",\"name\":\"只读\",\"desc\":\"说明\"}]}")
      .when(api).post(BASE + "get_perm_list", "{}");
    WxOpenWeDataPermission permission = api.getWeDataPermissions().getPerm().get(0);
    assertEquals(permission.getPermId(), "001");
    assertEquals(permission.getDesc(), "说明");
    doReturn("{\"errcode\":0}").when(api)
      .post(BASE + "set_user_perm", "{\"uid\":\"user\",\"perm\":[{\"perm_id\":\"001\"}]}");
    assertTrue(api.setWeDataUserPermissions("user", Collections.singletonList(
      new WxOpenWeDataPermission().setPermId(permission.getPermId()))).isSuccess());
    assertTrue(api.isSensitiveRequest(BASE + "set_user_perm"));
  }

  @Test
  public void readsNestedPermissionsAndUnbindsByUid() throws Exception {
    WxOpenMaServiceImpl api = mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS);
    doReturn("{\"errcode\":0,\"info\":[{\"uid\":\"private\",\"create_time\":2200000000,\"is_bind\":1,"
      + "\"perm\":[{\"perm_id\":\"123\",\"name\":\"只读\"}]}]}").when(api).post(BASE + "query_bind_list", "{}");
    doReturn("{\"errcode\":0}").when(api).post(BASE + "unbind_user", "{\"uid\":\"private\"}");
    WxOpenWeDataBindingsResult result = api.getWeDataBindings();
    WxOpenWeDataBindingsResult.Binding user = result.getInfo().get(0);
    assertEquals(user.getCreateTime(), Long.valueOf(2200000000L));
    assertEquals(user.getIsBind(), Integer.valueOf(1));
    assertEquals(user.getPerm().get(0).getName(), "只读");
    assertFalse(result.toString().contains("private"));
    assertTrue(api.unbindWeDataUser(user.getUid()).isSuccess());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void refusesPermissionsWithoutIds() throws Exception {
    mock(WxOpenMaServiceImpl.class, CALLS_REAL_METHODS).setWeDataUserPermissions("user",
      Collections.singletonList(new WxOpenWeDataPermission()));
  }
}
