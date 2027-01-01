package me.chanjar.weixin.cp.tp.service.impl;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.google.gson.JsonObject;
import jodd.http.HttpConnectionProvider;
import jodd.http.HttpException;
import jodd.http.HttpRequest;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.redis.RedissonWxRedisOps;
import me.chanjar.weixin.common.test.MockRedisSupport;
import me.chanjar.weixin.common.test.MockWeixinServer;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.cp.api.ApiTestModule;
import me.chanjar.weixin.cp.api.impl.BaseWxCpServiceImpl;
import me.chanjar.weixin.cp.api.impl.WxCpServiceImpl;
import me.chanjar.weixin.cp.bean.WxCpTpAuthInfo;
import me.chanjar.weixin.cp.bean.WxCpTpCorp;
import me.chanjar.weixin.cp.bean.WxCpTpPermanentCodeInfo;
import me.chanjar.weixin.cp.bean.WxTpCustomizedAuthUrl;
import me.chanjar.weixin.cp.config.WxCpTpConfigStorage;
import me.chanjar.weixin.cp.config.impl.WxCpDefaultConfigImpl;
import me.chanjar.weixin.cp.config.impl.WxCpTpDefaultConfigImpl;
import me.chanjar.weixin.cp.config.impl.AbstractWxCpTpInRedisConfigImpl;
import me.chanjar.weixin.cp.config.impl.WxCpTpRedisTemplateConfigImpl;
import me.chanjar.weixin.cp.config.impl.WxCpTpRedissonConfigImpl;
import me.chanjar.weixin.cp.tp.service.WxCpTpService;
import org.mockito.Mockito;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.GET_AUTH_INFO;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.GET_PERMANENT_CODE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.GET_PREAUTH_CODE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.GET_USERINFO3RD;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Tp.SET_SESSION_INFO;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * 测试代码.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a> created on  2019-08-18
 */
public class BaseWxCpTpServiceImplTest {
  private final WxCpTpService tpService = Mockito.spy(new WxCpTpServiceApacheHttpClientImpl());

  /**
   * The constant PROVIDER_CORP_ID.
   */
  public static final String PROVIDER_CORP_ID = "xxxxxx";
  /**
   * The constant PROVIDER_SECRET.
   */
  public static final String PROVIDER_SECRET = "xxxxxx";
  /**
   * The constant REDIS_ADDR.
   */
  public static final String REDIS_ADDR = "redis://xxx.xxx.xxx.xxx:6379";
  /**
   * The constant REDIS_PASSWD.
   */
  public static final String REDIS_PASSWD = "xxxxxx";

  private WxCpTpService wxCpTpService;

  /**
   * Sets up.
   */
  @BeforeMethod
  public void setUp() {
    wxCpTpService = new WxCpTpServiceApacheHttpClientImpl();
    wxCpTpService.setWxCpTpConfigStorage(wxCpTpConfigStorage());
  }

