package me.chanjar.weixin.cp.api;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.inject.Binder;
import com.google.inject.Module;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.test.MockWeixinServer;
import me.chanjar.weixin.common.util.xml.XStreamInitializer;
import me.chanjar.weixin.cp.api.impl.WxCpServiceImpl;
import me.chanjar.weixin.cp.config.impl.WxCpDefaultConfigImpl;
import org.apache.http.impl.client.CloseableHttpClient;

import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * The type Api test module.
 */
@Slf4j
public class ApiTestModule implements Module {
  private static final String TEST_CONFIG_XML = "test-config.xml";
  private static volatile MockWeixinServer sharedMockServer;
  /**
   * The Config.
   */
  protected WxXmlCpInMemoryConfigStorage config;

  public static MockWeixinServer getMockServer() {
    return sharedMockServer;
  }

  public static synchronized MockWeixinServer getOrStartMockServer() throws IOException {
    if (sharedMockServer != null) {
      return sharedMockServer;
    }
    MockWeixinServer mockServer = new MockWeixinServer().start();
    Runtime.getRuntime().addShutdownHook(new Thread(mockServer::close));

    final AtomicInteger tokenSeq = new AtomicInteger(0);
    mockServer.stubHandler("/cgi-bin/gettoken", req -> MockWeixinServer.MockResponse.json(200,
      "{\"errcode\":0,\"errmsg\":\"ok\",\"access_token\":\"mock_cp_access_token_" + tokenSeq.incrementAndGet() + "\",\"expires_in\":7200}"));
    mockServer.stubJson("/cgi-bin/get_jsapi_ticket",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"ticket\":\"mock_cp_jsapi_ticket\",\"expires_in\":7200}");
    mockServer.stubJson("/cgi-bin/ticket/get",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"ticket\":\"mock_cp_agent_ticket\",\"expires_in\":7200}");
    mockServer.stubJson("/cgi-bin/getcallbackip",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"ip_list\":[\"127.0.0.1\",\"127.0.0.2\"]}");
    mockServer.stubJson("/cgi-bin/get_api_domain_ip",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"ip_list\":[\"127.0.0.1\",\"127.0.0.2\"]}");

    byte[] mockPng = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
    mockServer.stubJson("/cgi-bin/media/upload",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"type\":\"image\",\"media_id\":\"mock_cp_media_id\",\"created_at\":\"1700000000\"}");
    mockServer.stubHandler("/cgi-bin/media/get", req ->
      new MockWeixinServer.MockResponse(200, "image/png", mockPng)
        .withHeader("Content-disposition", "attachment; filename=\"mock.png\""));
    mockServer.stubHandler("/cgi-bin/media/get/jssdk", req ->
      new MockWeixinServer.MockResponse(200, "audio/speex", mockPng)
        .withHeader("Content-disposition", "attachment; filename=\"mock.speex\""));
    mockServer.stubJson("/cgi-bin/media/uploadimg",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"url\":\"https://wework.qpic.cn/mock_img.png\"}");

    // Message & webhook stubs
    mockServer.stubJson("/cgi-bin/message/send",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"msgid\":\"mock_cp_msgid\",\"invaliduser\":\"\",\"invalidparty\":\"\",\"invalidtag\":\"\"}");
    mockServer.stubJson("/cgi-bin/linkedcorp/message/send",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"invaliduser\":[]}");
    mockServer.stubJson("/cgi-bin/message/get_statistics",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"statistics\":[{\"agentid\":1000001,\"app_name\":\"mock\",\"count\":1}]}");
    mockServer.stubJson("/cgi-bin/externalcontact/message/send",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"fail_list\":[]}");

    // Third-party & CorpGroup stubs
    mockServer.stubHandler("/cgi-bin/service/get_suite_token", req -> MockWeixinServer.MockResponse.json(200,
      "{\"errcode\":0,\"errmsg\":\"ok\",\"suite_access_token\":\"mock_suite_token_" + tokenSeq.incrementAndGet() + "\",\"expires_in\":7200}"));
    mockServer.stubHandler("/cgi-bin/service/get_provider_token", req -> MockWeixinServer.MockResponse.json(200,
      "{\"errcode\":0,\"errmsg\":\"ok\",\"provider_access_token\":\"mock_provider_token_" + tokenSeq.incrementAndGet() + "\",\"expires_in\":7200}"));
    mockServer.stubHandler("/cgi-bin/service/get_corp_token", req -> MockWeixinServer.MockResponse.json(200,
      "{\"errcode\":0,\"errmsg\":\"ok\",\"access_token\":\"mock_tp_corp_token_" + tokenSeq.incrementAndGet() + "\",\"expires_in\":7200}"));
    mockServer.stubJson("/cgi-bin/service/get_jsapi_ticket",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"ticket\":\"mock_tp_jsapi_ticket\",\"expires_in\":7200}");
    mockServer.stubJson("/cgi-bin/service/corpid_to_opencorpid",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"open_corpid\":\"mock_open_corpid\"}");
    mockServer.stubJson("/cgi-bin/service/get_customized_auth_url",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"qrcode_url\":\"https://open.work.weixin.qq.com/mock_auth\"}");
    mockServer.stubJson("/cgi-bin/corpgroup/corp/gettoken",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"access_token\":\"mock_cg_access_token\",\"expires_in\":7200}");
    mockServer.stubJson("/cgi-bin/corpgroup/miniprogram/transfer_session",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"userid\":\"mock_userid\",\"session_key\":\"mock_session_key\"}");
    mockServer.stubJson("/cgi-bin/corpgroup/corp/list_app_share_info",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"corp_list\":[{\"corpid\":\"mock_sub_corp\",\"name\":\"mock_sub\",\"agentid\":1000001}]}");
    mockServer.stubJson("/cgi-bin/linkedcorp/agent/get_perm_list",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"userids\":[\"mock_userid\"],\"department_ids\":[\"1\"]}");
    mockServer.stubJson("/cgi-bin/linkedcorp/user/get",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"user_info\":{\"userid\":\"mock_userid\",\"name\":\"mock\"}}");
    mockServer.stubJson("/cgi-bin/linkedcorp/user/simplelist",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"userlist\":[{\"userid\":\"mock_userid\",\"name\":\"mock\"}]}");
    mockServer.stubJson("/cgi-bin/linkedcorp/user/list",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"userlist\":[{\"userid\":\"mock_userid\",\"name\":\"mock\"}]}");
    mockServer.stubJson("/cgi-bin/linkedcorp/department/list",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"department_list\":[{\"department_id\":\"1\",\"department_name\":\"mock_dept\"}]}");

    // Agent & Menu & Department & Tag & User stubs
    mockServer.stubJson("/cgi-bin/agent/get",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"agentid\":1000001,\"name\":\"mock_agent\",\"square_logo_url\":\"https://wework.qpic.cn/logo.png\","
        + "\"allow_userinfos\":{\"user\":[{\"userid\":\"mock_userid\"}]},\"allow_partys\":{\"partyid\":[1]},\"allow_tags\":{\"tagid\":[1]}}");
    mockServer.stubJson("/cgi-bin/agent/list",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"agentlist\":[{\"agentid\":1000001,\"name\":\"mock_agent\",\"square_logo_url\":\"https://wework.qpic.cn/logo.png\"}]}");
    mockServer.stubJson("/cgi-bin/agent/get_admin_list",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"admin\":[{\"userid\":\"mock_userid\",\"auth_type\":1}]}");
    mockServer.stubJson("/cgi-bin/menu/get",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"button\":[{\"type\":\"click\",\"name\":\"mock_btn\",\"key\":\"mock_key\"}]}");
    mockServer.stubJson("/cgi-bin/department/create", "{\"errcode\":0,\"errmsg\":\"ok\",\"id\":2}");
    mockServer.stubJson("/cgi-bin/department/get",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"department\":{\"id\":1,\"name\":\"mock_dept\",\"parentid\":0,\"order\":1}}");
    mockServer.stubJson("/cgi-bin/department/list",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"department\":[{\"id\":1,\"name\":\"mock_dept\",\"parentid\":0,\"order\":1}]}");
    mockServer.stubJson("/cgi-bin/department/simplelist",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"department_id\":[{\"id\":1,\"parentid\":0,\"order\":1}]}");
    mockServer.stubJson("/cgi-bin/tag/create", "{\"errcode\":0,\"errmsg\":\"ok\",\"tagid\":100}");
    mockServer.stubJson("/cgi-bin/tag/list", "{\"errcode\":0,\"errmsg\":\"ok\",\"taglist\":[{\"tagid\":100,\"tagname\":\"测试标签-001\"}]}");
    mockServer.stubJson("/cgi-bin/tag/get",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"tagname\":\"测试标签-001\",\"userlist\":[{\"userid\":\"u1\",\"name\":\"n1\"},{\"userid\":\"u2\",\"name\":\"n2\"}],\"partylist\":[1,2,3]}");
    mockServer.stubJson("/cgi-bin/user/get",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"userid\":\"mock_userid\",\"name\":\"mock_user\",\"department\":[1]}");
    mockServer.stubJson("/cgi-bin/user/list",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"userlist\":[{\"userid\":\"mock_userid\",\"name\":\"mock_user\",\"department\":[1]}]}");
    mockServer.stubJson("/cgi-bin/user/simplelist",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"userlist\":[{\"userid\":\"mock_userid\",\"name\":\"mock_user\",\"department\":[1]}]}");
    mockServer.stubJson("/cgi-bin/user/getuserid", "{\"errcode\":0,\"errmsg\":\"ok\",\"userid\":\"mock_userid\"}");
    mockServer.stubJson("/cgi-bin/user/get_userid_by_email", "{\"errcode\":0,\"errmsg\":\"ok\",\"userid\":\"mock_userid\"}");
    mockServer.stubJson("/cgi-bin/user/convert_to_openid", "{\"errcode\":0,\"errmsg\":\"ok\",\"openid\":\"mock_openid\",\"appid\":\"mock_appid\"}");
    mockServer.stubJson("/cgi-bin/user/convert_to_userid", "{\"errcode\":0,\"errmsg\":\"ok\",\"userid\":\"mock_userid\"}");
    mockServer.stubJson("/cgi-bin/user/get_active_stat", "{\"errcode\":0,\"errmsg\":\"ok\",\"active_cnt\":10}");
    mockServer.stubJson("/cgi-bin/user/list_id", "{\"errcode\":0,\"errmsg\":\"ok\",\"dept_user\":[{\"userid\":\"mock_userid\",\"department\":1}]}");
    mockServer.stubJson("/cgi-bin/corp/get_join_qrcode", "{\"errcode\":0,\"errmsg\":\"ok\",\"join_qrcode\":\"https://work.weixin.qq.com/qr/mock\"}");

    // AppChat, Todo, Meeting, OA, HR, ExternalContact, Living, WeDrive, School, MsgAudit
    mockServer.stubHandler("/cgi-bin/appchat/create", req -> {
      JsonObject body = parseJson(req.getBody());
      String chatId = body != null && body.has("chatid") ? body.get("chatid").getAsString() : "mock_chat_id";
      return MockWeixinServer.MockResponse.json(200, "{\"errcode\":0,\"errmsg\":\"ok\",\"chatid\":\"" + chatId + "\"}");
    });
    mockServer.stubJson("/cgi-bin/appchat/get",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"chat_info\":{\"chatid\":\"mock_chat_id\",\"name\":\"测试群聊\",\"owner\":\"mock_userid\",\"userlist\":[\"u1\",\"u2\",\"u3\"]}}");

    final AtomicReference<String> todoJsonRef = new AtomicReference<>(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"todo_id\":\"17c7d2bd9f20d652840f72f59e796AAA\",\"status\":1,\"title\":\"mock_todo\"}");
    mockServer.stubHandler("/cgi-bin/todo/update", req -> {
      JsonObject body = parseJson(req.getBody());
      if (body != null) {
        body.addProperty("errcode", 0);
        body.addProperty("errmsg", "ok");
        todoJsonRef.set(body.toString());
      }
      return MockWeixinServer.MockResponse.json(200, "{\"errcode\":0,\"errmsg\":\"ok\"}");
    });
    mockServer.stubHandler("/cgi-bin/todo/get", req -> MockWeixinServer.MockResponse.json(200, todoJsonRef.get()));

    mockServer.stubJson("/cgi-bin/meeting/create", "{\"errcode\":0,\"errmsg\":\"ok\",\"meetingid\":\"mock_meeting_id\"}");
    mockServer.stubJson("/cgi-bin/meeting/get_info", "{\"errcode\":0,\"errmsg\":\"ok\",\"meetingid\":\"mock_meeting_id\",\"title\":\"mock\"}");
    mockServer.stubJson("/cgi-bin/meeting/get_user_meetingid", "{\"errcode\":0,\"errmsg\":\"ok\",\"meetingid_list\":[\"mock_meeting_id\"]}");
    mockServer.stubJson("/cgi-bin/oa/calendar/add", "{\"errcode\":0,\"errmsg\":\"ok\",\"cal_id\":\"mock_cal_id\"}");
    mockServer.stubJson("/cgi-bin/oa/calendar/get",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"calendar_list\":[{\"cal_id\":\"mock_cal_id\",\"organizer\":\"binary\",\"title\":\"mock\"}]}");
    mockServer.stubJson("/cgi-bin/oa/meetingroom/add", "{\"errcode\":0,\"errmsg\":\"ok\",\"meetingroom_id\":1}");
    mockServer.stubJson("/cgi-bin/oa/meetingroom/list",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"meetingroom_list\":[{\"meetingroom_id\":1,\"name\":\"mock_room\",\"capacity\":10}]}");
    mockServer.stubJson("/cgi-bin/oa/applyevent", "{\"errcode\":0,\"errmsg\":\"ok\",\"sp_no\":\"202601010001\"}");
    mockServer.stubJson("/cgi-bin/checkin/getcheckindata", "{\"errcode\":0,\"errmsg\":\"ok\",\"checkindata\":[]}");
    mockServer.stubJson("/cgi-bin/checkin/getcheckin_daydata", "{\"errcode\":0,\"errmsg\":\"ok\",\"datas\":[]}");
    mockServer.stubJson("/cgi-bin/checkin/getcheckin_monthdata", "{\"errcode\":0,\"errmsg\":\"ok\",\"datas\":[]}");
    mockServer.stubJson("/cgi-bin/checkin/getcheckinoption", "{\"errcode\":0,\"errmsg\":\"ok\",\"info\":[]}");
    mockServer.stubJson("/cgi-bin/checkin/getcheckinschedulist", "{\"errcode\":0,\"errmsg\":\"ok\",\"schedule_list\":[]}");
    mockServer.stubJson("/cgi-bin/checkin/getcorpcheckinoption", "{\"errcode\":0,\"errmsg\":\"ok\",\"group\":[]}");
    mockServer.stubJson("/cgi-bin/corp/getapprovaldata", "{\"errcode\":0,\"errmsg\":\"ok\",\"data\":[]}");
    mockServer.stubJson("/cgi-bin/corp/getopenapprovaldata", "{\"errcode\":0,\"errmsg\":\"ok\",\"data\":{\"ThirdNo\":\"943225459735269376\",\"OpenSpName\":\"mock\"}}");

    mockServer.stubJson("/cgi-bin/hr/get_fields",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"group_list\":[{\"group_id\":1,\"group_name\":\"基础信息\",\"field_list\":[{\"fieldid\":1,\"field_name\":\"姓名\",\"field_type\":1,\"is_must\":true}]}]}");
    mockServer.stubJson("/cgi-bin/hr/get_staff_info",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"field_info\":[{\"fieldid\":1,\"field_type\":1,\"field_value\":{\"text_value\":\"mock\"}}]}");

    mockServer.stubJson("/cgi-bin/externalcontact/list", "{\"errcode\":0,\"errmsg\":\"ok\",\"external_userid\":[\"mock_external_userid\"]}");
    mockServer.stubJson("/cgi-bin/externalcontact/get_follow_user_list", "{\"errcode\":0,\"errmsg\":\"ok\",\"follow_user\":[\"mock_userid\"]}");
    mockServer.stubJson("/cgi-bin/externalcontact/get", "{\"errcode\":0,\"errmsg\":\"ok\",\"external_contact\":{\"external_userid\":\"mock_external_userid\",\"name\":\"mock\"}}");
    mockServer.stubJson("/cgi-bin/externalcontact/add_contact_way", "{\"errcode\":0,\"errmsg\":\"ok\",\"config_id\":\"mock_config_id\"}");
    mockServer.stubJson("/cgi-bin/externalcontact/get_contact_way", "{\"errcode\":0,\"errmsg\":\"ok\",\"contact_way\":{\"config_id\":\"mock_config_id\"}}");
    mockServer.stubJson("/cgi-bin/externalcontact/list_contact_way", "{\"errcode\":0,\"errmsg\":\"ok\",\"contact_way\":[]}");
    mockServer.stubJson("/cgi-bin/externalcontact/convert_to_openid", "{\"errcode\":0,\"errmsg\":\"ok\",\"openid\":\"mock_openid\"}");
    mockServer.stubJson("/cgi-bin/externalcontact/get_subscribe_mode", "{\"errcode\":0,\"errmsg\":\"ok\",\"subscribe_mode\":1}");
    mockServer.stubJson("/cgi-bin/externalcontact/get_subscribe_qr_code",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"qrcode_big\":\"https://mock.url/b\",\"qrcode_middle\":\"https://mock.url/m\",\"qrcode_thumb\":\"https://mock.url/t\"}");

    mockServer.stubJson("/cgi-bin/living/create", "{\"errcode\":0,\"errmsg\":\"ok\",\"livingid\":\"mock_living_id\"}");
    mockServer.stubJson("/cgi-bin/living/get_living_code", "{\"errcode\":0,\"errmsg\":\"ok\",\"living_code\":\"mock_code\"}");
    mockServer.stubJson("/cgi-bin/living/get_living_info", "{\"errcode\":0,\"errmsg\":\"ok\",\"living_info\":{\"theme\":\"mock_living\"}}");
    mockServer.stubJson("/cgi-bin/living/get_watch_stat", "{\"errcode\":0,\"errmsg\":\"ok\",\"ending\":1,\"stat_info\":{\"users\":[],\"external_users\":[]}}");
    mockServer.stubJson("/cgi-bin/living/get_user_all_livingid", "{\"errcode\":0,\"errmsg\":\"ok\",\"livingid_list\":[\"mock_living_id\"]}");
    mockServer.stubJson("/cgi-bin/school/living/get_living_info", "{\"errcode\":0,\"errmsg\":\"ok\",\"living_info\":{\"theme\":\"mock_school_living\"}}");
    mockServer.stubJson("/cgi-bin/school/living/get_watch_stat", "{\"errcode\":0,\"errmsg\":\"ok\",\"ending\":1,\"stat_info\":{\"students\":[],\"visitors\":[]}}");
    mockServer.stubJson("/cgi-bin/school/living/get_unwatch_stat", "{\"errcode\":0,\"errmsg\":\"ok\",\"ending\":1,\"stat_info\":{\"students\":[]}}");

    mockServer.stubJson("/cgi-bin/wedrive/file_share", "{\"errcode\":0,\"errmsg\":\"ok\",\"share_url\":\"https://doc.weixin.qq.com/share/mock\"}");
    mockServer.stubJson("/cgi-bin/wedrive/file_info", "{\"errcode\":0,\"errmsg\":\"ok\",\"file_info\":{\"fileid\":\"mock_file_id\"}}");
    mockServer.stubJson("/cgi-bin/wedrive/file_move", "{\"errcode\":0,\"errmsg\":\"ok\",\"file_list\":{\"item\":[]}}");
    mockServer.stubJson("/cgi-bin/wedrive/file_create", "{\"errcode\":0,\"errmsg\":\"ok\",\"fileid\":\"mock_file_id\"}");
    mockServer.stubJson("/cgi-bin/wedrive/file_download", "{\"errcode\":0,\"errmsg\":\"ok\",\"download_url\":\"https://mock.url/file\"}");
    mockServer.stubJson("/cgi-bin/wedrive/file_upload", "{\"errcode\":0,\"errmsg\":\"ok\",\"fileid\":\"mock_file_id\"}");
    mockServer.stubJson("/cgi-bin/wedrive/file_rename", "{\"errcode\":0,\"errmsg\":\"ok\",\"file_info\":{\"fileid\":\"mock_file_id\",\"file_name\":\"renamed\"}}");
    mockServer.stubJson("/cgi-bin/wedrive/file_list", "{\"errcode\":0,\"errmsg\":\"ok\",\"has_more\":false,\"file_list\":{\"item\":[]}}");
    mockServer.stubJson("/cgi-bin/wedrive/space_share", "{\"errcode\":0,\"errmsg\":\"ok\",\"space_share_url\":\"https://doc.weixin.qq.com/space/mock\"}");
    mockServer.stubJson("/cgi-bin/wedrive/space_info", "{\"errcode\":0,\"errmsg\":\"ok\",\"space_info\":{\"spaceid\":\"mock_space_id\"}}");
    mockServer.stubJson("/cgi-bin/wedrive/space_create", "{\"errcode\":0,\"errmsg\":\"ok\",\"spaceid\":\"mock_space_id\"}");

    mockServer.stubJson("/cgi-bin/health/get_report_answer", "{\"errcode\":0,\"errmsg\":\"ok\",\"answers\":[]}");
    mockServer.stubJson("/cgi-bin/health/get_report_jobids", "{\"errcode\":0,\"errmsg\":\"ok\",\"jobids\":[\"mock_job_id\"]}");
    mockServer.stubJson("/cgi-bin/health/get_report_job_info", "{\"errcode\":0,\"errmsg\":\"ok\",\"job_info\":{\"title\":\"mock\"}}");
    mockServer.stubJson("/cgi-bin/health/get_health_report_stat", "{\"errcode\":0,\"errmsg\":\"ok\",\"pv\":1,\"uv\":1}");
    mockServer.stubJson("/cgi-bin/school/user/list_parent",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"parents\":[{\"parent_userid\":\"parent_1\",\"mobile\":\"13079226621\",\"is_subscribe\":1,\"children\":[{\"student_userid\":\"zhangsan\",\"relation\":\"爸爸\",\"name\":\"张三\"}]}]}");
    mockServer.stubJson("/cgi-bin/school/user/list", "{\"errcode\":0,\"errmsg\":\"ok\",\"students\":[{\"student_userid\":\"zhangsan\",\"name\":\"张三\"}]}");
    mockServer.stubJson("/cgi-bin/school/user/get", "{\"errcode\":0,\"errmsg\":\"ok\",\"user_type\":1,\"student\":{\"student_userid\":\"zhangsan\",\"name\":\"张三\"}}");
    mockServer.stubJson("/cgi-bin/school/agent/get_allow_scope", "{\"errcode\":0,\"errmsg\":\"ok\",\"allow_scope\":{\"students\":[],\"departments\":{\"partyid\":[1]}}}");
    mockServer.stubJson("/cgi-bin/school/department/create", "{\"errcode\":0,\"errmsg\":\"ok\",\"id\":1}");
    mockServer.stubJson("/cgi-bin/school/department/list", "{\"errcode\":0,\"errmsg\":\"ok\",\"departments\":[{\"name\":\"一年级\",\"id\":1,\"parentid\":0}]}");

    mockServer.stubJson("/cgi-bin/msgaudit/get_permit_user_list", "{\"errcode\":0,\"errmsg\":\"ok\",\"ids\":[\"mock_userid\"]}");
    mockServer.stubJson("/cgi-bin/msgaudit/check_single_agree", "{\"errcode\":0,\"errmsg\":\"ok\",\"agreeinfo\":[]}");
    mockServer.stubJson("/cgi-bin/msgaudit/groupchat/get", "{\"errcode\":0,\"errmsg\":\"ok\",\"roomname\":\"mock_room\",\"creator\":\"u1\",\"members\":[]}");

    sharedMockServer = mockServer;
    return mockServer;
  }

