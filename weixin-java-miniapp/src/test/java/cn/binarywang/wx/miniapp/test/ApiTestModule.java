package cn.binarywang.wx.miniapp.test;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.impl.WxMaServiceImpl;
import cn.binarywang.wx.miniapp.api.impl.WxMaServiceOkHttpImpl;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import com.google.gson.JsonObject;
import com.google.inject.Binder;
import com.google.inject.Module;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.test.MockWeixinServer;
import me.chanjar.weixin.common.util.json.GsonParser;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import org.apache.http.impl.client.CloseableHttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

/**
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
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
      TestConfig config;
      WxMaService wxService;
      WxMaServiceOkHttpImpl wxMaServiceOkHttp;

      if (MockWeixinServer.isLiveMode()) {
        try (InputStream inputStream = ClassLoader.getSystemResourceAsStream(TEST_CONFIG_XML)) {
          if (inputStream == null) {
            throw new WxRuntimeException("测试配置文件【" + TEST_CONFIG_XML + "】未找到，请参照test-config-sample.xml文件生成");
          }
          config = TestConfig.fromXml(inputStream);
        }
        config.setAccessTokenLock(new ReentrantLock());
        wxService = new WxMaServiceImpl();
        wxService.setWxMaConfig(config);
        wxMaServiceOkHttp = new WxMaServiceOkHttpImpl();
        wxMaServiceOkHttp.setWxMaConfig(config);
      } else {
        MockWeixinServer mockServer = startMockServer();
        String baseUrl = mockServer.getBaseUrl();
        config = createMockConfig(baseUrl);
        TestConfig okHttpConfig = createMockConfig(baseUrl);

        wxService = new WxMaServiceImpl() {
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
        wxService.setWxMaConfig(config);

        wxMaServiceOkHttp = new WxMaServiceOkHttpImpl() {
          private OkHttpClient redirectingClient;

          @Override
          public OkHttpClient getRequestHttpClient() {
            if (this.redirectingClient == null) {
              OkHttpClient delegate = super.getRequestHttpClient();
              if (delegate != null) {
                this.redirectingClient = delegate.newBuilder()
                  .addInterceptor(chain -> {
                    Request req = chain.request();
                    HttpUrl url = req.url();
                    if (MockWeixinServer.isWxHost(url.host())) {
                      HttpUrl newUrl = url.newBuilder()
                        .scheme("http")
                        .host("127.0.0.1")
                        .port(mockServer.getPort())
                        .build();
                      req = req.newBuilder().url(newUrl).build();
                    }
                    return chain.proceed(req);
                  })
                  .build();
              }
            }
            return this.redirectingClient != null ? this.redirectingClient : super.getRequestHttpClient();
          }
        };
        wxMaServiceOkHttp.setWxMaConfig(okHttpConfig);
      }

      binder.bind(WxMaService.class).toInstance(wxService);
      binder.bind(WxMaConfig.class).toInstance(config);
      binder.bind(WxMaServiceOkHttpImpl.class).toInstance(wxMaServiceOkHttp);
    } catch (IOException e) {
      this.log.error(e.getMessage(), e);
      throw new WxRuntimeException("初始化小程序测试模块失败", e);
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
      "{\"access_token\":\"mock_access_token_" + tokenSeq.incrementAndGet() + "\",\"expires_in\":7200}"));
    mockServer.stubHandler("/cgi-bin/stable_token", req -> MockWeixinServer.MockResponse.json(200,
      "{\"access_token\":\"mock_stable_access_token_" + tokenSeq.incrementAndGet() + "\",\"expires_in\":7200}"));

    byte[] mockPng = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
    // Media & QRCode & ShopImg
    mockServer.stubJson("/cgi-bin/media/upload",
      "{\"type\":\"image\",\"media_id\":\"mock_media_id\",\"created_at\":1700000000}");
    mockServer.stubHandler("/cgi-bin/media/get", req ->
      new MockWeixinServer.MockResponse(200, "image/png", mockPng)
        .withHeader("Content-disposition", "attachment; filename=\"mock.png\""));
    mockServer.stubBytes("/cgi-bin/wxaapp/createwxaqrcode", "image/png", mockPng);
    mockServer.stubBytes("/wxa/getwxacode", "image/png", mockPng);
    mockServer.stubBytes("/wxa/getwxacodeunlimit", "image/png", mockPng);
    mockServer.stubHandler("/wxa/get_qrcode", req ->
      new MockWeixinServer.MockResponse(200, "image/png", mockPng)
        .withHeader("Content-disposition", "attachment; filename=\"qrcode.png\""));
    mockServer.stubJson("/shop/img/upload",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"img_info\":{\"media_id\":\"mock_shop_media\",\"temp_img_url\":\"https://localhost/shop.png\"}}");

    // SecCheck
    mockServer.stubJson("/wxa/img_sec_check", "{\"errcode\":0,\"errmsg\":\"ok\"}");
    mockServer.stubHandler("/wxa/msg_sec_check", req -> {
      String body = req.getBody() != null ? req.getBody() : "";
      boolean isV1 = !body.contains("\"version\"");
      if (isV1 && (body.contains("特3456") || body.contains("2347全") || body.contains("提现&下载"))) {
        return MockWeixinServer.MockResponse.json(200, "{\"errcode\":87014,\"errmsg\":\"risky content\"}");
      }
      return MockWeixinServer.MockResponse.json(200,
        "{\"errcode\":0,\"errmsg\":\"ok\",\"result\":{\"suggest\":\"pass\",\"label\":100}}");
    });

    // User & OpenApi & Msg
    mockServer.stubJson("/wxa/getpaidunionid", "{\"errcode\":40003,\"errmsg\":\"invalid openid\"}");
    mockServer.stubJson("/wxa/checksession", "{\"errcode\":87009,\"errmsg\":\"invalid signature\"}");
    mockServer.stubJson("/wxa/business/getuserphonenumber",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"phone_info\":{\"phoneNumber\":\"13800000000\",\"purePhoneNumber\":\"13800000000\",\"countryCode\":\"86\",\"watermark\":{\"timestamp\":1700000000,\"appid\":\"mock_ma_appid\"}}}");
    mockServer.stubJson("/cgi-bin/openapi/quota/get",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"quota\":{\"daily_limit\":100000,\"used\":1,\"remain\":99999}}");
    mockServer.stubJson("/cgi-bin/openapi/rid/get",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"request\":{\"invoke_time\":1700000000,\"cost_in_ms\":10,\"request_url\":\"https://api.weixin.qq.com/test\",\"request_body\":\"{}\",\"response_body\":\"{\\\"errcode\\\":0}\",\"client_ip\":\"127.0.0.1\"}}");
    mockServer.stubJson("/cgi-bin/message/wxopen/activityid/create",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"activity_id\":\"mock_activity_id\",\"expiration_time\":1800000000}");

    // Analysis
    String analysisTrendList = "{\"list\":[{\"ref_date\":\"20261213\",\"session_cnt\":10,\"visit_pv\":20,\"visit_uv\":15,\"visit_uv_new\":5,\"stay_time_uv\":30.5,\"stay_time_session\":20.0,\"visit_depth\":2.0}]}";
    mockServer.stubJson("/datacube/getweanalysisappiddailysummarytrend",
      "{\"list\":[{\"ref_date\":\"20261213\",\"visit_total\":100,\"share_pv\":5,\"share_uv\":3}]}");
    mockServer.stubJson("/datacube/getweanalysisappiddailyvisittrend", analysisTrendList);
    mockServer.stubJson("/datacube/getweanalysisappidweeklyvisittrend", analysisTrendList);
    mockServer.stubJson("/datacube/getweanalysisappidmonthlyvisittrend", analysisTrendList);
    mockServer.stubJson("/datacube/getweanalysisappidvisitpage",
      "{\"ref_date\":\"20261213\",\"list\":[{\"page_path\":\"pages/index/index\",\"page_visit_pv\":100,\"page_visit_uv\":50}]}");
    mockServer.stubHandler("/datacube/getweanalysisappidvisitdistribution", req -> {
      String refDate = "20261213";
      try {
        JsonObject obj = GsonParser.parse(req.getBody());
        if (obj.has("begin_date")) {
          refDate = obj.get("begin_date").getAsString();
        }
      } catch (Exception ignored) {
      }
      return MockWeixinServer.MockResponse.json(200,
        "{\"ref_date\":\"" + refDate + "\",\"list\":[{\"index\":\"access_source_session_cnt\",\"item_list\":[{\"key\":1,\"value\":10}]},{\"index\":\"access_staytime_info\",\"item_list\":[{\"key\":1,\"value\":10}]},{\"index\":\"access_depth_info\",\"item_list\":[{\"key\":1,\"value\":10}]}]}");
    });

    // Cloud
    mockServer.stubJson("/tcb/invokecloudfunction", "{\"errcode\":0,\"errmsg\":\"ok\",\"resp_data\":\"{}\"}");
    mockServer.stubHandler("/tcb/databaseadd", req -> {
      String body = req.getBody() != null ? req.getBody() : "";
      if (body.contains("[{")) {
        return MockWeixinServer.MockResponse.json(200, "{\"errcode\":0,\"errmsg\":\"ok\",\"id_list\":[\"id_1\",\"id_2\"]}");
      }
      return MockWeixinServer.MockResponse.json(200, "{\"errcode\":0,\"errmsg\":\"ok\",\"id_list\":[\"id_1\"]}");
    });
    mockServer.stubJson("/tcb/databasequery", "{\"errcode\":0,\"errmsg\":\"ok\",\"pager\":{\"Offset\":1,\"Limit\":10,\"Total\":1},\"data\":[\"{\\\"_id\\\":\\\"id_1\\\"}\"]}");
    mockServer.stubJson("/tcb/databasecount", "{\"errcode\":0,\"errmsg\":\"ok\",\"count\":1}");
    mockServer.stubJson("/tcb/databaseupdate", "{\"errcode\":0,\"errmsg\":\"ok\",\"matched\":1,\"modified\":1,\"id\":\"\"}");
    mockServer.stubJson("/tcb/databasedelete", "{\"errcode\":0,\"errmsg\":\"ok\",\"deleted\":0}");
    mockServer.stubJson("/tcb/databaseaggregate", "{\"errcode\":0,\"errmsg\":\"ok\",\"data\":[\"{\\\"count\\\":1}\"]}");
    mockServer.stubJson("/tcb/uploadfile", "{\"errcode\":0,\"errmsg\":\"ok\",\"url\":\"https://localhost/upload\",\"token\":\"t\",\"authorization\":\"a\",\"file_id\":\"cloud://mock/1\",\"cos_file_id\":\"cos_1\"}");
    mockServer.stubJson("/tcb/batchdownloadfile", "{\"errcode\":0,\"errmsg\":\"ok\",\"file_list\":[{\"fileid\":\"cloud://mock/1\",\"download_url\":\"https://localhost/dl/1\",\"status\":0,\"errmsg\":\"ok\"}]}");
    mockServer.stubJson("/tcb/batchdeletefile", "{\"errcode\":0,\"errmsg\":\"ok\",\"delete_list\":[{\"fileid\":\"cloud://mock/1\",\"status\":0,\"errmsg\":\"ok\"}]}");
    mockServer.stubJson("/tcb/getqcloudtoken", "{\"errcode\":0,\"errmsg\":\"ok\",\"secretid\":\"sid\",\"secretkey\":\"skey\",\"token\":\"tok\",\"expired_time\":1800000000}");
    mockServer.stubJson("/tcb/databasecollectionget", "{\"errcode\":0,\"errmsg\":\"ok\",\"pager\":{\"Offset\":0,\"Limit\":10,\"Total\":1},\"collections\":[{\"name\":\"geo\",\"count\":1,\"size\":10,\"index_count\":1,\"index_size\":10}]}");
    mockServer.stubJson("/tcb/sendsmsv2", "{\"errcode\":0,\"errmsg\":\"ok\",\"send_status_list\":[{\"serial_no\":\"1\",\"phone_number\":\"+8613800000000\",\"code\":\"Ok\",\"message\":\"success\",\"iso_code\":\"CN\"}]}");
    mockServer.stubJson("/tcb/databasemigrateimport", "{\"errcode\":0,\"errmsg\":\"ok\",\"job_id\":1}");
    mockServer.stubJson("/tcb/databasemigrateexport", "{\"errcode\":0,\"errmsg\":\"ok\",\"job_id\":2}");
    mockServer.stubJson("/tcb/databasemigratequeryinfo", "{\"errcode\":0,\"errmsg\":\"ok\",\"status\":\"success\"}");

    // Code
    mockServer.stubJson("/wxa/submit_audit", "{\"errcode\":0,\"errmsg\":\"ok\",\"auditid\":123456}");
    mockServer.stubJson("/cgi-bin/wxopen/getweappsupportversion",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"now_version\":\"1.2.0\",\"uv_info\":{\"items\":[{\"version\":\"1.2.0\",\"percentage\":100.0}]}}");

    // DeviceSubscribe & Subscribe & ReimburseInvoice
    mockServer.stubJson("/wxa/getsnticket", "{\"errcode\":0,\"errmsg\":\"ok\",\"sn_ticket\":\"mock_sn_ticket\"}");
    mockServer.stubJson("/wxa/business/group/createid", "{\"errcode\":0,\"errmsg\":\"ok\",\"group_id\":\"mock_group_id\"}");
    mockServer.stubJson("/wxa/business/group/adddevice", "{\"errcode\":0,\"errmsg\":\"ok\",\"device_list\":[]}");
    mockServer.stubJson("/wxa/business/group/removedevice", "{\"errcode\":0,\"errmsg\":\"ok\",\"device_list\":[]}");
    mockServer.stubJson("/wxaapi/newtmpl/addtemplate", "{\"errcode\":0,\"errmsg\":\"ok\",\"priTmplId\":\"mock_tmpl_id\"}");
    mockServer.stubJson("/wxaapi/newtmpl/getcategory", "{\"errcode\":0,\"errmsg\":\"ok\",\"data\":[{\"id\":616,\"name\":\"工具\"}]}");
    mockServer.stubJson("/card/invoice/reimburse/getinvoicebatch",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"item_list\":[{\"card_id\":\"card_1\",\"openid\":\"mock_openid\"}]}");

    // Express
    mockServer.stubJson("/cgi-bin/express/business/delivery/getall",
      "{\"count\":1,\"data\":[{\"delivery_id\":\"SF\",\"delivery_name\":\"顺丰速运\"}]}");
    mockServer.stubJson("/cgi-bin/express/business/account/getall",
      "{\"count\":1,\"list\":[{\"biz_id\":\"mock_biz_id\",\"delivery_id\":\"SF\"}]}");
    mockServer.stubJson("/cgi-bin/express/business/order/batchget",
      "{\"order_list\":[{\"order_id\":\"order_1\",\"waybill_id\":\"wb_1\"}]}");

    // Link & Scheme
    mockServer.stubJson("/wxa/generate_urllink", "{\"errcode\":0,\"errmsg\":\"ok\",\"url_link\":\"https://wxaurl.cn/mock\"}");
    mockServer.stubJson("/wxa/query_urllink",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"url_link_info\":{\"appid\":\"mock_ma_appid\",\"path\":\"pages/index\",\"query\":\"\",\"create_time\":1700000000,\"expire_time\":1800000000}}");
    mockServer.stubJson("/wxa/genwxashortlink", "{\"errcode\":0,\"errmsg\":\"ok\",\"link\":\"https://wxaurl.cn/short\"}");
    mockServer.stubJson("/wxa/generatescheme", "{\"errcode\":0,\"errmsg\":\"ok\",\"openlink\":\"weixin://dl/business/?t=mock\"}");
    mockServer.stubJson("/wxa/generatenfcscheme", "{\"errcode\":0,\"errmsg\":\"ok\",\"openlink\":\"weixin://dl/business/?t=mock_nfc\"}");

    // Live / Broadcast
    mockServer.stubJson("/wxaapi/broadcast/room/create", "{\"errcode\":0,\"errmsg\":\"ok\",\"roomId\":1001}");
    mockServer.stubJson("/wxa/business/getliveinfo", "{\"errcode\":0,\"errmsg\":\"ok\",\"room_info\":[{\"roomid\":1001,\"name\":\"MockRoom\"}],\"total\":1}");
    mockServer.stubJson("/wxaapi/broadcast/room/getpushurl", "{\"errcode\":0,\"errmsg\":\"ok\",\"pushAddr\":\"rtmp://localhost/live/mock\"}");
    mockServer.stubJson("/wxaapi/broadcast/goods/add", "{\"errcode\":0,\"errmsg\":\"ok\",\"goodsId\":2001,\"auditId\":3001}");
    mockServer.stubJson("/wxaapi/broadcast/goods/audit", "{\"errcode\":0,\"errmsg\":\"ok\",\"auditId\":3001}");
    mockServer.stubJson("/wxaapi/broadcast/goods/getapproved",
      "{\"errcode\":0,\"errmsg\":\"ok\",\"total\":1,\"goods\":[{\"goodsId\":2001,\"coverImgUrl\":\"https://localhost/g.png\",\"priceType\":1,\"thirdPartyTag\":0,\"name\":\"MockGood\"}]}");
    mockServer.stubJson("/wxaapi/broadcast/role/getrolelist", "{\"errcode\":0,\"errmsg\":\"ok\",\"total\":1,\"list\":[{\"username\":\"mock_anchor\"}]}");

    // Vod
    mockServer.stubJson("/wxa/sec/vod/listmedia", "{\"errcode\":0,\"errmsg\":\"ok\",\"media_info_list\":[{\"media_id\":1001,\"name\":\"mock.mp4\"}]}");
    mockServer.stubJson("/wxa/sec/vod/listdramas", "{\"errcode\":0,\"errmsg\":\"ok\",\"drama_info_list\":[{\"drama_id\":2001,\"name\":\"MockDrama\"}]}");
    mockServer.stubJson("/wxa/sec/vod/getmedialink", "{\"errcode\":0,\"errmsg\":\"ok\",\"media_info\":{\"mp4_url\":\"https://localhost/mock.mp4\"}}");
    mockServer.stubJson("/wxa/sec/vod/getmedia", "{\"errcode\":0,\"errmsg\":\"ok\",\"media_info\":{\"media_id\":1001,\"name\":\"mock.mp4\"}}");
    mockServer.stubJson("/wxa/sec/vod/getdrama", "{\"errcode\":0,\"errmsg\":\"ok\",\"drama_info\":{\"drama_id\":2001,\"name\":\"MockDrama\"}}");
    mockServer.stubJson("/wxa/sec/vod/auditdrama", "{\"errcode\":0,\"errmsg\":\"ok\",\"drama_id\":2001}");

    sharedMockServer = mockServer;
    return mockServer;
  }

  private static TestConfig createMockConfig(String baseUrl) {
    TestConfig config = new TestConfig();
    config.setAppid("mock_ma_appid");
    config.setSecret("mock_ma_secret");
    config.setToken("mock_ma_token");
    config.setAesKey("mock_ma_aes_key");
    config.setOpenid("mock_openid");
    config.setKfAccount("mock_kf@mock");
    config.setTemplateId("mock_template_id");
    config.setCloudEnv("mock_cloud_env");
    config.setApiHostUrl(baseUrl);
    config.setAccessTokenLock(new ReentrantLock());
    return config;
  }

}
