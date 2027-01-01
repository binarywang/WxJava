package me.chanjar.weixin.mp.api.test;

import me.chanjar.weixin.common.util.xml.WxXmlMapper;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.test.MockWeixinServer;
import me.chanjar.weixin.mp.api.impl.WxMpServiceHttpClientImpl;
import me.chanjar.weixin.mp.config.WxMpHostConfig;
import org.apache.http.impl.client.CloseableHttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.inject.Binder;
import com.google.inject.Module;
import me.chanjar.weixin.mp.config.WxMpConfigStorage;
import me.chanjar.weixin.mp.api.WxMpService;

public class ApiTestModule implements Module {
  private final Logger log = LoggerFactory.getLogger(this.getClass());
  private static final String TEST_CONFIG_XML = "test-config.xml";
  private static volatile MockWeixinServer sharedMockServer;

  public static MockWeixinServer getMockServer() {
    return sharedMockServer;
  }

  @Override
  public void configure(Binder binder) {
    try {
      TestConfigStorage config;
      WxMpService mpService;

      if (MockWeixinServer.isLiveMode()) {
        try (InputStream inputStream = ClassLoader.getSystemResourceAsStream(TEST_CONFIG_XML)) {
          if (inputStream == null) {
            throw new WxRuntimeException("测试配置文件【" + TEST_CONFIG_XML + "】未找到，请参照test-config-sample.xml文件生成");
          }
          config = this.fromXml(TestConfigStorage.class, inputStream);
        }
        config.setAccessTokenLock(new ReentrantLock());
        mpService = new WxMpServiceHttpClientImpl();
      } else {
        MockWeixinServer mockServer = startMockServer();
        config = createMockConfig(mockServer.getBaseUrl());
        mpService = new WxMpServiceHttpClientImpl() {
          private CloseableHttpClient redirectingClient;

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
        };
      }

      mpService.setWxMpConfigStorage(config);

      binder.bind(WxMpConfigStorage.class).toInstance(config);
      binder.bind(WxMpService.class).toInstance(mpService);
    } catch (IOException e) {
      this.log.error(e.getMessage(), e);
      throw new WxRuntimeException("初始化公众号测试模块失败", e);
    }
  }