  public static WxXmlCpInMemoryConfigStorage createMockConfig(String baseUrl) {
    WxXmlCpInMemoryConfigStorage cfg = new WxXmlCpInMemoryConfigStorage();
    cfg.setCorpId("mock_cp_corpid");
    cfg.setCorpSecret("mock_cp_secret");
    cfg.setContactSecret("mock_cp_contact_secret");
    cfg.setMsgAuditSecret("mock_cp_msgaudit_secret");
    cfg.setAgentId(1000001);
    cfg.setToken("mock_cp_token");
    cfg.setAesKey("jWmYm7qr5nMoAUwZRjGtBxmz3KA1tkAj3ykkR6q2B2C");
    cfg.setUserId("mock_userid");
    cfg.setDepartmentId("1");
    cfg.setTagId("1");
    cfg.setExternalUserId("mock_external_userid");
    cfg.setWebhookKey("mock_webhook_key");
    cfg.setBaseApiUrl(baseUrl);
    return cfg;
  }

  public static WxCpService createTestService() {
    try {
      if (MockWeixinServer.isLiveMode()) {
        try (InputStream inputStream = ClassLoader.getSystemResourceAsStream(TEST_CONFIG_XML)) {
          if (inputStream == null) {
            throw new WxRuntimeException("测试配置文件【" + TEST_CONFIG_XML + "】未找到，请参照test-config-sample.xml文件生成");
          }
          WxXmlCpInMemoryConfigStorage liveConfig = fromXml(WxXmlCpInMemoryConfigStorage.class, inputStream);
          WxCpServiceImpl service = new WxCpServiceImpl();
          service.setWxCpConfigStorage(liveConfig);
          return service;
        }
      }
      MockWeixinServer mockServer = getOrStartMockServer();
      WxXmlCpInMemoryConfigStorage mockConfig = createMockConfig(mockServer.getBaseUrl());
      WxCpServiceImpl service = new MockWxCpServiceImpl(mockServer);
      service.setWxCpConfigStorage(mockConfig);
      return service;
    } catch (IOException e) {
      throw new WxRuntimeException("初始化企业微信测试服务失败", e);
    }
  }

