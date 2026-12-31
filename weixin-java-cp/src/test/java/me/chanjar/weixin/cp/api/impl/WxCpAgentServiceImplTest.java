package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.inject.Inject;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.ApiTestModule;
import me.chanjar.weixin.cp.api.WxCpAgentService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpAgent;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.WxCpTpAdmin;
import me.chanjar.weixin.cp.bean.WxCpTpAppMigrateFlagResp;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import me.chanjar.weixin.cp.config.impl.WxCpDefaultConfigImpl;
import me.chanjar.weixin.cp.constant.WxCpApiPathConsts;
import org.testng.annotations.Guice;
import org.testng.annotations.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;


/**
 * <pre>
 *  管理企业号应用-测试
 *  Created by huansinho on 2018/4/13.
 * </pre>
 *
 * @author <a href="https://github.com/huansinho">huansinho</a>
 */
@Guice(modules = ApiTestModule.class)
public class WxCpAgentServiceImplTest {
  @Inject
  private WxCpService wxCpService;

  /**
   * Test get.
   *
   * @throws Exception the exception
   */
  @Test
  public void testGet() throws Exception {
    final Long agentId = this.wxCpService.getWxCpConfigStorage().getAgentId();
    WxCpAgent wxCpAgent = this.wxCpService.getAgentService().get(agentId);

    assertThat(wxCpAgent.getAgentId()).isEqualTo(agentId);

    assertThat(wxCpAgent.getAllowUserInfos().getUsers().toArray()).isNotEmpty();
    assertThat(wxCpAgent.getAllowParties().getPartyIds().toArray()).isNotEmpty();
    assertThat(wxCpAgent.getAllowTags().getTagIds().toArray()).isNotEmpty();
  }

  /**
   * Test set.
   *
   * @throws WxErrorException the wx error exception
   */
  @Test
  public void testSet() throws WxErrorException {
    final Long agentId = this.wxCpService.getWxCpConfigStorage().getAgentId();

    this.wxCpService.getAgentService().set(WxCpAgent.builder()
      .description("abcddd")
      .logoMediaId("aaaaaaaaaaaaaa")
      .agentId(agentId)
      .build());
  }

  /**
   * Test list.
   *
   * @throws WxErrorException the wx error exception
   */
  @Test
  public void testList() throws WxErrorException {
    List<WxCpAgent> list = this.wxCpService.getAgentService().list();

    assertThat(list).isNotEmpty();

    assertThat(list.get(0).getAgentId()).isNotNull();
    assertThat(list.get(0).getName()).isNotEmpty();
    assertThat(list.get(0).getSquareLogoUrl()).isNotEmpty();
  }

  /**
   * Test get admin list.
   *
   * @throws WxErrorException the wx error exception
   */
  @Test
  public void testGetAdminList() throws WxErrorException {
    final Long agentId = this.wxCpService.getWxCpConfigStorage().getAgentId();
    WxCpTpAdmin adminList = this.wxCpService.getAgentService().getAdminList(agentId);

    assertThat(adminList).isNotNull();
    assertThat(adminList.getErrcode()).isEqualTo(0L);
  }

  /**
   * The type Mock test.
   */
  public static class MockTest {
    private final WxCpService wxService = mock(WxCpService.class);

    /**
     * Test get.
     *
     * @throws Exception the exception
     */
    @Test
    public void testGet() throws Exception {
      String returnJson = "{\"errcode\": 0,\"errmsg\": \"ok\",\"agentid\": 9,\"name\": \"测试应用\",\"square_logo_url\": " +
        "\"http://wx.qlogo.cn/mmhead/alksjf;lasdjf;lasjfuodiuj3rj2o34j/0\",\"description\": \"这是一个企业号应用\"," +
        "\"allow_userinfos\": {\"user\": [{\"userid\": \"0009854\"}, {\"userid\": \"1723\"}, {\"userid\": " +
        "\"5625\"}]},\"allow_partys\": {\"partyid\": [42762742]},\"allow_tags\": {\"tagid\": [23, 22, 35, 19, 32, " +
        "125, 133, 46, 150, 38, 183, 9, 7]},\"close\": 0,\"redirect_domain\": \"weixin.com.cn\"," +
        "\"report_location_flag\": 0,\"isreportenter\": 0,\"home_url\": \"\"}";
      final WxCpConfigStorage configStorage = new WxCpDefaultConfigImpl();
      when(wxService.getWxCpConfigStorage()).thenReturn(configStorage);
      when(wxService.get(String.format(configStorage.getApiUrl(WxCpApiPathConsts.Agent.AGENT_GET), 9), null)).thenReturn(returnJson);
      when(wxService.getAgentService()).thenReturn(new WxCpAgentServiceImpl(wxService));

      WxCpAgentService wxAgentService = this.wxService.getAgentService();
      WxCpAgent wxCpAgent = wxAgentService.get(9L);

      assertEquals(9, wxCpAgent.getAgentId().intValue());

      assertEquals(new Long[]{42762742L}, wxCpAgent.getAllowParties().getPartyIds().toArray());

      assertEquals(new Integer[]{23, 22, 35, 19, 32, 125, 133, 46, 150, 38, 183, 9, 7},
        wxCpAgent.getAllowTags().getTagIds().toArray());

    }