  private static synchronized MockWeixinServer startMockServer() throws IOException {
    if (sharedMockServer != null) {
      return sharedMockServer;
    }
    MockWeixinServer mockServer = new MockWeixinServer().start();
    Runtime.getRuntime().addShutdownHook(new Thread(mockServer::close));

    final AtomicInteger tokenSeq = new AtomicInteger(0);
    mockServer.stubHandler("/cgi-bin/token", req -> MockWeixinServer.MockResponse.json(200,
      "{\"access_token\":\"mock_mp_access_token_" + tokenSeq.incrementAndGet() + "\",\"expires_in\":7200}"));
    mockServer.stubHandler("/cgi-bin/stable_token", req -> MockWeixinServer.MockResponse.json(200,
      "{\"access_token\":\"mock_mp_stable_token_" + tokenSeq.incrementAndGet() + "\",\"expires_in\":7200}"));

    mockServer.stubJson("/sns/oauth2/access_token",
      "{\"access_token\":\"mock_oauth_token\",\"openid\":\"mock_openid\",\"expires_in\":7200}");
    mockServer.stubJson("/sns/userinfo", "{\"openid\":\"mock_openid\",\"nickname\":\"mock_user\"}");

    byte[] mockPng = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
    mockServer.stubJson("/cgi-bin/callback/check",
      "{\"dns\":[{\"ip\":\"127.0.0.1\",\"real_operator\":\"MOCK\"}],\"ping\":[{\"ip\":\"127.0.0.1\",\"from_operator\":\"MOCK\",\"package_loss\":\"0%\",\"time\":\"1ms\"}]}");
    mockServer.stubJson("/cgi-bin/getcallbackip", "{\"ip_list\":[\"127.0.0.1\",\"127.0.0.2\"]}");
    mockServer.stubHandler("/cgi-bin/shorturl", req -> {
      if (req.getBody() != null && req.getBody().contains("redirect_count=1")) {
        return MockWeixinServer.MockResponse.json(200, "{\"errcode\":40007,\"errmsg\":\"invalid redirect_count\"}");
      }
      return MockWeixinServer.MockResponse.json(200, "{\"errcode\":0,\"errmsg\":\"ok\",\"short_url\":\"https://w.url.cn/s/mock\"}");
    });
    mockServer.stubJson("/cgi-bin/ticket/getticket",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"ticket\":\"mock_ticket\",\"expires_in\":7200}");
    mockServer.stubJson("/cgi-bin/get_current_autoreply_info",
      "{\"is_add_friend_reply_open\":1,\"is_autoreply_open\":1,\"add_friend_autoreply_info\":{\"type\":\"text\",\"content\":\"welcome\"},\"message_default_autoreply_info\":{\"type\":\"text\",\"content\":\"default\"}}");

    // Media & Material stubs
    final AtomicInteger mediaSeq = new AtomicInteger(0);
    final AtomicInteger voiceCount = new AtomicInteger(1);
    final AtomicInteger videoCount = new AtomicInteger(1);
    final AtomicInteger imageCount = new AtomicInteger(1);
    final AtomicInteger newsCount = new AtomicInteger(1);
    final Map<String, String> materialTypes = new ConcurrentHashMap<>();
    final Map<String, JsonArray> materialNewsStore = new ConcurrentHashMap<>();
    materialTypes.put("mock_single_news_media", "news");
    materialTypes.put("mock_multi_news_media", "news");
    JsonArray singleNews = parseJson("{\"articles\":[{\"title\":\"single title\",\"thumb_media_id\":\"mock_thumb\",\"show_cover_pic\":1,\"author\":\"author\",\"digest\":\"digest\",\"content\":\"single content\",\"url\":\"https://mp.weixin.qq.com/s/1\",\"content_source_url\":\"https://github.com/Wechat-Group/WxJava\"}]}").getAsJsonArray("articles");
    JsonArray multiNews = parseJson("{\"articles\":[{\"title\":\"multi title1\",\"thumb_media_id\":\"mock_thumb\",\"show_cover_pic\":1,\"author\":\"author1\",\"digest\":\"\",\"content\":\"content 1\",\"url\":\"https://mp.weixin.qq.com/s/1\",\"content_source_url\":\"https://github.com/Wechat-Group/WxJava\"},{\"title\":\"multi title2\",\"thumb_media_id\":\"mock_thumb\",\"show_cover_pic\":1,\"author\":\"author2\",\"digest\":\"\",\"content\":\"content 2\",\"url\":\"https://mp.weixin.qq.com/s/2\",\"content_source_url\":\"https://github.com/Wechat-Group/WxJava\"}]}").getAsJsonArray("articles");
    materialNewsStore.put("mock_single_news_media", singleNews);
    materialNewsStore.put("mock_multi_news_media", multiNews);

    mockServer.stubHandler("/cgi-bin/media/upload", req -> {
      int id = mediaSeq.incrementAndGet();
      String type = getQueryParam(req.getRawQuery(), "type");
      if ("thumb".equals(type)) {
        return MockWeixinServer.MockResponse.json(200,
          "{\"type\":\"thumb\",\"thumb_media_id\":\"mock_thumb_media_" + id + "\",\"media_id\":\"mock_media_" + id + "\",\"created_at\":1700000000}");
      }
      return MockWeixinServer.MockResponse.json(200,
        "{\"type\":\"" + (type != null ? type : "image") + "\",\"media_id\":\"mock_media_" + id + "\",\"created_at\":1700000000}");
    });
    mockServer.stubHandler("/cgi-bin/media/get/jssdk", req ->
      new MockWeixinServer.MockResponse(200, "audio/speex", mockPng)
        .withHeader("Content-disposition", "attachment; filename=\"mock.speex\""));
    mockServer.stubHandler("/cgi-bin/media/get", req ->
      new MockWeixinServer.MockResponse(200, "image/png", mockPng)
        .withHeader("Content-disposition", "attachment; filename=\"mock.png\""));
    mockServer.stubJson("/cgi-bin/media/uploadimg", "{\"url\":\"https://mmbiz.qpic.cn/mock_img.png\"}");
    mockServer.stubHandler("/cgi-bin/material/get_materialcount", req ->
      MockWeixinServer.MockResponse.json(200, String.format(
        "{\"voice_count\":%d,\"video_count\":%d,\"image_count\":%d,\"news_count\":%d}",
        voiceCount.get(), videoCount.get(), imageCount.get(), newsCount.get())));
    mockServer.stubHandler("/cgi-bin/material/add_material", req -> {
      int id = mediaSeq.incrementAndGet();
      String mediaId = "mock_perm_media_" + id;
      String type = getQueryParam(req.getRawQuery(), "type");
      if (type == null) {
        type = "image";
      }
      materialTypes.put(mediaId, type);
      if ("voice".equals(type)) {
        voiceCount.incrementAndGet();
      } else if ("video".equals(type)) {
        videoCount.incrementAndGet();
      } else {
        imageCount.incrementAndGet();
      }
      return MockWeixinServer.MockResponse.json(200,
        "{\"media_id\":\"" + mediaId + "\",\"url\":\"https://mmbiz.qpic.cn/" + mediaId + ".png\"}");
    });
    mockServer.stubHandler("/cgi-bin/material/add_news", req -> {
      int id = mediaSeq.incrementAndGet();
      String mediaId = "mock_news_media_" + id;
      materialTypes.put(mediaId, "news");
      newsCount.incrementAndGet();
      JsonObject body = parseJson(req.getBody());
      if (body != null && body.has("articles") && body.get("articles").isJsonArray()) {
        materialNewsStore.put(mediaId, body.getAsJsonArray("articles"));
      }
      return MockWeixinServer.MockResponse.json(200, "{\"media_id\":\"" + mediaId + "\"}");
    });
    mockServer.stubHandler("/cgi-bin/material/update_news", req -> {
      JsonObject body = parseJson(req.getBody());
      if (body != null && body.has("media_id") && body.has("articles")) {
        String mediaId = body.get("media_id").getAsString();
        int idx = body.has("index") ? body.get("index").getAsInt() : 0;
        JsonArray arr = materialNewsStore.get(mediaId);
        if (arr != null && idx >= 0 && idx < arr.size()) {
          arr.set(idx, body.get("articles"));
        }
      }
      return MockWeixinServer.MockResponse.json(200, "{\"errcode\":0,\"errmsg\":\"ok\"}");
    });
    mockServer.stubHandler("/cgi-bin/material/get_material", req -> {
      JsonObject body = parseJson(req.getBody());
      String mediaId = body != null && body.has("media_id") ? body.get("media_id").getAsString() : "";
      String type = materialTypes.getOrDefault(mediaId, "image");
      if ("news".equals(type)) {
        JsonObject resp = new JsonObject();
        JsonArray items = materialNewsStore.getOrDefault(mediaId, new JsonArray());
        resp.add("news_item", items);
        return MockWeixinServer.MockResponse.json(200, resp.toString());
      }
      if ("video".equals(type)) {
        return MockWeixinServer.MockResponse.json(200,
          "{\"title\":\"title\",\"description\":\"desc\",\"down_url\":\"https://mock.weixin.qq.com/video.mp4\"}");
      }
      return new MockWeixinServer.MockResponse(200, "application/octet-stream", mockPng)
        .withHeader("Content-disposition", "attachment; filename=\"mock.bin\"");
    });
    mockServer.stubJson("/cgi-bin/material/batchget_material",
      "{\"total_count\":1,\"item_count\":0,\"item\":[]}");

    // Qrcode stubs
    mockServer.stubHandler("/cgi-bin/qrcode/create", req -> {
      if (req.getBody() != null && req.getBody().contains("QR_LIMIT")) {
        return MockWeixinServer.MockResponse.json(200,
          "{\"ticket\":\"mock_qr_ticket\",\"url\":\"http://weixin.qq.com/q/mock\"}");
      }
      return MockWeixinServer.MockResponse.json(200,
        "{\"ticket\":\"mock_qr_ticket\",\"expire_seconds\":60,\"url\":\"http://weixin.qq.com/q/mock\"}");
    });
    mockServer.stubBytes("/cgi-bin/showqrcode", "image/png", mockPng);

    // AiOpen stubs
    mockServer.stubJson("/cgi-bin/media/voice/addvoicetorecofortext", "{\"errcode\":0,\"errmsg\":\"ok\"}");
    mockServer.stubJson("/cgi-bin/media/voice/queryrecoresultfortext", "{\"result\":\"mock voice result\"}");
    mockServer.stubJson("/cgi-bin/media/voice/translatecontent", "{\"from_content\":\"src\",\"to_content\":\"mock translated\"}");

    // Card & MemberCard stubs
    mockServer.stubJson("/card/code/decrypt", "{\"errcode\":0,\"errmsg\":\"ok\",\"code\":\"751234212312\"}");
    mockServer.stubJson("/card/code/get", "{\"errcode\":0,\"errmsg\":\"ok\",\"openid\":\"mock_openid\",\"can_consume\":true}");
    mockServer.stubJson("/card/code/consume", "{\"errcode\":0,\"errmsg\":\"ok\",\"card\":{\"card_id\":\"mock_card\"},\"openid\":\"mock_openid\"}");
    mockServer.stubJson("/card/get", "{\"errcode\":0,\"errmsg\":\"ok\",\"card\":{\"card_type\":\"GROUPON\"}}");
    mockServer.stubJson("/card/create", "{\"errcode\":0,\"errmsg\":\"ok\",\"card_id\":\"mock_card_id\"}");
    mockServer.stubJson("/card/qrcode/create", "{\"errcode\":0,\"errmsg\":\"ok\",\"ticket\":\"mock_ticket\",\"url\":\"http://weixin.qq.com/q/mock\",\"show_qrcode_url\":\"http://weixin.qq.com/q/mock\"}");
    mockServer.stubJson("/card/landingpage/create", "{\"errcode\":0,\"errmsg\":\"ok\",\"url\":\"http://mock.url\",\"page_id\":1}");
    mockServer.stubJson("/card/delete", "{\"errcode\":0,\"errmsg\":\"ok\"}");
    mockServer.stubJson("/card/code/deposit", "{\"errcode\":0,\"errmsg\":\"ok\",\"succ_code\":[\"1\"],\"duplicate_code\":[],\"fail_code\":[]}");
    mockServer.stubJson("/card/code/getdepositcount", "{\"errcode\":0,\"errmsg\":\"ok\",\"count\":1}");
    mockServer.stubJson("/card/code/checkcode", "{\"errcode\":0,\"errmsg\":\"ok\",\"exist_code\":[\"1\"],\"not_exist_code\":[]}");
    mockServer.stubJson("/card/mpnews/gethtml", "{\"errcode\":0,\"errmsg\":\"ok\",\"content\":\"<html></html>\"}");
    mockServer.stubJson("/card/user/getcardlist", "{\"errcode\":0,\"errmsg\":\"ok\",\"card_list\":[]}");
    mockServer.stubJson("/card/membercard/activate", "{\"errcode\":0,\"errmsg\":\"ok\"}");
    mockServer.stubJson("/card/membercard/userinfo/get", "{\"errcode\":0,\"errmsg\":\"ok\",\"openid\":\"mock_openid\",\"nickname\":\"mock\",\"membership_number\":\"123\"}");
    mockServer.stubJson("/card/membercard/updateuser", "{\"errcode\":0,\"errmsg\":\"ok\",\"result_bonus\":100,\"result_balance\":100}");
    mockServer.stubJson("/card/membercard/activateuserform/set", "{\"errcode\":0,\"errmsg\":\"ok\"}");
    mockServer.stubJson("/card/membercard/activate/geturl", "{\"errcode\":0,\"errmsg\":\"ok\",\"url\":\"https://mp.weixin.qq.com/mock?encrypt_card_id=1&outer_str=2&biz=3\"}");
    mockServer.stubJson("/card/update", "{\"errcode\":0,\"errmsg\":\"ok\",\"send_check\":false}");
    mockServer.stubJson("/card/membercard/activatetempinfo/get", "{\"errcode\":0,\"errmsg\":\"ok\",\"info\":{\"common_field_list\":[],\"custom_field_list\":[]}}");

    // DataCube stubs
    String emptyListJson = "{\"list\":[]}";
    mockServer.stubJson("/datacube/getusersummary", emptyListJson);
    mockServer.stubJson("/datacube/getusercumulate", emptyListJson);
    mockServer.stubJson("/datacube/getarticlesummary", emptyListJson);
    mockServer.stubJson("/datacube/getarticletotal", emptyListJson);
    mockServer.stubJson("/datacube/getuserread", emptyListJson);
    mockServer.stubJson("/datacube/getuserreadhour", emptyListJson);
    mockServer.stubJson("/datacube/getusershare", emptyListJson);
    mockServer.stubJson("/datacube/getusersharehour", emptyListJson);
    mockServer.stubJson("/datacube/getupstreammsg", emptyListJson);
    mockServer.stubJson("/datacube/getupstreammsghour", emptyListJson);
    mockServer.stubJson("/datacube/getupstreammsgweek", emptyListJson);
    mockServer.stubJson("/datacube/getupstreammsgmonth", emptyListJson);
    mockServer.stubJson("/datacube/getupstreammsgdist", emptyListJson);
    mockServer.stubJson("/datacube/getupstreammsgdistweek", emptyListJson);
    mockServer.stubJson("/datacube/getupstreammsgdistmonth", emptyListJson);
    mockServer.stubJson("/datacube/getinterfacesummary", emptyListJson);
    mockServer.stubJson("/datacube/getinterfacesummaryhour", emptyListJson);

    // Draft & FreePublish stubs
    mockServer.stubJson("/cgi-bin/draft/add", "{\"media_id\":\"mock_draft_media_id\",\"item\":[]}");
    mockServer.stubJson("/cgi-bin/draft/get", "{\"news_item\":[{\"title\":\"mock\"}],\"create_time\":1700000000,\"update_time\":1700000000}");
    mockServer.stubJson("/cgi-bin/draft/batchget", "{\"total_count\":1,\"item_count\":0,\"item\":[]}");
    mockServer.stubJson("/cgi-bin/draft/count", "{\"total_count\":1}");
    mockServer.stubJson("/cgi-bin/freepublish/submit", "{\"errcode\":0,\"errmsg\":\"ok\",\"publish_id\":\"mock_publish_id\",\"msg_data_id\":\"mock_msg_data_id\"}");
    mockServer.stubJson("/cgi-bin/freepublish/get", "{\"publish_id\":\"mock_publish_id\",\"publish_status\":0}");
    mockServer.stubJson("/cgi-bin/freepublish/getarticle", "{\"news_item\":[]}");
    mockServer.stubJson("/cgi-bin/freepublish/batchget", "{\"total_count\":0,\"item_count\":0,\"item\":[]}");

    // Guide stubs
    mockServer.stubJson("/cgi-bin/guide/getguideacct", "{\"errcode\":0,\"errmsg\":\"ok\",\"guide_account\":\"mock\",\"guide_openid\":\"mock_openid\"}");
    mockServer.stubJson("/cgi-bin/guide/getguideacctlist", "{\"errcode\":0,\"errmsg\":\"ok\",\"total_num\":0,\"list\":[]}");
    mockServer.stubJson("/cgi-bin/guide/guidecreateqrcode", "{\"errcode\":0,\"errmsg\":\"ok\",\"qrcode_url\":\"https://mock.url/qr\"}");
    mockServer.stubJson("/cgi-bin/guide/getguidebuyerchatrecord", "{\"errcode\":0,\"errmsg\":\"ok\",\"total_num\":0,\"msg_list\":[]}");
    mockServer.stubJson("/cgi-bin/guide/getguideconfig", "{\"errcode\":0,\"errmsg\":\"ok\",\"is_delete\":false,\"guide_auto_reply\":{},\"guide_fast_reply_list\":[]}");
    mockServer.stubJson("/cgi-bin/guide/getguideacctconfig", "{\"errcode\":0,\"errmsg\":\"ok\",\"black_keyword\":{\"values\":[]},\"guide_auto_reply\":{}}");
    mockServer.stubJson("/cgi-bin/guide/newguidegroup", "{\"errcode\":0,\"errmsg\":\"ok\",\"group_id\":1001}");
    mockServer.stubJson("/cgi-bin/guide/getguidegrouplist", "{\"errcode\":0,\"errmsg\":\"ok\",\"group_list\":[]}");
    mockServer.stubJson("/cgi-bin/guide/getgroupinfo", "{\"errcode\":0,\"errmsg\":\"ok\",\"total_num\":0,\"guide_list\":[]}");
    mockServer.stubJson("/cgi-bin/guide/getgroupbyguide", "{\"errcode\":0,\"errmsg\":\"ok\",\"group_id_list\":[1001]}");
    mockServer.stubJson("/cgi-bin/guide/addguidebuyerrelation", "{\"errcode\":0,\"errmsg\":\"ok\",\"buyer_resp\":[]}");
    mockServer.stubJson("/cgi-bin/guide/delguidebuyerrelation", "{\"errcode\":0,\"errmsg\":\"ok\",\"buyer_resp\":[]}");
    mockServer.stubJson("/cgi-bin/guide/getguidebuyerrelationlist", "{\"errcode\":0,\"errmsg\":\"ok\",\"total_num\":0,\"list\":[]}");
    mockServer.stubJson("/cgi-bin/guide/rebindguideacctforbuyer", "{\"errcode\":0,\"errmsg\":\"ok\",\"buyer_resp\":[]}");
    mockServer.stubJson("/cgi-bin/guide/getguidebuyerrelationbybuyer", "{\"errcode\":0,\"errmsg\":\"ok\",\"guide_account\":\"mock\"}");
    mockServer.stubJson("/cgi-bin/guide/getguidebuyerrelation", "{\"errcode\":0,\"errmsg\":\"ok\",\"openid\":\"mock_openid\"}");
    mockServer.stubJson("/cgi-bin/guide/getguidetagoption", "{\"errcode\":0,\"errmsg\":\"ok\",\"options\":[]}");
    mockServer.stubJson("/cgi-bin/guide/addguidebuyertag", "{\"errcode\":0,\"errmsg\":\"ok\",\"buyer_resp\":[]}");
    mockServer.stubJson("/cgi-bin/guide/getguidebuyertag", "{\"errcode\":0,\"errmsg\":\"ok\",\"tag_values\":[]}");
    mockServer.stubJson("/cgi-bin/guide/queryguidebuyerbytag", "{\"errcode\":0,\"errmsg\":\"ok\",\"openid_list\":[]}");
    mockServer.stubJson("/cgi-bin/guide/delguidebuyertag", "{\"errcode\":0,\"errmsg\":\"ok\",\"buyer_resp\":[]}");
    mockServer.stubJson("/cgi-bin/guide/getguidebuyerdisplaytag", "{\"errcode\":0,\"errmsg\":\"ok\",\"display_tag_list\":[]}");
    mockServer.stubJson("/cgi-bin/guide/getguidecardmaterial", "{\"errcode\":0,\"errmsg\":\"ok\",\"card_list\":[]}");
    mockServer.stubJson("/cgi-bin/guide/getguideimagematerial", "{\"errcode\":0,\"errmsg\":\"ok\",\"total_num\":0,\"model_list\":[]}");
    mockServer.stubJson("/cgi-bin/guide/getguidewordmaterial", "{\"errcode\":0,\"errmsg\":\"ok\",\"total_num\":0,\"word_list\":[]}");
    mockServer.stubJson("/cgi-bin/guide/addguidemassendjob", "{\"errcode\":0,\"errmsg\":\"ok\",\"task_result\":[{\"task_id\":1,\"errcode\":0,\"errmsg\":\"ok\"}]}");
    mockServer.stubJson("/cgi-bin/guide/getguidemassendjoblist", "{\"errcode\":0,\"errmsg\":\"ok\",\"list\":[]}");
    mockServer.stubJson("/cgi-bin/guide/getguidemassendjob", "{\"errcode\":0,\"errmsg\":\"ok\",\"job\":{\"task_id\":1}}");

    // Kefu stubs
    mockServer.stubJson("/cgi-bin/customservice/getkflist",
      "{\"kf_list\":[{\"kf_account\":\"mock_kf@mock\",\"kf_nick\":\"mock_nick\",\"kf_id\":\"1001\"}]}");
    mockServer.stubJson("/cgi-bin/customservice/getonlinekflist",
      "{\"kf_online_list\":[{\"kf_account\":\"mock_kf@mock\",\"status\":1,\"kf_id\":\"1001\",\"accepted_case\":0}]}");
    mockServer.stubJson("/customservice/msgrecord/getmsglist", "{\"recordlist\":[],\"number\":0,\"msgid\":0}");
    mockServer.stubJson("/customservice/kfsession/getsession", "{\"kf_account\":\"mock_kf@mock\",\"createtime\":1700000000}");
    mockServer.stubJson("/customservice/kfsession/getsessionlist", "{\"sessionlist\":[]}");
    mockServer.stubJson("/customservice/kfsession/getwaitcase", "{\"count\":0,\"waitcaselist\":[]}");

    // MassMessage stubs
    mockServer.stubJson("/cgi-bin/media/uploadnews", "{\"type\":\"news\",\"media_id\":\"mock_mass_news_id\",\"created_at\":1700000000}");
    mockServer.stubJson("/cgi-bin/media/uploadvideo", "{\"type\":\"video\",\"media_id\":\"mock_mass_video_id\",\"created_at\":1700000000}");
    mockServer.stubJson("/cgi-bin/message/mass/sendall", "{\"errcode\":0,\"errmsg\":\"ok\",\"msg_id\":\"1001\",\"msg_data_id\":\"2001\"}");
    mockServer.stubJson("/cgi-bin/message/mass/send", "{\"errcode\":0,\"errmsg\":\"ok\",\"msg_id\":\"1001\",\"msg_data_id\":\"2001\"}");
    mockServer.stubJson("/cgi-bin/message/mass/preview", "{\"errcode\":0,\"errmsg\":\"ok\",\"msg_id\":\"1001\"}");
    mockServer.stubJson("/cgi-bin/message/mass/speed/get", "{\"speed\":1,\"realspeed\":1}");
    mockServer.stubJson("/cgi-bin/message/mass/get", "{\"msg_id\":\"1001\",\"msg_status\":\"SEND_SUCCESS\"}");

    // Menu stubs
    mockServer.stubJson("/cgi-bin/menu/addconditional", "{\"menuid\":\"mock_cond_menu_id\"}");
    mockServer.stubJson("/cgi-bin/menu/get",
      "{\"menu\":{\"button\":[{\"type\":\"click\",\"name\":\"mock_btn\",\"key\":\"mock_key\"}],\"menuid\":1},"
        + "\"conditionalmenu\":[{\"button\":[{\"type\":\"click\",\"name\":\"mock_btn\",\"key\":\"mock_key\"}],\"matchrule\":{\"tag_id\":\"2\"},\"menuid\":\"mock_cond_menu_id\"}]}");
    mockServer.stubJson("/cgi-bin/menu/trymatch", "{\"button\":[{\"type\":\"click\",\"name\":\"mock_btn\",\"key\":\"mock_key\"}]}");
    mockServer.stubJson("/cgi-bin/get_current_selfmenu_info", "{\"is_menu_open\":1,\"selfmenu_info\":{\"button\":[]}}");

    // ReimburseInvoice stubs
    mockServer.stubJson("/card/invoice/reimburse/getinvoiceinfo", "{\"errcode\":0,\"errmsg\":\"ok\",\"card_id\":\"mock_card\",\"user_info\":{}}");
    mockServer.stubJson("/card/invoice/reimburse/getinvoicebatch", "{\"errcode\":0,\"errmsg\":\"ok\",\"item_list\":[{\"card_id\":\"mock_card\"}]}");

    // Store stubs
    mockServer.stubJson("/cgi-bin/poi/getpoi", "{\"errcode\":0,\"errmsg\":\"ok\",\"business\":{\"base_info\":{\"poi_id\":\"291503654\",\"business_name\":\"haha\"}}}");
    mockServer.stubJson("/cgi-bin/poi/getpoilist", "{\"errcode\":0,\"errmsg\":\"ok\",\"business_list\":[],\"total_count\":0}");
    mockServer.stubJson("/cgi-bin/poi/getwxcategory", "{\"errcode\":0,\"errmsg\":\"ok\",\"category_list\":[\"美食,江浙菜\"]}");

    // TemplateMsg stubs
    mockServer.stubJson("/cgi-bin/message/template/send", "{\"errcode\":0,\"errmsg\":\"ok\",\"msgid\":10001}");
    mockServer.stubJson("/cgi-bin/template/get_industry", "{\"primary_industry\":{\"first_class\":\"IT科技\",\"second_class\":\"互联网|电子商务\"},\"secondary_industry\":{\"first_class\":\"IT科技\",\"second_class\":\"IT软件与服务\"}}");
    mockServer.stubJson("/cgi-bin/template/api_add_template", "{\"errcode\":0,\"errmsg\":\"ok\",\"template_id\":\"mock_template_id\"}");
    mockServer.stubJson("/cgi-bin/template/get_all_private_template", "{\"template_list\":[{\"template_id\":\"mock_template_id\",\"title\":\"mock_title\",\"primary_industry\":\"IT\",\"deputy_industry\":\"IT\",\"content\":\"mock\",\"example\":\"mock\"}]}");

    // User, Blacklist, UserTag stubs
    mockServer.stubJson("/cgi-bin/tags/members/getblacklist", "{\"total\":1,\"count\":1,\"data\":{\"openid\":[\"mock_openid\"]},\"next_openid\":\"mock_openid\"}");
    mockServer.stubJson("/cgi-bin/user/info/batchget", "{\"user_info_list\":[{\"subscribe\":1,\"openid\":\"mock_openid\",\"nickname\":\"mock\"}]}");
    mockServer.stubJson("/cgi-bin/user/info", "{\"subscribe\":1,\"openid\":\"mock_openid\",\"nickname\":\"mock\"}");
    mockServer.stubJson("/cgi-bin/user/get", "{\"total\":1,\"count\":1,\"data\":{\"openid\":[\"mock_openid\"]},\"next_openid\":\"mock_openid\"}");
    mockServer.stubJson("/cgi-bin/changeopenid",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"result_list\":[{\"ori_openid\":\"mock_openid\",\"new_openid\":\"mock_new_openid\",\"err_msg\":\"ok\"}]}");
    mockServer.stubHandler("/cgi-bin/tags/create", req -> {
      JsonObject body = parseJson(req.getBody());
      String name = "mock_tag";
      if (body != null && body.has("tag") && body.getAsJsonObject("tag").has("name")) {
        name = body.getAsJsonObject("tag").get("name").getAsString();
      }
      JsonObject tag = new JsonObject();
      tag.addProperty("id", 2L);
      tag.addProperty("name", name);
      JsonObject resp = new JsonObject();
      resp.add("tag", tag);
      return MockWeixinServer.MockResponse.json(200, resp.toString());
    });
    mockServer.stubJson("/cgi-bin/tags/get", "{\"tags\":[{\"id\":2,\"name\":\"mock_tag\",\"count\":1}]}");
    mockServer.stubJson("/cgi-bin/user/tag/get", "{\"count\":1,\"data\":{\"openid\":[\"mock_openid\"]},\"next_openid\":\"mock_openid\"}");
    mockServer.stubJson("/cgi-bin/tags/getidlist", "{\"tagid_list\":[2]}");

    // Wifi stubs
    mockServer.stubJson("/bizwifi/shop/list", "{\"errcode\":0,\"errmsg\":\"ok\",\"data\":{\"totalcount\":1,\"pageindex\":1,\"pagecount\":1,\"records\":[]}}");
    mockServer.stubJson("/bizwifi/shop/get", "{\"errcode\":0,\"errmsg\":\"ok\",\"data\":{\"shop_name\":\"mock_shop\",\"ssid\":\"mock_ssid\",\"ssid_list\":[\"mock_ssid\"]}}");

    sharedMockServer = mockServer;
    return mockServer;
  }