  public static class MockWxCpServiceImpl extends WxCpServiceImpl {
    private final MockWeixinServer mockServer;
    private CloseableHttpClient redirectingClient;

    public MockWxCpServiceImpl(MockWeixinServer mockServer) {
      this.mockServer = mockServer;
    }

    @Override
    public CloseableHttpClient getRequestHttpClient() {
      if (this.redirectingClient == null) {
        CloseableHttpClient delegate = super.getRequestHttpClient();
        if (delegate != null) {
          this.redirectingClient = MockWeixinServer.createRedirectingApacheClient(delegate, mockServer);
        }
      }
      return this.redirectingClient != null ? this.redirectingClient : super.getRequestHttpClient();
    }
  }

  private static JsonObject parseJson(String body) {
    if (body == null || body.trim().isEmpty()) {
      return null;
    }
    try {
      JsonElement el = JsonParser.parseString(body);
      return el.isJsonObject() ? el.getAsJsonObject() : null;
    } catch (Exception ignored) {
      return null;
    }
  }

  private static <T> T fromXml(Class<T> clazz, InputStream is) {
    XStream xstream = XStreamInitializer.getInstance();
    xstream.alias("xml", clazz);
    xstream.processAnnotations(clazz);
    return (T) xstream.fromXML(is);
  }

  @Override
  public void configure(Binder binder) {
    WxCpService wxService = createTestService();
    this.config = (WxXmlCpInMemoryConfigStorage) wxService.getWxCpConfigStorage();
    binder.bind(WxCpService.class).toInstance(wxService);
    if (wxService instanceof WxCpServiceImpl) {
      binder.bind(WxCpServiceImpl.class).toInstance((WxCpServiceImpl) wxService);
    }
    binder.bind(WxXmlCpInMemoryConfigStorage.class).toInstance(this.config);
  }

  /**
   * The type Wx xml cp in memory config storage.
   */
  @Data
  @EqualsAndHashCode(callSuper = true)
  @XStreamAlias("xml")
  public static class WxXmlCpInMemoryConfigStorage extends WxCpDefaultConfigImpl {
    private static final long serialVersionUID = -4521839921547374822L;

    /**
     * The User id.
     */
    protected String userId;
    /**
     * The Department id.
     */
    protected String departmentId;
    /**
     * The Tag id.
     */
    protected String tagId;
    /**
     * The External user id.
     */
    protected String externalUserId;
  }

}
