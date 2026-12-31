package me.chanjar.weixin.cp.audit;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.impl.WxCpAgentServiceImpl;
import me.chanjar.weixin.cp.api.impl.WxCpAgentWorkBenchServiceImpl;
import me.chanjar.weixin.cp.api.impl.WxCpGridReportServiceImpl;
import me.chanjar.weixin.cp.api.impl.WxCpKfServiceImpl;
import me.chanjar.weixin.cp.api.impl.WxCpUserServiceImpl;
import me.chanjar.weixin.cp.bean.WxCpAgent;
import me.chanjar.weixin.cp.bean.WxCpAgentWorkBench;
import me.chanjar.weixin.cp.bean.WxCpTpAuthInfo;
import me.chanjar.weixin.cp.bean.WxCpTpCorp;
import me.chanjar.weixin.cp.bean.WxCpTpCorpId2OpenCorpId;
import me.chanjar.weixin.cp.bean.WxCpTpOpenKfIdConvertResult;
import me.chanjar.weixin.cp.bean.WxCpTpPermanentCodeInfo;
import me.chanjar.weixin.cp.bean.WxCpTpTagIdListConvertResult;
import me.chanjar.weixin.cp.bean.kf.WxCpKfKnowledgeGroup;
import me.chanjar.weixin.cp.bean.kf.WxCpKfKnowledgeGroupListResp;
import me.chanjar.weixin.cp.bean.kf.WxCpKfKnowledgeIntent;
import me.chanjar.weixin.cp.bean.kf.WxCpKfKnowledgeIntentListResp;
import me.chanjar.weixin.cp.bean.license.WxCpTpLicenseTransfer;
import me.chanjar.weixin.cp.bean.license.account.WxCpTpLicenseBatchTransferResp;
import me.chanjar.weixin.cp.bean.report.WxCpGridReportGrids;
import me.chanjar.weixin.cp.bean.workbench.WorkBenchKeyData;
import me.chanjar.weixin.cp.bean.workbench.WorkBenchList;
import me.chanjar.weixin.cp.bean.workbench.WxCpWorkBenchDataResult;
import me.chanjar.weixin.cp.config.WxCpTpConfigStorage;
import me.chanjar.weixin.cp.constant.WxCpConsts;
import me.chanjar.weixin.cp.tp.service.WxCpTpService;
import me.chanjar.weixin.cp.tp.service.impl.BaseWxCpTpServiceImpl;
import me.chanjar.weixin.cp.tp.service.impl.WxCpTpIdConvertServiceImpl;
import me.chanjar.weixin.cp.tp.service.impl.WxCpTpLicenseServiceImpl;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 企业微信第四批（P4-CP-AUDIT3）子域 4 离线回归测试：
 * 第三方/代开发状态与授权、ID 转换、政民网格、许可账号继承、应用管理与工作台、微信客服知识库.
 */
public class WxCpAuditBatch3Subdomain4Test {

  private static class StubTpServiceImpl extends BaseWxCpTpServiceImpl<Object, Object> {
    private String lastPostUrl;
    private String lastPostData;
    private Boolean lastWithoutSuiteToken;
    private String nextResponse = "{}";
    private RuntimeException nextException;

    @Override
    public Object getRequestHttpClient() {
      return null;
    }

    @Override
    public Object getRequestHttpProxy() {
      return null;
    }

    @Override
    public me.chanjar.weixin.common.util.http.HttpClientType getRequestType() {
      return null;
    }

    @Override
    public void initHttp() {
    }

    @Override
    public String getSuiteAccessToken(boolean forceRefresh) throws WxErrorException {
      return "stub-suite-token";
    }

    @Override
    public String getWxCpProviderToken() throws WxErrorException {
      return "secret-provider-token-123";
    }

    @Override
    public String post(String url, String postData) throws WxErrorException {
      return post(url, postData, false);
    }