  private static TestConfigStorage createMockConfig(String baseUrl) {
    TestConfigStorage config = new TestConfigStorage();
    config.setAppId("mock_mp_appid");
    config.setSecret("mock_mp_secret");
    config.setToken("mock_mp_token");
    config.setAesKey("mock_mp_aes_key");
    config.setOpenid("mock_openid");
    config.setKfAccount("mock_kf@mock");
    config.setQrconnectRedirectUrl("https://localhost/callback");
    config.setQrConnectRedirectUrl("https://localhost/callback");
    config.setTemplateId("mock_template_id");
    config.setAccessTokenLock(new ReentrantLock());
    config.setHostConfig(WxMpHostConfig.builder()
      .apiHost(baseUrl)
      .mpHost(baseUrl)
      .build());
    return config;
  }

  private static String getQueryParam(String rawQuery, String key) {
    if (rawQuery == null || rawQuery.isEmpty()) {
      return null;
    }
    for (String pair : rawQuery.split("&")) {
      int idx = pair.indexOf('=');
      if (idx > 0 && key.equals(pair.substring(0, idx))) {
        return pair.substring(idx + 1);
      }
    }
    return null;
  }

  private static JsonObject parseJson(String body) {
    if (body == null || body.trim().isEmpty()) {
      return null;
    }
    try {
      JsonElement element = JsonParser.parseString(body);
      return element.isJsonObject() ? element.getAsJsonObject() : null;
    } catch (Exception ignored) {
      return null;
    }
  }

  @SuppressWarnings("unchecked")
  private <T> T fromXml(Class<T> clazz, InputStream is) {
    return WxXmlMapper.fromXml(clazz, is);
  }

}
