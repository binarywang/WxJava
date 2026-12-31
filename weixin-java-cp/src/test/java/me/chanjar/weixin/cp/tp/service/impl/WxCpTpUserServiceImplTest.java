package me.chanjar.weixin.cp.tp.service.impl;

import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpUser;
import me.chanjar.weixin.cp.bean.WxCpUserCreateResult;
import me.chanjar.weixin.cp.config.WxCpTpConfigStorage;
import me.chanjar.weixin.cp.config.impl.WxCpTpDefaultConfigImpl;
import me.chanjar.weixin.cp.tp.service.WxCpTpUserService;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.User.GET_USER_ID_BY_EMAIL;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.User.USER_CREATE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.User.USER_SIMPLE_LIST;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

/**
 * 企业微信-第三方开发-用户管理相关测试.
 *
 * @author GitHub Copilot
 */
public class WxCpTpUserServiceImplTest {

  @Mock
  private WxCpTpServiceApacheHttpClientImpl wxCpTpService;

  @Mock
  private WxCpTpConfigStorage configStorage;

  private WxCpTpUserService wxCpTpUserService;

  private AutoCloseable mockitoAnnotations;

  /**
   * Sets up.
   */
  @BeforeClass
  public void setUp() {
    mockitoAnnotations = MockitoAnnotations.openMocks(this);
    when(wxCpTpService.getWxCpTpConfigStorage()).thenReturn(configStorage);
    WxCpTpDefaultConfigImpl defaultConfig = new WxCpTpDefaultConfigImpl();
    when(configStorage.getApiUrl(anyString()))
      .thenAnswer(invocation -> defaultConfig.getApiUrl(invocation.getArgument(0)));
    wxCpTpUserService = new WxCpTpUserServiceImpl(wxCpTpService);
  }

  /**
   * Tear down.
   *
   * @throws Exception the exception
   */
  @AfterClass
  public void tearDown() throws Exception {
    mockitoAnnotations.close();
  }

  /**
   * 测试使用 corpId 的 listSimpleByDepartment 方法，验证请求使用了 access_token 而非 suite_access_token.
   *
   * @throws WxErrorException the wx error exception
   */
  @Test
  public void testListSimpleByDepartmentWithCorpId() throws WxErrorException {
    Long departId = 1L;
    String corpId = "test_corp_id";
    String accessToken = "test_access_token";
    String result = "{\"errcode\":0,\"errmsg\":\"ok\",\"userlist\":[{\"userid\":\"zhangsan\",\"name\":\"张三\"}]}";

    when(configStorage.getAccessToken(corpId)).thenReturn(accessToken);
    String url = new WxCpTpDefaultConfigImpl().getApiUrl(USER_SIMPLE_LIST + departId);
    when(wxCpTpService.get(eq(url), contains("access_token=" + accessToken), eq(true))).thenReturn(result);

    List<WxCpUser> users = wxCpTpUserService.listSimpleByDepartment(departId, true, 0, corpId);
    assertNotNull(users);

    // 验证调用时传入了 withoutSuiteAccessToken=true，确保不会附加 suite_access_token
    verify(wxCpTpService).get(eq(url), contains("access_token=" + accessToken), eq(true));
  }

  /**
   * 测试企业邮箱别名、视频号昵称序列化与脱敏，以及 createWithResult 返回新建部门列表.
   */
  @Test
  public void testCreateWithResultAndBizMailAlias() throws WxErrorException {
    assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest(
      "https://qyapi.weixin.qq.com/cgi-bin/user/create"));
    assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest(
      "https://qyapi.weixin.qq.com/cgi-bin/user/update"));

    WxCpUser user = new WxCpUser()
      .setUserId("zhangsan")
      .setName("张三")
      .setBizMailAlias(Arrays.asList("SECRET_ALIAS_1@corp.com", "hr@corp.com"))
      .setNickname("SECRET_CHANNEL_NICK");

    String json = user.toJson();
    assertTrue(json.contains("\"biz_mail_alias\":{\"item\":[\"SECRET_ALIAS_1@corp.com\",\"hr@corp.com\"]}"));
    assertTrue(json.contains("\"nickname\":\"SECRET_CHANNEL_NICK\""));
    assertFalse(user.toString().contains("SECRET_ALIAS_1@corp.com"));
    assertFalse(user.toString().contains("SECRET_CHANNEL_NICK"));

    WxCpUser parsed = WxCpUser.fromJson(json);
    assertEquals(parsed.getBizMailAlias(), Arrays.asList("SECRET_ALIAS_1@corp.com", "hr@corp.com"));
    assertEquals(parsed.getNickname(), "SECRET_CHANNEL_NICK");

    // 传空列表清空企业邮箱别名
    WxCpUser clearUser = new WxCpUser().setUserId("zhangsan").setBizMailAlias(Collections.emptyList());
    assertTrue(clearUser.toJson().contains("\"biz_mail_alias\":{\"item\":[]}"));

    when(configStorage.getAccessToken("ww_corp")).thenReturn("corp_tok");
    String createUrl = new WxCpTpDefaultConfigImpl().getApiUrl(USER_CREATE) + "?access_token=corp_tok";
    when(wxCpTpService.post(eq(createUrl), eq(json), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"created\",\"created_department_list\":{\"department_info\":[{\"name\":\"研发部\",\"id\":123}]}}");

    WxCpUserCreateResult res = wxCpTpUserService.createWithResult("ww_corp", user);
    assertTrue(res.success());
    assertEquals(res.getCreatedDepartmentList().getDepartmentInfo().size(), 1);
    assertEquals(res.getCreatedDepartmentList().getDepartmentInfo().get(0).getName(), "研发部");
    assertEquals(res.getCreatedDepartmentList().getDepartmentInfo().get(0).getId(), Long.valueOf(123L));
  }

  /**
   * 测试通过邮箱获取 userid 接口及异常脱敏.
   */
  @Test
  public void testGetUserIdByEmail() throws WxErrorException {
    assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest(
      "https://qyapi.weixin.qq.com/cgi-bin/user/get_userid_by_email"));
    assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest(
      "https://qyapi.weixin.qq.com/cgi-bin/user/getuserid"));

    when(configStorage.getAccessToken("ww_corp")).thenReturn("corp_tok+1");
    String url = new WxCpTpDefaultConfigImpl().getApiUrl(GET_USER_ID_BY_EMAIL) + "?access_token=corp_tok%2B1";
    when(wxCpTpService.post(eq(url), eq("{\"email\":\"user@corp.com\",\"email_type\":1}"), eq(true)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"userid\":\"open_uid_1\"}");

    String userId = wxCpTpUserService.getUserIdByEmail("user@corp.com", 1, "ww_corp");
    assertEquals(userId, "open_uid_1");

    when(wxCpTpService.post(eq(url), anyString(), eq(true)))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(60111).errorMsg("SECRET_EMAIL_ERR").build()));
    try {
      wxCpTpUserService.getUserIdByEmail("secret@corp.com", 2, "ww_corp");
      Assert.fail("预期应抛出脱敏后的 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 60111);
      assertFalse(e.getMessage().contains("SECRET_EMAIL_ERR"));
    }
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectInvalidEmailTypeInGetUserIdByEmail() throws WxErrorException {
    wxCpTpUserService.getUserIdByEmail("user@corp.com", 3, "ww_corp");
  }
}