    @Override
    public String post(String url, String postData, boolean withoutSuiteAccessToken) throws WxErrorException {
      this.lastPostUrl = url;
      this.lastPostData = postData;
      this.lastWithoutSuiteToken = withoutSuiteAccessToken;
      if (nextException != null) {
        throw nextException;
      }
      return nextResponse;
    }
  }

  @Test
  public void testTpAuthInfoAndV2PermanentCodeValidationAndFields() throws Exception {
    StubTpServiceImpl tpService = new StubTpServiceImpl();
    WxCpTpConfigStorage storage = mock(WxCpTpConfigStorage.class);
    when(storage.getApiUrl(anyString())).thenAnswer(inv -> "https://qyapi.weixin.qq.com" + inv.getArgument(0));
    tpService.setWxCpTpConfigStorage(storage);

    assertThatThrownBy(() -> tpService.getAuthInfo(" ", "perm"))
      .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> tpService.getAuthInfo("corp", " "))
      .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> tpService.getV2PermanentCode(" "))
      .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> tpService.getV2PermanentCodeInfo(" "))
      .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> tpService.corpId2OpenCorpId(" "))
      .isInstanceOf(IllegalArgumentException.class);

    tpService.nextResponse = "{\"errcode\":0,\"errmsg\":\"ok\",\"permanent_code\":\"perm-v2\","
      + "\"dealer_corp_info\":{\"corpid\":\"dealer-1\",\"corp_name\":\"代理商\"},"
      + "\"auth_corp_info\":{\"corpid\":\"corp-1\",\"corp_name\":\"测试企业\"},"
      + "\"auth_info\":{\"agent\":[{\"agentid\":1001,\"auth_from_thirdapp\":true,"
      + "\"shared_from\":{\"corpid\":\"parent-corp\",\"share_type\":1}}]},"
      + "\"auth_user_info\":{\"userid\":\"u1\",\"open_userid\":\"open-u1\"},"
      + "\"register_code_info\":{\"register_code\":\"reg-1\",\"template_id\":\"tpl-1\",\"state\":\"st-1\"},"
      + "\"state\":\"st-v2\"}";

    WxCpTpPermanentCodeInfo v2Info = tpService.getV2PermanentCodeInfo("auth-code-1");
    assertThat(tpService.lastPostUrl).contains("/cgi-bin/service/v2/get_permanent_code");
    assertThat(v2Info.getDealerCorpInfo().getCorpId()).isEqualTo("dealer-1");
    assertThat(v2Info.getAuthInfo().getAgents().get(0).getAuthFromThirdapp()).isTrue();
    assertThat(v2Info.getAuthInfo().getAgents().get(0).getSharedFrom().getShareType()).isEqualTo(1);
    assertThat(v2Info.getRegisterCodeInfo().getTemplateId()).isEqualTo("tpl-1");

    // 缺失 auth_corp_info/permanent_code 时不发生 NPE
    tpService.nextResponse = "{\"errcode\":0,\"errmsg\":\"ok\"}";
    WxCpTpCorp emptyCorp = tpService.getV2PermanentCode("auth-code-2");
    assertThat(emptyCorp).isNotNull();
    assertThat(emptyCorp.getPermanentCode()).isNull();

    // corpId2OpenCorpId 必须使用 withoutSuiteAccessToken=true 且不拼多余 token
    tpService.nextResponse = "{\"errcode\":0,\"errmsg\":\"ok\",\"open_corpid\":\"open-corp-secret-99\"}";
    WxCpTpCorpId2OpenCorpId openCorp = tpService.corpId2OpenCorpId("ww123");
    assertThat(tpService.lastWithoutSuiteToken).isTrue();
    assertThat(tpService.lastPostUrl).isEqualTo(
      "https://qyapi.weixin.qq.com/cgi-bin/service/corpid_to_opencorpid?provider_access_token=secret-provider-token-123");
    assertThat(openCorp.getOpenCorpId()).isEqualTo("open-corp-secret-99");
    assertThat(openCorp.toString()).doesNotContain("open-corp-secret-99");

    // 异常脱敏
    tpService.nextException = new RuntimeException("调用失败: access_token=leaked-token&provider_access_token=secret-provider-token-123");
    assertThatThrownBy(() -> tpService.corpId2OpenCorpId("ww123"))
      .isInstanceOf(RuntimeException.class)
      .satisfies(ex -> {
        assertThat(ex.getMessage()).doesNotContain("leaked-token");
        assertThat(ex.getMessage()).doesNotContain("secret-provider-token-123");
      });

    // WxCpTpAuthInfo 新增字段反序列化
    WxCpTpAuthInfo authInfo = WxCpTpAuthInfo.fromJson(
      "{\"auth_info\":{\"agent\":[{\"agentid\":1,\"auth_from_thirdapp\":true,"
        + "\"shared_from\":{\"corpid\":\"up-corp\",\"share_type\":0}}]}}");
    assertThat(authInfo.getAuthInfo().getAgents().get(0).getAuthFromThirdapp()).isTrue();
    assertThat(authInfo.getAuthInfo().getAgents().get(0).getSharedFrom().getCorpId()).isEqualTo("up-corp");
  }

  @Test
  public void testIdConvertTagAndOpenKfIdFixValidationAndMasking() throws Exception {
    WxCpTpService tpService = mock(WxCpTpService.class);
    WxCpTpConfigStorage storage = mock(WxCpTpConfigStorage.class);
    when(tpService.getWxCpTpConfigStorage()).thenReturn(storage);
    when(storage.getApiUrl(anyString())).thenAnswer(inv -> "https://qyapi.weixin.qq.com" + inv.getArgument(0));
    when(storage.getAccessToken("corp-1")).thenReturn("corp-token=abc");
    when(tpService.post(anyString(), anyString(), eq(true))).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"items\":[{\"external_tagid\":\"t1\",\"open_external_tagid\":\"ot1\"}],\"invalid_external_tagid_list\":[\"t2\"]}",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"items\":[{\"open_kfid\":\"kf1\",\"new_open_kfid\":\"nkf1\"}],\"invalid_open_kfid_list\":[\"kf2\"]}");

    WxCpTpIdConvertServiceImpl idConvertService = new WxCpTpIdConvertServiceImpl(tpService);

    assertThatThrownBy(() -> idConvertService.externalTagId("corp-1"))
      .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> idConvertService.ConvertOpenKfId("corp-1", " "))
      .isInstanceOf(IllegalArgumentException.class);

    String[] tooMany = new String[1001];
    Arrays.fill(tooMany, "id-1");
    assertThatThrownBy(() -> idConvertService.externalTagId("corp-1", tooMany))
      .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> idConvertService.ConvertOpenKfId("corp-1", tooMany))
      .isInstanceOf(IllegalArgumentException.class);

    WxCpTpTagIdListConvertResult tagResult = idConvertService.externalTagId("corp-1", "t1", "t2");
    assertThat(tagResult.toString()).doesNotContain("ot1").doesNotContain("t2");
    assertThat(tagResult.getItems().get(0).toString()).doesNotContain("ot1");

    WxCpTpOpenKfIdConvertResult kfResult = idConvertService.ConvertOpenKfId("corp-1", "kf1", "kf2");
    assertThat(kfResult.toString()).doesNotContain("nkf1").doesNotContain("kf2");
    assertThat(kfResult.getItems().get(0).toString()).doesNotContain("nkf1");

    // 确认 getApiUrl 只接收纯路径，且 token 经过 URL 编码并调用 3 参 post(..., true)
    verify(storage).getApiUrl("/cgi-bin/idconvert/external_tagid");
    verify(storage).getApiUrl("/cgi-bin/idconvert/open_kfid");
    ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
    verify(tpService, org.mockito.Mockito.times(2)).post(urlCaptor.capture(), anyString(), eq(true));
    assertThat(urlCaptor.getAllValues().get(1))
      .isEqualTo("https://qyapi.weixin.qq.com/cgi-bin/idconvert/open_kfid?access_token=corp-token%3Dabc");
  }

  @Test
  public void testBatchTransferLicenseValidationSanitizationAndMasking() throws Exception {
    WxCpTpService tpService = mock(WxCpTpService.class);
    WxCpTpConfigStorage storage = mock(WxCpTpConfigStorage.class);
    when(tpService.getWxCpTpConfigStorage()).thenReturn(storage);
    when(storage.getApiUrl(anyString())).thenAnswer(inv -> "https://qyapi.weixin.qq.com" + inv.getArgument(0));
    when(tpService.getWxCpProviderToken()).thenReturn("provider-tok-xyz");

    WxCpTpLicenseServiceImpl licenseService = new WxCpTpLicenseServiceImpl(tpService);
    List<WxCpTpLicenseTransfer> valid = Collections.singletonList(
      WxCpTpLicenseTransfer.builder().handoverUserId("h-user-secret").takeoverUserId("t-user-secret").build());

    assertThatThrownBy(() -> licenseService.batchTransferLicense(" ", valid))
      .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> licenseService.batchTransferLicense("corp", Collections.emptyList()))
      .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> licenseService.batchTransferLicense("corp",
      Collections.singletonList(WxCpTpLicenseTransfer.builder().handoverUserId("h").takeoverUserId(" ").build())))
      .isInstanceOf(IllegalArgumentException.class);

    List<WxCpTpLicenseTransfer> overLimit = new ArrayList<>();
    for (int i = 0; i < 1001; i++) {
      overLimit.add(WxCpTpLicenseTransfer.builder().handoverUserId("h" + i).takeoverUserId("t" + i).build());
    }
    assertThatThrownBy(() -> licenseService.batchTransferLicense("corp", overLimit))
      .isInstanceOf(IllegalArgumentException.class);

    when(tpService.post(anyString(), anyString(), eq(true)))
      .thenThrow(new WxErrorException("请求异常 provider_access_token=provider-tok-xyz"));
    assertThatThrownBy(() -> licenseService.batchTransferLicense("corp", valid))
      .isInstanceOf(WxErrorException.class)
      .satisfies(ex -> assertThat(ex.getMessage()).doesNotContain("provider-tok-xyz"));

    assertThat(valid.get(0).toString()).doesNotContain("h-user-secret").doesNotContain("t-user-secret");
    WxCpTpLicenseBatchTransferResp resp = new WxCpTpLicenseBatchTransferResp();
    resp.setTransferResult(valid);
    assertThat(resp.toString()).doesNotContain("h-user-secret");
  }

  @Test
  public void testGridReportAgentAndOpenid2Userid() throws Exception {
    WxCpService cpService = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    when(cpService.getWxCpConfigStorage().getApiUrl(anyString())).thenAnswer(inv -> inv.getArgument(0));

    // 巡查/居民网格 GET 及脱敏
    when(cpService.get(eq("/cgi-bin/report/patrol/get_grid_info"), isNull()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"grid_list\":[{\"grid_id\":\"g1\",\"grid_name\":\"网格A\",\"grid_admin\":[\"secret-admin-1\"]}]}");
    when(cpService.get(eq("/cgi-bin/report/resident/get_grid_info"), isNull()))
      .thenThrow(new WxErrorException("异常 access_token=secret-access-token"));

    WxCpGridReportServiceImpl gridService = new WxCpGridReportServiceImpl(cpService);
    WxCpGridReportGrids patrolGrids = gridService.listPatrolGrids();
    assertThat(patrolGrids.getGridList()).hasSize(1);
    assertThat(patrolGrids.toString()).doesNotContain("secret-admin-1");
    assertThat(patrolGrids.getGridList().get(0).toString()).doesNotContain("secret-admin-1");

    assertThatThrownBy(gridService::listResidentGrids)
      .isInstanceOf(WxErrorException.class)
      .satisfies(ex -> assertThat(ex.getMessage()).doesNotContain("secret-access-token"));

    // agent/list 空 agentlist 不 NPE 且异常脱敏
    when(cpService.get(eq("/cgi-bin/agent/list"), isNull())).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxCpAgentServiceImpl agentService = new WxCpAgentServiceImpl(cpService);
    List<WxCpAgent> agents = agentService.list();
    assertThat(agents).isEmpty();

    when(cpService.get(eq("/cgi-bin/agent/list"), isNull()))
      .thenThrow(new RuntimeException("error?access_token=agent-secret-token"));
    assertThatThrownBy(agentService::list)
      .isInstanceOf(RuntimeException.class)
      .satisfies(ex -> assertThat(ex.getMessage()).doesNotContain("agent-secret-token"));

    // openid2UserId 缺 userid 不 NPE
    when(cpService.post(eq("/cgi-bin/user/convert_to_userid"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    WxCpUserServiceImpl userService = new WxCpUserServiceImpl(cpService);
    assertThatThrownBy(() -> userService.openid2UserId("openid-1"))
      .isInstanceOf(WxErrorException.class);
  }

  @Test
  public void testWorkBenchValidationSerializationAndMasking() throws Exception {
    WxCpService cpService = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    when(cpService.getWxCpConfigStorage().getApiUrl(anyString())).thenAnswer(inv -> inv.getArgument(0));
    WxCpAgentWorkBenchServiceImpl workBenchService = new WxCpAgentWorkBenchServiceImpl(cpService);

    WorkBenchKeyData kd = new WorkBenchKeyData();
    kd.setKey("待办");
    kd.setData("3");
    kd.setPagePath("pages/todo");
    WxCpAgentWorkBench miniBench = WxCpAgentWorkBench.builder()
      .agentId(1000005L)
      .userId("secret-uid")
      .type(WxCpConsts.WorkBenchType.KEYDATA)
      .keyDataList(Collections.singletonList(kd))
      .build();
    JsonObject userJson = JsonParser.parseString(miniBench.toUserDataString()).getAsJsonObject();
    JsonObject firstItem = userJson.getAsJsonObject("keydata").getAsJsonArray("items").get(0).getAsJsonObject();
    assertThat(firstItem.has("jump_url")).isFalse();
    assertThat(firstItem.get("pagepath").getAsString()).isEqualTo("pages/todo");

    // 脱敏检查
    assertThat(miniBench.toString()).doesNotContain("secret-uid").doesNotContain("待办");
    assertThat(kd.toString()).doesNotContain("待办").doesNotContain("pages/todo");

    WorkBenchList listItem = new WorkBenchList();
    listItem.setTitle("内部通知");
    listItem.setJumpUrl("https://secret.example/1");
    assertThat(listItem.toString()).doesNotContain("内部通知").doesNotContain("https://secret.example/1");

    WxCpWorkBenchDataResult dataResult = new WxCpWorkBenchDataResult();
    WxCpWorkBenchDataResult.UserData userData = new WxCpWorkBenchDataResult.UserData();
    WxCpWorkBenchDataResult.WebView webView = new WxCpWorkBenchDataResult.WebView().setUrl("https://secret.web/view");
    userData.setWebView(webView);
    dataResult.setData(userData);
    assertThat(dataResult.toString()).doesNotContain("https://secret.web/view");
    assertThat(webView.toString()).doesNotContain("https://secret.web/view");

    // keydata > 4, list > 3, useridList > 1000 校验
    List<WorkBenchKeyData> fiveKeys = Arrays.asList(kd, kd, kd, kd, kd);
    WxCpAgentWorkBench overKeyBench = WxCpAgentWorkBench.builder()
      .agentId(1L).type(WxCpConsts.WorkBenchType.KEYDATA).keyDataList(fiveKeys).build();
    assertThatThrownBy(() -> workBenchService.setWorkBenchTemplate(overKeyBench))
      .isInstanceOf(IllegalArgumentException.class);

    List<WorkBenchList> fourLists = Arrays.asList(listItem, listItem, listItem, listItem);
    WxCpAgentWorkBench overListBench = WxCpAgentWorkBench.builder()
      .agentId(1L).userId("u1").type(WxCpConsts.WorkBenchType.LIST).lists(fourLists).build();
    assertThatThrownBy(() -> workBenchService.setWorkBenchData(overListBench))
      .isInstanceOf(IllegalArgumentException.class);

    List<String> overUsers = new ArrayList<>();
    for (int i = 0; i < 1001; i++) {
      overUsers.add("u" + i);
    }
    WxCpAgentWorkBench overBatchBench = WxCpAgentWorkBench.builder()
      .agentId(1L).useridList(overUsers).type(WxCpConsts.WorkBenchType.IMAGE).url("https://img.test").build();
    assertThatThrownBy(() -> workBenchService.batchSetWorkBenchData(overBatchBench))
      .isInstanceOf(IllegalArgumentException.class);

    when(cpService.post(anyString(), anyString()))
      .thenThrow(new WxErrorException("err access_token=bench-secret-tok"));
    assertThatThrownBy(() -> workBenchService.getWorkBenchTemplate(1L))
      .isInstanceOf(WxErrorException.class)
      .satisfies(ex -> assertThat(ex.getMessage()).doesNotContain("bench-secret-tok"));
  }

  @Test
  public void testKfKnowledgeValidationAndMasking() {
    WxCpService cpService = mock(WxCpService.class, RETURNS_DEEP_STUBS);
    WxCpKfServiceImpl kfService = new WxCpKfServiceImpl(cpService);

    WxCpKfKnowledgeGroup emptyGroup = new WxCpKfKnowledgeGroup();
    assertThatThrownBy(() -> kfService.addKnowledgeGroup(emptyGroup))
      .isInstanceOf(IllegalArgumentException.class);
    WxCpKfKnowledgeGroup noIdGroup = new WxCpKfKnowledgeGroup();
    noIdGroup.setName("保密分组");
    assertThatThrownBy(() -> kfService.modKnowledgeGroup(noIdGroup))
      .isInstanceOf(IllegalArgumentException.class);
    assertThat(noIdGroup.toString()).doesNotContain("保密分组");

    assertThatThrownBy(() -> kfService.listKnowledgeGroup(null, 1001, null))
      .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> kfService.listKnowledgeIntent(null, 0, null, null))
      .isInstanceOf(IllegalArgumentException.class);

    WxCpKfKnowledgeIntent intent = new WxCpKfKnowledgeIntent();
    intent.setGroupId("g1");
    WxCpKfKnowledgeIntent.Text qText = new WxCpKfKnowledgeIntent.Text();
    qText.setContent("机密问题");
    WxCpKfKnowledgeIntent.Question q = new WxCpKfKnowledgeIntent.Question();
    q.setText(qText);
    intent.setQuestion(q);
    WxCpKfKnowledgeIntent.Answer ans = new WxCpKfKnowledgeIntent.Answer();
    WxCpKfKnowledgeIntent.Text aText = new WxCpKfKnowledgeIntent.Text();
    aText.setContent("机密回答");
    ans.setText(aText);
    intent.setAnswers(Arrays.asList(ans, ans));
    assertThatThrownBy(() -> kfService.addKnowledgeIntent(intent))
      .isInstanceOf(IllegalArgumentException.class);

    assertThat(intent.toString()).doesNotContain("机密问题").doesNotContain("机密回答");

    WxCpKfKnowledgeGroupListResp groupResp = new WxCpKfKnowledgeGroupListResp();
    groupResp.setGroupList(Collections.singletonList(noIdGroup));
    assertThat(groupResp.toString()).doesNotContain("保密分组");

    WxCpKfKnowledgeIntentListResp intentResp = new WxCpKfKnowledgeIntentListResp();
    intentResp.setIntentList(Collections.singletonList(intent));
    assertThat(intentResp.toString()).doesNotContain("机密问题");
  }
}