    /**
     * Test get admin list.
     *
     * @throws Exception the exception
     */
    @Test
    public void testGetAdminList() throws Exception {
      // 构建响应JSON
      JsonObject admin1 = new JsonObject();
      admin1.addProperty("userid", "zhangsan");
      admin1.addProperty("open_userid", "woAJ2GCAAAXtWyujaWJHDDGi0mACH71w");
      admin1.addProperty("auth_type", 1);

      JsonObject admin2 = new JsonObject();
      admin2.addProperty("userid", "lisi");
      admin2.addProperty("open_userid", "woAJ2GCAAAXtWyujaWJHDDGi0mACH72w");
      admin2.addProperty("auth_type", 2);

      JsonArray adminArray = new JsonArray();
      adminArray.add(admin1);
      adminArray.add(admin2);

      JsonObject returnJsonObj = new JsonObject();
      returnJsonObj.addProperty("errcode", 0);
      returnJsonObj.addProperty("errmsg", "ok");
      returnJsonObj.add("admin", adminArray);
      String returnJson = returnJsonObj.toString();

      JsonObject requestJson = new JsonObject();
      requestJson.addProperty("agentid", 9);
      final WxCpConfigStorage configStorage = new WxCpDefaultConfigImpl();
      when(wxService.getWxCpConfigStorage()).thenReturn(configStorage);
      when(wxService.post(configStorage.getApiUrl(WxCpApiPathConsts.Agent.AGENT_GET_ADMIN_LIST), requestJson.toString())).thenReturn(returnJson);
      when(wxService.getAgentService()).thenReturn(new WxCpAgentServiceImpl(wxService));

      WxCpAgentService wxAgentService = this.wxService.getAgentService();
      WxCpTpAdmin adminList = wxAgentService.getAdminList(9L);

      assertEquals(0, adminList.getErrcode().intValue());
      assertEquals(2, adminList.getAdmin().size());
      assertEquals("zhangsan", adminList.getAdmin().get(0).getUserId());
      assertEquals("woAJ2GCAAAXtWyujaWJHDDGi0mACH71w", adminList.getAdmin().get(0).getOpenUserId());
      assertEquals(1, adminList.getAdmin().get(0).getAuthType().intValue());
    }

    /**
     * 测试代开发应用成员敏感信息迁移标志设置与读取及敏感脱敏.
     *
     * @throws Exception 异常
     */
    @Test
    public void testAppMigrateFlag() throws Exception {
      assertThat(BaseWxCpServiceImpl.isSensitiveRequest(
        "https://qyapi.weixin.qq.com/cgi-bin/agent/set_app_migrate_flag")).isTrue();
      assertThat(BaseWxCpServiceImpl.isSensitiveRequest(
        "https://qyapi.weixin.qq.com/cgi-bin/agent/get_app_migrate_flag")).isTrue();

      final WxCpConfigStorage configStorage = new WxCpDefaultConfigImpl();
      when(wxService.getWxCpConfigStorage()).thenReturn(configStorage);
      when(wxService.getAgentService()).thenReturn(new WxCpAgentServiceImpl(wxService));

      String setUrl = configStorage.getApiUrl(WxCpApiPathConsts.Agent.SET_APP_MIGRATE_FLAG);
      String getUrl = configStorage.getApiUrl(WxCpApiPathConsts.Agent.GET_APP_MIGRATE_FLAG);

      when(wxService.post(setUrl, "{\"app_migrate_type\":1}"))
        .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
      when(wxService.post(getUrl, "{\"app_migrate_type\":1}"))
        .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"app_migrate_flag\":1}");

      WxCpAgentService wxAgentService = this.wxService.getAgentService();
      WxCpBaseResp setResp = wxAgentService.setAppMigrateFlag(1);
      assertThat(setResp.success()).isTrue();

      WxCpTpAppMigrateFlagResp getResp = wxAgentService.getAppMigrateFlag(1);
      assertThat(getResp.success()).isTrue();
      assertEquals(getResp.getAppMigrateFlag(), Integer.valueOf(1));
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void testRejectInvalidAppMigrateType() throws Exception {
      new WxCpAgentServiceImpl(wxService).setAppMigrateFlag(0);
    }

  }

}