  /**
   * Wx cp tp config storage wx cp tp config storage.
   *
   * @return the wx cp tp config storage
   */
  public WxCpTpConfigStorage wxCpTpConfigStorage() {
    WxCpTpRedissonConfigImpl wxCpTpRedissonConfig = new WxCpTpRedissonConfigImpl(redissonClient(), "");
    if (!MockWeixinServer.isLiveMode()) {
      try {
        wxCpTpRedissonConfig.setBaseApiUrl(ApiTestModule.getOrStartMockServer().getBaseUrl());
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
      wxCpTpRedissonConfig.updateSuiteTicket("mock_suite_ticket", 7200);
    }
    wxCpTpRedissonConfig.setCorpId(PROVIDER_CORP_ID);
    wxCpTpRedissonConfig.setProviderSecret(PROVIDER_SECRET);
    wxCpTpRedissonConfig.setSuiteId("mock_suite_id");
    wxCpTpRedissonConfig.setSuiteSecret("mock_suite_secret");
    return wxCpTpRedissonConfig;
  }

  /**
   * Redisson client redisson client.
   *
   * @return the redisson client
   */
  public RedissonClient redissonClient() {
    if (!MockWeixinServer.isLiveMode()) {
      return MockRedisSupport.mockRedissonClient();
    }
    Config config = new Config();
    config.useSingleServer().setAddress(REDIS_ADDR).setConnectTimeout(10 * 1000).setDatabase(6)
      .setPassword(REDIS_PASSWD).setConnectionMinimumIdleSize(2).setConnectionPoolSize(2);
    return Redisson.create(config);
  }

  /**
   * Test check signature.
   */
  @Test
  public void testCheckSignature() {
  }

  /**
   * Test get suite access token.
   */
  @Test
  public void testGetSuiteAccessToken() {
  }

  /**
   * Test get suite ticket.
   */
  @Test
  public void testGetSuiteTicket() {
  }

  /**
   * Test test get suite ticket.
   */
  @Test
  public void testTestGetSuiteTicket() {
  }

  /**
   * Test js code 2 session.
   */
  @Test
  public void testJsCode2Session() {
  }

  /**
   * Test get corp token.
   */
  @Test
  public void testGetCorpToken() {
  }

  /**
   * Test get permanent code.
   *
   * @throws WxErrorException the wx error exception
   */
  @Test
  public void testGetPermanentCode() throws WxErrorException {
    String returnJson = "{\n" +
      "    \"errcode\":0 ,\n" +
      "    \"errmsg\":\"ok\" ,\n" +
      "    \"access_token\": \"xxxxxx\", \n" +
      "    \"expires_in\": 7200, \n" +
      "    \"permanent_code\": \"xxxx\", \n" +
      "    \"dealer_corp_info\": \n" +
      "    {\n" +
      "        \"corpid\": \"xxxx\",\n" +
      "        \"corp_name\": \"name\"\n" +
      "    },\n" +
      "    \"auth_corp_info\": \n" +
      "    {\n" +
      "        \"corpid\": \"xxxx\",\n" +
      "        \"corp_name\": \"name\",\n" +
      "        \"corp_type\": \"verified\",\n" +
      "        \"corp_square_logo_url\": \"yyyyy\",\n" +
      "        \"corp_user_max\": 50,\n" +
      "        \"corp_agent_max\": 30,\n" +
      "        \"corp_full_name\":\"full_name\",\n" +
      "        \"verified_end_time\":1431775834,\n" +
      "        \"subject_type\": 1,\n" +
      "        \"corp_wxqrcode\": \"zzzzz\",\n" +
      "        \"corp_scale\": \"1-50人\",\n" +
      "        \"corp_industry\": \"IT服务\",\n" +
      "        \"corp_sub_industry\": \"计算机软件/硬件/信息服务\",\n" +
      "        \"location\":\"广东省广州市\"\n" +
      "    },\n" +
      "    \"auth_info\":\n" +
      "    {\n" +
      "        \"agent\" :\n" +
      "        [\n" +
      "            {\n" +
      "                \"agentid\":1,\n" +
      "                \"name\":\"NAME\",\n" +
      "                \"round_logo_url\":\"xxxxxx\",\n" +
      "                \"square_logo_url\":\"yyyyyy\",\n" +
      "                \"appid\":1,\n" +
      "                \"privilege\":\n" +
      "                {\n" +
      "                    \"level\":1,\n" +
      "                    \"allow_party\":[1,2,3],\n" +
      "                    \"allow_user\":[\"zhansan\",\"lisi\"],\n" +
      "                    \"allow_tag\":[1,2,3],\n" +
      "                    \"extra_party\":[4,5,6],\n" +
      "                    \"extra_user\":[\"wangwu\"],\n" +
      "                    \"extra_tag\":[4,5,6]\n" +
      "                }\n" +
      "            },\n" +
      "            {\n" +
      "                \"agentid\":2,\n" +
      "                \"name\":\"NAME2\",\n" +
      "                \"round_logo_url\":\"xxxxxx\",\n" +
      "                \"square_logo_url\":\"yyyyyy\",\n" +
      "                \"appid\":5\n" +
      "            }\n" +
      "        ]\n" +
      "    },\n" +
      "    \"auth_user_info\":\n" +
      "    {\n" +
      "        \"userid\":\"aa\",\n" +
      "        \"name\":\"xxx\",\n" +
      "        \"avatar\":\"http://xxx\"\n" +
      "    }\n" +
      "}\n";

    final WxCpTpConfigStorage configStorage = new WxCpTpDefaultConfigImpl();
    tpService.setWxCpTpConfigStorage(configStorage);

    JsonObject jsonObject = new JsonObject();
    String authCode = "mock_auth_code";
    jsonObject.addProperty("auth_code", authCode);
    Mockito.doReturn(returnJson).when(tpService).post(configStorage.getApiUrl(GET_PERMANENT_CODE),
      jsonObject.toString());

    final WxCpTpCorp tpCorp = tpService.getPermanentCode(authCode);
    assertThat(tpCorp.getPermanentCode()).isEqualTo("xxxx");

    final WxCpTpPermanentCodeInfo tpPermanentCodeInfo = tpService.getPermanentCodeInfo(authCode);
    assertThat(tpPermanentCodeInfo.getAuthInfo().getAgents().get(0).getAgentId()).isEqualTo(1);

  }

  /**
   * Test get permanent code info.
   *
   * @throws WxErrorException the wx error exception
   */
  @Test
  public void testGetPermanentCodeInfo() throws WxErrorException {
    String returnJson = "{\n" +
      "  \"access_token\": \"u6SoEWyrEmworJ1uNzddbiXh42mCLNU_mdd6b01Afo2LKmyi-WdaaYqhEGFZjB1RGZ" +
      "-rhjLcAJ86ger7b7Q0gowSw9iIDR8dm49aVH_MztzmQttP3XFG7np1Dxs_VQkVwhhRmfRpEonAmK1_JWIFqayJXXiPUS3LsFd3tWpE7rxmsRa7Ev2ml2htbRp_qGUjtFTErKoDsnNGSka6_RqFPA\", \n" +
      "  \"expires_in\": 7200, \n" +
      "  \"permanent_code\": \"lMLlxss77ntxzuEl1i1_AQ3-6-cvqMLYs209YNWVruk\", \n" +
      "  \"auth_corp_info\": {\n" +
      "    \"corpid\": \"xxxcorpid\", \n" +
      "    \"corp_name\": \"xxxx有限公司\", \n" +
      "    \"corp_type\": \"unverified\", \n" +
      "    \"corp_round_logo_url\": \"http://p.qpic" +
      ".cn/pic_wework/3777001839/4046834be7a5f2711feaaa3cc4e691e1bcb1e526cb4544b5/0\", \n" +
      "    \"corp_square_logo_url\": \"https://p.qlogo" +
      ".cn/bizmail/EsvsszIt9hJrjrx8QKXuIs0iczdnV4icaPibLIViaukn1iazCay8L1UXtibA/0\", \n" +
      "    \"corp_user_max\": 200, \n" +
      "    \"corp_agent_max\": 300, \n" +
      "    \"corp_wxqrcode\": \"http://p.qpic" +
      ".cn/pic_wework/211781738/a9af41a60af7519775dd7ac846a4942979dc4a14b8bb2c72/0\", \n" +
      "    \"corp_full_name\": \"xxxx有限公司\", \n" +
      "    \"subject_type\": 1, \n" +
      "    \"corp_scale\": \"1-50人\", \n" +
      "    \"corp_industry\": \"生活服务\", \n" +
      "    \"corp_sub_industry\": \"租赁和商务服务\", \n" +
      "    \"location\": \"北京市\"\n" +
      "  }, \n" +
      "  \"auth_info\": {\n" +
      "    \"agent\": [\n" +
      "      {\n" +
      "        \"agentid\": 1000012, \n" +
      "        \"name\": \"xxxxx\", \n" +
      "        \"square_logo_url\": \"http://wx.qlogo" +
      ".cn/mmhead/Q3auHgzwzM4ZCtdxicN8ghMOtTv7M7rLPKmeZ3amic00btdwbNmicaW3Q/0\", \n" +
      "        \"privilege\": {\n" +
      "          \"level\": 1, \n" +
      "          \"allow_party\": [ ], \n" +
      "          \"allow_user\": [\n" +
      "            \"yuanqixun\"\n" +
      "          ], \n" +
      "          \"allow_tag\": [ ], \n" +
      "          \"extra_party\": [ ], \n" +
      "          \"extra_user\": [ ], \n" +
      "          \"extra_tag\": [ ]\n" +
      "        }\n" +
      "      }\n" +
      "    ]\n" +
      "  }, \n" +
      "  \"auth_user_info\": {\n" +
      "    \"userid\": \"yuanqixun\", \n" +
      "    \"name\": \"袁启勋\", \n" +
      "    \"avatar\": \"http://wework.qpic.cn/bizmail/ZYqy8EswiaFyPnk7gy7eiafoicz3TL35f4bAvCf2eSe6RVYSK7aPDFxcw/0" +
      "\"\n" +
      "  },\n" +
      "  \"edition_info\":\n" +
      "  {\n" +
      "      \"agent\" :\n" +
      "      [\n" +
      "          {\n" +
      "              \"agentid\":1,\n" +
      "              \"edition_id\":\"RLS65535\",\n" +
      "              \"edition_name\":\"协同版\",\n" +
      "              \"app_status\":3,\n" +
      "              \"user_limit\":200,\n" +
      "              \"expired_time\":1541990791\n" +
      "          },\n" +
      "          {\n" +
      "              \"agentid\":1,\n" +
      "              \"edition_id\":\"RLS65535\",\n" +
      "              \"edition_name\":\"协同版\",\n" +
      "              \"app_status\":3,\n" +
      "              \"user_limit\":200,\n" +
      "              \"expired_time\":1541990791,\n" +
      "              \"is_virtual_version\":false,\n" +
      "              \"is_shared_from_other_corp\":true\n" +
      "          }\n" +
      "      ]\n" +
      "  }\n" +
      "}";

    final WxCpTpConfigStorage configStorage = new WxCpTpDefaultConfigImpl();
    tpService.setWxCpTpConfigStorage(configStorage);
    JsonObject jsonObject = new JsonObject();
    String authCode = "mock_auth_code";
    jsonObject.addProperty("auth_code", authCode);
    Mockito.doReturn(returnJson).when(tpService).post(configStorage.getApiUrl(GET_PERMANENT_CODE),
      jsonObject.toString());
    final WxCpTpPermanentCodeInfo tpPermanentCodeInfo = tpService.getPermanentCodeInfo(authCode);
    assertThat(tpPermanentCodeInfo.getAuthInfo().getAgents().get(0).getAgentId()).isEqualTo(1000012);
    Assert.assertNotNull(tpPermanentCodeInfo.getAuthInfo().getAgents().get(0).getSquareLogoUrl());
    Assert.assertNotNull(tpPermanentCodeInfo.getAuthCorpInfo().getCorpSquareLogoUrl());

    final WxCpTpPermanentCodeInfo.EditionInfo editionInfo = tpPermanentCodeInfo.getEditionInfo();
    Assert.assertNotNull(editionInfo);

    final List<WxCpTpPermanentCodeInfo.Agent> editionInfoAgents = editionInfo.getAgents();
    Assert.assertTrue(Objects.nonNull(editionInfoAgents) && !editionInfoAgents.isEmpty());

    Assert.assertNotNull(editionInfoAgents.get(0).getExpiredTime());

  }

  /**
   * Test get auth info.
   *
   * @throws WxErrorException the wx error exception
   */
  @Test
  public void testGetAuthInfo() throws WxErrorException {
    String returnJson = "{\n" +
      "    \"errcode\":0 ,\n" +
      "    \"errmsg\":\"ok\" ,\n" +
      "    \"dealer_corp_info\": \n" +
      "    {\n" +
      "        \"corpid\": \"xxxx\",\n" +
      "        \"corp_name\": \"name\"\n" +
      "    },\n" +
      "    \"auth_corp_info\": \n" +
      "    {\n" +
      "        \"corpid\": \"xxxx\",\n" +
      "        \"corp_name\": \"name\",\n" +
      "        \"corp_type\": \"verified\",\n" +
      "        \"corp_square_logo_url\": \"yyyyy\",\n" +
      "        \"corp_user_max\": 50,\n" +
      "        \"corp_agent_max\": 30,\n" +
      "        \"corp_full_name\":\"full_name\",\n" +
      "        \"verified_end_time\":1431775834,\n" +
      "        \"subject_type\": 1,\n" +
      "        \"corp_wxqrcode\": \"zzzzz\",\n" +
      "        \"corp_scale\": \"1-50人\",\n" +
      "        \"corp_industry\": \"IT服务\",\n" +
      "        \"corp_sub_industry\": \"计算机软件/硬件/信息服务\",\n" +
      "        \"location\":\"广东省广州市\"\n" +
      "    },\n" +
      "    \"auth_info\":\n" +
      "    {\n" +
      "        \"agent\" :\n" +
      "        [\n" +
      "            {\n" +
      "                \"agentid\":1,\n" +
      "                \"name\":\"NAME\",\n" +
      "                \"round_logo_url\":\"xxxxxx\",\n" +
      "                \"square_logo_url\":\"yyyyyy\",\n" +
      "                \"appid\":1,\n" +
      "                \"privilege\":\n" +
      "                {\n" +
      "                    \"level\":1,\n" +
      "                    \"allow_party\":[1,2,3],\n" +
      "                    \"allow_user\":[\"zhansan\",\"lisi\"],\n" +
      "                    \"allow_tag\":[1,2,3],\n" +
      "                    \"extra_party\":[4,5,6],\n" +
      "                    \"extra_user\":[\"wangwu\"],\n" +
      "                    \"extra_tag\":[4,5,6]\n" +
      "                }\n" +
      "            },\n" +
      "            {\n" +
      "                \"agentid\":2,\n" +
      "                \"name\":\"NAME2\",\n" +
      "                \"round_logo_url\":\"xxxxxx\",\n" +
      "                \"square_logo_url\":\"yyyyyy\",\n" +
      "                \"appid\":5\n" +
      "            }\n" +
      "        ]\n" +
      "    },\n" +
      "    \"edition_info\":\n" +
      "    {\n" +
      "        \"agent\" :\n" +
      "        [\n" +
      "            {\n" +
      "                \"agentid\":1,\n" +
      "                \"edition_id\":\"RLS65535\",\n" +
      "                \"edition_name\":\"协同版\",\n" +
      "                \"app_status\":3,\n" +
      "                \"user_limit\":200,\n" +
      "                \"expired_time\":1541990791,\n" +
      "                \"is_virtual_version\":false,\n" +
      "                \"is_shared_from_other_corp\":true\n" +
      "            },\n" +
      "            {\n" +
      "                \"agentid\":1,\n" +
      "                \"edition_id\":\"RLS65535\",\n" +
      "                \"edition_name\":\"协同版\",\n" +
      "                \"app_status\":3,\n" +
      "                \"user_limit\":200,\n" +
      "                \"expired_time\":1541990791,\n" +
      "                \"is_virtual_version\":false,\n" +
      "                \"is_shared_from_other_corp\":true\n" +
      "            }\n" +
      "        ]\n" +
      "    }\n" +
      "}\n";

    final WxCpTpConfigStorage configStorage = new WxCpTpDefaultConfigImpl();
    tpService.setWxCpTpConfigStorage(configStorage);
    JsonObject jsonObject = new JsonObject();
    String authCorpId = "xxxxx";
    String permanentCode = "xxxxx";
    jsonObject.addProperty("auth_corpid", authCorpId);
    jsonObject.addProperty("permanent_code", permanentCode);
    Mockito.doReturn(returnJson).when(tpService).post(configStorage.getApiUrl(GET_AUTH_INFO), jsonObject.toString());
    WxCpTpAuthInfo authInfo = tpService.getAuthInfo(authCorpId, permanentCode);
    Assert.assertNotNull(authInfo.getAuthCorpInfo().getCorpId());

    final WxCpTpAuthInfo.EditionInfo editionInfo = authInfo.getEditionInfo();
    Assert.assertNotNull(editionInfo);

    final List<WxCpTpAuthInfo.Agent> editionInfoAgents = editionInfo.getAgents();
    Assert.assertTrue(Objects.nonNull(editionInfoAgents) && !editionInfoAgents.isEmpty());

    Assert.assertNotNull(editionInfoAgents.get(0).getExpiredTime());
  }

  /**
   * Test get.
   */
  @Test
  public void testGet() {
  }

  /**
   * Test post.
   */
  @Test
  public void testPost() {
  }

  /**
   * Test execute.
   */
  @Test
  public void testExecute() {
  }

  /**
   * Test execute internal.
   */
  @Test
  public void testExecuteInternal() {
  }

  /**
   * Test set wx cp tp config storage.
   */
  @Test
  public void testSetWxCpTpConfigStorage() {
  }

  /**
   * Test set retry sleep millis.
   */
  @Test
  public void testSetRetrySleepMillis() {
  }

  /**
   * Test set max retry times.
   */
  @Test
  public void testSetMaxRetryTimes() {
  }

  /**
   * Test get tmp dir file.
   */
  @Test
  public void testGetTmpDirFile() {
  }

  /**
   * Test set tmp dir file.
   */
  @Test
  public void testSetTmpDirFile() {
  }

  /**
   * Test get request http.
   */
  @Test
  public void testGetRequestHttp() {
  }

  @Test
  public void testGetCustomizedAuthUrl() throws WxErrorException {
    String state = "test";
    List<String> templateIdList = Arrays.asList("");

    final WxTpCustomizedAuthUrl customizedAuthUrl = wxCpTpService.getCustomizedAuthUrl(state, templateIdList);
    Assert.assertNotNull(customizedAuthUrl);
    Assert.assertEquals((long) customizedAuthUrl.getErrcode(), 0);
  }

  /**
   * 测试敏感接口路径识别、日志脱敏与查询串隐藏.
   */
  @Test
  @SuppressWarnings("unchecked")
  public void testSensitiveRequestRedaction() throws Exception {
    Assert.assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/service/get_provider_token"));
    Assert.assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/service/get_register_info"));
    Assert.assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/sync/contact_sync_success"));
    Assert.assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/service/customer_acquisition/get_bill_list"));
    Assert.assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/service/contact/batchsearch"));
    Assert.assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/agent/set_scope"));
    Assert.assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/agent/get_permissions"));
    Assert.assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/user/list_member_auth"));
    Assert.assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/idconvert/external_tagid"));
    Assert.assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/corp/apply_mass_call_ticket"));
    Assert.assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/corp/get_openid_migration"));
    Assert.assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/license/active_account"));
    Assert.assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/paytool/open_order"));
    Assert.assertTrue(BaseWxCpTpServiceImpl.isSensitiveRequest("https://qyapi.weixin.qq.com/cgi-bin/externalcontact/batch_to_external_userid"));
    Assert.assertEquals(BaseWxCpTpServiceImpl.redactQueryString("https://qyapi.weixin.qq.com/cgi-bin/paytool/open_order?provider_access_token=secret123"),
      "https://qyapi.weixin.qq.com/cgi-bin/paytool/open_order?******");

    WxCpTpServiceImpl client = Mockito.spy(new WxCpTpServiceImpl());
    WxCpTpDefaultConfigImpl cfg = new WxCpTpDefaultConfigImpl();
    cfg.setSuiteId("ww_suite");
    client.setWxCpTpConfigStorage(cfg);
    Mockito.doReturn("secret-suite-token").when(client).getSuiteAccessToken(false);

    RequestExecutor<String, String> executor = Mockito.mock(RequestExecutor.class);
    Mockito.when(executor.execute(Mockito.anyString(), Mockito.anyString(), Mockito.eq(WxType.CP)))
      .thenReturn("{\"permanent_code\":\"secret-perm-code\"}")
      .thenThrow(new WxErrorException(WxError.builder().errorCode(40001).errorMsg("secret-err-detail").build()));

    Logger logger = (Logger) LoggerFactory.getLogger(BaseWxCpTpServiceImpl.class);
    Level previous = logger.getLevel();
    ListAppender<ILoggingEvent> appender = new ListAppender<>();
    appender.start();
    logger.addAppender(appender);
    logger.setLevel(Level.DEBUG);
    try {
      String url = "https://qyapi.weixin.qq.com/cgi-bin/service/get_permanent_code?foo=secret-query";
      String resp = client.execute(executor, url, "{\"auth_code\":\"secret-auth-code\"}", false);
      Assert.assertTrue(resp.contains("secret-perm-code"));

      try {
        client.execute(executor, url, "{\"auth_code\":\"secret-auth-code\"}", false);
        Assert.fail("预期应抛出 WxErrorException");
      } catch (WxErrorException expected) {
        Assert.assertEquals(expected.getError().getErrorCode(), 40001);
      }

      Assert.assertFalse(appender.list.isEmpty());
      for (ILoggingEvent event : appender.list) {
        String msg = event.getFormattedMessage();
        Assert.assertFalse(msg.contains("secret-"), "日志不得泄露敏感凭据: " + msg);
      }
    } finally {
      logger.detachAppender(appender);
      logger.setLevel(previous);
      appender.stop();
    }
  }

  /**
   * 测试 getUserInfo3rd 编码与 getPreAuthUrl 使用可配置 BaseApiUrl.
   */
  @Test
  public void testGetUserInfo3rdEncodingAndPreAuthUrlApiBase() throws Exception {
    WxCpTpServiceImpl client = Mockito.spy(new WxCpTpServiceImpl());
    WxCpTpDefaultConfigImpl cfg = new WxCpTpDefaultConfigImpl();
    cfg.setSuiteId("ww_suite");
    cfg.setBaseApiUrl("https://custom.api.local");
    client.setWxCpTpConfigStorage(cfg);

    Mockito.doReturn("{\"errcode\":0,\"userid\":\"u1\"}")
      .when(client).get("https://custom.api.local" + GET_USERINFO3RD + "?code=a%26b%3Dc", null);
    Assert.assertEquals(client.getUserInfo3rd("a&b=c").getUserId(), "u1");

    Mockito.doReturn("{\"errcode\":0,\"pre_auth_code\":\"pac_1\",\"expires_in\":1200}")
      .when(client).get("https://custom.api.local" + GET_PREAUTH_CODE, null);
    Mockito.doReturn("{\"errcode\":0,\"errmsg\":\"ok\"}")
      .when(client).post(Mockito.eq("https://custom.api.local" + SET_SESSION_INFO), Mockito.anyString());

    String url = client.getPreAuthUrl("https://example.com/cb", "s1", 1);
    Assert.assertTrue(url.contains("pre_auth_code=pac_1"));
    Mockito.verify(client).post(Mockito.eq("https://custom.api.local" + SET_SESSION_INFO), Mockito.anyString());
  }

  /**
   * 测试 BaseWxCpServiceImpl 对手机号批量转外部联系人与获客助手路径的敏感日志屏蔽.
   */
  @Test
  @SuppressWarnings("unchecked")
  public void testBaseWxCpServiceSensitiveLogRedaction() throws Exception {
    WxCpServiceImpl cpService = Mockito.spy(new WxCpServiceImpl());
    WxCpDefaultConfigImpl cfg = new WxCpDefaultConfigImpl();
    cfg.setCorpId("ww_cp");
    cpService.setWxCpConfigStorage(cfg);
    Mockito.doReturn("secret-corp-token").when(cpService).getAccessToken(false);

    RequestExecutor<String, String> executor = Mockito.mock(RequestExecutor.class);
    Mockito.when(executor.execute(Mockito.anyString(), Mockito.anyString(), Mockito.eq(WxType.CP)))
      .thenReturn("{\"errcode\":0,\"keys\":[\"secret-once-key\"]}");

    Logger logger = (Logger) LoggerFactory.getLogger(BaseWxCpServiceImpl.class);
    Level previous = logger.getLevel();
    ListAppender<ILoggingEvent> appender = new ListAppender<>();
    appender.start();
    logger.addAppender(appender);
    logger.setLevel(Level.DEBUG);
    try {
      String url1 = "https://qyapi.weixin.qq.com/cgi-bin/externalcontact/batch_to_external_userid";
      String url2 = "https://qyapi.weixin.qq.com/cgi-bin/externalcontact/customer_acquisition/create_once_key";
      cpService.execute(executor, url1, "{\"mobiles\":[\"secret-13800001111\"]}");
      cpService.execute(executor, url2, "{\"link_id\":\"secret-link\"}");

      Assert.assertFalse(appender.list.isEmpty());
      for (ILoggingEvent event : appender.list) {
        String msg = event.getFormattedMessage();
        Assert.assertFalse(msg.contains("secret-"), "BaseWxCpServiceImpl 日志不得泄露敏感数据: " + msg);
      }
    } finally {
      logger.detachAppender(appender);
      logger.setLevel(previous);
      appender.stop();
    }
  }

  /**
   * 测试 JoddHttpClient 获取 suite_access_token 发生 HttpException 时的脱敏处理.
   */
  @Test
  public void testJoddHttpGetSuiteAccessTokenExceptionRedaction() throws Exception {
    WxCpTpServiceJoddHttpImpl joddService = new WxCpTpServiceJoddHttpImpl();
    WxCpTpDefaultConfigImpl cfg = new WxCpTpDefaultConfigImpl();
    cfg.setSuiteId("ww_suite");
    cfg.setSuiteSecret("SECRET_SUITE_SECRET");
    cfg.updateSuiteTicket("SECRET_SUITE_TICKET", 7200);
    joddService.setWxCpTpConfigStorage(cfg);

    HttpConnectionProvider provider = Mockito.mock(HttpConnectionProvider.class);
    Mockito.when(provider.createHttpConnection(Mockito.any(HttpRequest.class)))
      .thenThrow(new HttpException("connect fail with SECRET_SUITE_SECRET"));
    java.lang.reflect.Field field = WxCpTpServiceJoddHttpImpl.class.getDeclaredField("httpClient");
    field.setAccessible(true);
    field.set(joddService, provider);

    try {
      joddService.getSuiteAccessToken(true);
      Assert.fail("预期应抛出脱敏后的 WxRuntimeException");
    } catch (WxRuntimeException e) {
      Assert.assertFalse(e.getMessage().contains("SECRET_SUITE_SECRET"));
    }
  }
}
