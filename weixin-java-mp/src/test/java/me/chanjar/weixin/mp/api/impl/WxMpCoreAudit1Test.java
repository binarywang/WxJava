package me.chanjar.weixin.mp.api.impl;

import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpServer;
import me.chanjar.weixin.common.bean.WxOAuth2UserInfo;
import me.chanjar.weixin.common.bean.menu.WxMenu;
import me.chanjar.weixin.common.bean.menu.WxMenuButton;
import me.chanjar.weixin.common.bean.oauth2.WxOAuth2AccessToken;
import me.chanjar.weixin.common.enums.TicketType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.error.WxRuntimeException;
import me.chanjar.weixin.common.util.http.HttpClientType;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.mp.api.WxMpCardService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.WxMpStableAccessTokenRequest;
import me.chanjar.weixin.mp.bean.WxMpUserQuery;
import me.chanjar.weixin.mp.bean.invoice.merchant.InvoiceAuthDataRequest;
import me.chanjar.weixin.mp.bean.invoice.merchant.InvoiceAuthDataResult;
import me.chanjar.weixin.mp.bean.invoice.merchant.InvoiceAuthPageRequest;
import me.chanjar.weixin.mp.bean.invoice.merchant.InvoiceAuthPageResult;
import me.chanjar.weixin.mp.bean.invoice.merchant.InvoiceRejectRequest;
import me.chanjar.weixin.mp.bean.invoice.merchant.InvoiceResult;
import me.chanjar.weixin.mp.bean.invoice.merchant.MerchantContactInfo;
import me.chanjar.weixin.mp.bean.invoice.reimburse.InvoiceBatchRequest;
import me.chanjar.weixin.mp.bean.invoice.reimburse.InvoiceInfoRequest;
import me.chanjar.weixin.mp.bean.invoice.reimburse.InvoiceInfoResponse;
import me.chanjar.weixin.mp.bean.invoice.reimburse.InvoiceUserInfo;
import me.chanjar.weixin.mp.bean.invoice.reimburse.UpdateInvoiceStatusRequest;
import me.chanjar.weixin.mp.bean.invoice.reimburse.UpdateStatusBatchRequest;
import me.chanjar.weixin.mp.bean.kefu.WxMpKefuMessage;
import me.chanjar.weixin.mp.bean.kefu.request.WxMpKfAccountRequest;
import me.chanjar.weixin.mp.bean.kefu.request.WxMpKfSessionRequest;
import me.chanjar.weixin.mp.bean.kefu.result.WxMpKfInfo;
import me.chanjar.weixin.mp.bean.kefu.result.WxMpKfList;
import me.chanjar.weixin.mp.bean.kefu.result.WxMpKfMsgList;
import me.chanjar.weixin.mp.bean.kefu.result.WxMpKfMsgRecord;
import me.chanjar.weixin.mp.bean.kefu.result.WxMpKfOnlineList;
import me.chanjar.weixin.mp.bean.kefu.result.WxMpKfSession;
import me.chanjar.weixin.mp.bean.kefu.result.WxMpKfSessionGetResult;
import me.chanjar.weixin.mp.bean.kefu.result.WxMpKfSessionList;
import me.chanjar.weixin.mp.bean.kefu.result.WxMpKfSessionWaitCaseList;
import me.chanjar.weixin.mp.bean.result.WxMpChangeOpenid;
import me.chanjar.weixin.mp.bean.result.WxMpUser;
import me.chanjar.weixin.mp.bean.result.WxMpUserBlacklistGetResult;
import me.chanjar.weixin.mp.bean.result.WxMpUserList;
import me.chanjar.weixin.mp.config.WxMpHostConfig;
import me.chanjar.weixin.mp.config.impl.WxMpDefaultConfigImpl;
import me.chanjar.weixin.mp.enums.WxMpApiUrl;
import org.apache.commons.io.IOUtils;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

/**
 * 公众号 51 项核心接口深度审计离线回归测试.
 */
public class WxMpCoreAudit1Test {
  private HttpServer server;
  private volatile String lastRequestPath;
  private volatile String lastRequestQuery;
  private volatile String lastRequestBody;
  private volatile String responseBody = "{\"errcode\":0,\"errmsg\":\"ok\"}";

  @AfterMethod(alwaysRun = true)
  public void stopServer() {
    if (this.server != null) {
      this.server.stop(0);
      this.server = null;
    }
  }

  private String startMockServer() throws IOException {
    this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    this.server.createContext("/", exchange -> {
      this.lastRequestPath = exchange.getRequestURI().getPath();
      this.lastRequestQuery = exchange.getRequestURI().getRawQuery();
      this.lastRequestBody = IOUtils.toString(exchange.getRequestBody(), StandardCharsets.UTF_8);
      byte[] bytes = this.responseBody.getBytes(StandardCharsets.UTF_8);
      exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
      exchange.sendResponseHeaders(200, bytes.length);
      exchange.getResponseBody().write(bytes);
      exchange.close();
    });
    this.server.start();
    return "http://127.0.0.1:" + this.server.getAddress().getPort();
  }

  private WxMpDefaultConfigImpl buildConfig(String baseUrl, boolean stableToken) {
    WxMpDefaultConfigImpl config = new WxMpDefaultConfigImpl();
    config.setAppId("wx_app_1");
    config.setSecret("sec+ret=mp&top");
    config.setUseStableAccessToken(stableToken);
    WxMpHostConfig hostConfig = new WxMpHostConfig();
    hostConfig.setApiHost(baseUrl);
    hostConfig.setMpHost(baseUrl);
    hostConfig.setOpenHost(baseUrl);
    config.setHostConfig(hostConfig);
    return config;
  }

  @Test
  public void testAccessTokenConsistencyAndRedactionAcrossHttpClients() throws Exception {
    String baseUrl = startMockServer();
    BaseWxMpServiceImpl<?, ?>[] clients = new BaseWxMpServiceImpl<?, ?>[]{
      new WxMpServiceHttpClientImpl(),
      new WxMpServiceHttpComponentsImpl(),
      new WxMpServiceOkHttpImpl(),
      new WxMpServiceJoddHttpImpl()
    };

    for (BaseWxMpServiceImpl<?, ?> client : clients) {
      this.responseBody = "{\"access_token\":\"tok_mp_123\",\"expires_in\":7200}";
      client.setWxMpConfigStorage(buildConfig(baseUrl, false));
      String token = client.getAccessToken(true);
      assertEquals(token, "tok_mp_123");
      assertEquals(this.lastRequestPath, "/cgi-bin/token");
      assertTrue(this.lastRequestQuery.contains("secret=sec%2Bret%3Dmp%26top"), "查询串应进行URL编码: " + this.lastRequestQuery);

      this.responseBody = "{\"access_token\":\"tok_stable_456\",\"expires_in\":7200}";
      client.setWxMpConfigStorage(buildConfig(baseUrl, true));
      String stableToken = client.getAccessToken(true);
      assertEquals(stableToken, "tok_stable_456");
      assertEquals(this.lastRequestPath, "/cgi-bin/stable_token");
      JsonObject stableBody = GsonParser.parse(this.lastRequestBody);
      assertEquals(stableBody.get("appid").getAsString(), "wx_app_1");
      assertEquals(stableBody.get("secret").getAsString(), "sec+ret=mp&top");
      assertTrue(stableBody.get("force_refresh").getAsBoolean());
    }

    // WxMpStableAccessTokenRequest 脱敏
    WxMpStableAccessTokenRequest req = new WxMpStableAccessTokenRequest();
    req.setAppid("wx_app_1");
    req.setSecret("SUPER_SECRET_MP_TOKEN");
    assertFalse(req.toString().contains("SUPER_SECRET_MP_TOKEN"));

    // IOException 时不泄露 secret=
    BaseWxMpServiceImpl<?, ?> brokenClient = new WxMpServiceHttpClientImpl() {
      @Override
      protected String doGetAccessTokenRequest() throws IOException {
        throw new IOException("connect failed to https://api.weixin.qq.com/cgi-bin/token?appid=wx1&secret=TOP_SECRET_ABC");
      }
    };
    brokenClient.setWxMpConfigStorage(buildConfig(baseUrl, false));
    WxRuntimeException ex = expectThrows(WxRuntimeException.class, () -> brokenClient.getAccessToken(true));
    assertFalse(ex.getMessage().contains("TOP_SECRET_ABC"));
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testOAuth2ValidationEncodingAndSanitization() throws Exception {
    String baseUrl = startMockServer();
    WxMpServiceHttpClientImpl client = new WxMpServiceHttpClientImpl();
    client.setWxMpConfigStorage(buildConfig(baseUrl, false));
    WxMpOAuth2ServiceImpl oauth2 = new WxMpOAuth2ServiceImpl(client);

    String authUrl = oauth2.buildAuthorizationUrl("https://example.com/cb?a=1", "snsapi_userinfo", "st&1");
    assertTrue(authUrl.contains("state=st%261"));

    this.responseBody = "{\"access_token\":\"oa_tok\",\"expires_in\":7200,\"refresh_token\":\"oa_ref\",\"openid\":\"oa_open\"}";
    WxOAuth2AccessToken token = oauth2.getAccessToken("wx_app_1", "sec+ret=oa&1", "code+1=2");
    assertEquals(token.getAccessToken(), "oa_tok");
    assertTrue(this.lastRequestQuery.contains("secret=sec%2Bret%3Doa%261"));
    assertTrue(this.lastRequestQuery.contains("code=code%2B1%3D2"));

    this.responseBody = "{\"access_token\":\"oa_tok_2\",\"expires_in\":7200,\"refresh_token\":\"oa_ref_2\",\"openid\":\"oa_open\"}";
    WxOAuth2AccessToken refreshed = oauth2.refreshAccessToken("ref+tok=1");
    assertEquals(refreshed.getAccessToken(), "oa_tok_2");
    assertTrue(this.lastRequestQuery.contains("refresh_token=ref%2Btok%3D1"));

    this.responseBody = "{\"openid\":\"oa_open\",\"nickname\":\"Nick\",\"sex\":1}";
    WxOAuth2UserInfo userInfo = oauth2.getUserInfo(token, "zh_CN");
    assertEquals(userInfo.getOpenid(), "oa_open");

    this.responseBody = "{\"errcode\":0,\"errmsg\":\"ok\"}";
    assertTrue(oauth2.validateAccessToken(token));
    // 兼容历史 WxOAuth2ServiceImplTest 传空字段 WxOAuth2AccessToken
    assertTrue(oauth2.validateAccessToken(new WxOAuth2AccessToken()));

    expectThrows(IllegalArgumentException.class, () -> oauth2.getAccessToken("wx1", "", "code1"));
    expectThrows(IllegalArgumentException.class, () -> oauth2.refreshAccessToken(" "));
    expectThrows(IllegalArgumentException.class, () -> oauth2.getUserInfo(new WxOAuth2AccessToken(), null));
    expectThrows(IllegalArgumentException.class, () -> oauth2.validateAccessToken(null));

    // IOException / 异常消息脱敏
    WxMpService mockMp = mock(WxMpService.class);
    WxMpDefaultConfigImpl cfg = buildConfig("http://127.0.0.1:1", false);
    when(mockMp.getWxMpConfigStorage()).thenReturn(cfg);
    doReturn(client).when(mockMp).getRequestHttp();
    WxMpOAuth2ServiceImpl brokenOAuth = new WxMpOAuth2ServiceImpl(mockMp);
    WxErrorException oauthErr = expectThrows(WxErrorException.class, () -> brokenOAuth.getAccessToken("c1"));
    assertFalse(oauthErr.getMessage().contains("sec+ret=mp&top"));

    // getTicket 校验与编码
    expectThrows(IllegalArgumentException.class, () -> client.getTicket(null, false));
    BaseWxMpServiceImpl<?, ?> spyService = mock(BaseWxMpServiceImpl.class);
    when(spyService.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    WxMpDefaultConfigImpl ticketCfg = buildConfig(baseUrl, false);
    when(spyService.getWxMpConfigStorage()).thenReturn(ticketCfg);
    when(spyService.execute(any(RequestExecutor.class), anyString(), any()))
      .thenReturn("{\"ticket\":\"tk_1\",\"expires_in\":7200}");
    when(spyService.getTicket(TicketType.JSAPI, true)).thenCallRealMethod();
    assertEquals(spyService.getTicket(TicketType.JSAPI, true), "tk_1");
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testKefuContractsEncodingAndRedaction() throws Exception {
    WxMpKefuMessage aiMsg = WxMpKefuMessage.TEXT()
      .toUser("o_secret_user")
      .content("AI 客服回复内容")
      .isAiMsg(1)
      .businessId("biz_sub_01")
      .build();
    JsonObject msgJson = GsonParser.parse(aiMsg.toJson());
    assertEquals(msgJson.getAsJsonObject("aimsgcontext").get("is_ai_msg").getAsInt(), 1);
    assertEquals(msgJson.get("businessid").getAsString(), "biz_sub_01");
    assertFalse(aiMsg.toString().contains("o_secret_user"));
    assertFalse(aiMsg.toString().contains("AI 客服回复内容"));

    WxMpService mpService = mock(WxMpService.class);
    WxMpDefaultConfigImpl cfg = buildConfig("https://api.weixin.qq.com", false);
    when(mpService.getWxMpConfigStorage()).thenReturn(cfg);
    doReturn(new WxMpServiceHttpClientImpl()).when(mpService).getRequestHttp();
    when(mpService.get(eq(WxMpApiUrl.Kefu.GET_KF_LIST), anyString()))
      .thenReturn("{\"kf_list\":[{\"kf_account\":\"kf1@gh\",\"kf_nick\":\"客服1\",\"kf_openid\":\"kf_op_secret\"}]}");
    when(mpService.get(eq(WxMpApiUrl.Kefu.GET_ONLINE_KF_LIST), anyString()))
      .thenReturn("{\"kf_online_list\":[{\"kf_account\":\"kf1@gh\",\"status\":1,\"kf_openid\":\"kf_op_online\"}]}");
    when(mpService.post(any(WxMpApiUrl.class), anyString())).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    when(mpService.get(anyString(), any())).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxMpKefuServiceImpl kefuService = new WxMpKefuServiceImpl(mpService);
    WxMpKfList kfList = kefuService.kfList("biz+1");
    assertEquals(kfList.getKfList().get(0).getKfOpenid(), "kf_op_secret");
    assertFalse(kfList.toString().contains("kf_op_secret"));
    assertFalse(kfList.getKfList().get(0).toString().contains("kf_op_secret"));

    WxMpKfOnlineList onlineList = kefuService.kfOnlineList("biz+1");
    assertEquals(onlineList.getKfOnlineList().get(0).getKfOpenid(), "kf_op_online");
    assertFalse(onlineList.toString().contains("kf_op_online"));

    assertTrue(kefuService.sendKfTypingState("o_user_1", "Typing", "biz_sub_01"));
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(mpService).post(eq(WxMpApiUrl.Kefu.CUSTOM_TYPING), bodyCaptor.capture());
    assertEquals(GsonParser.parse(bodyCaptor.getValue()).get("businessid").getAsString(), "biz_sub_01");

    // 校验 URL 编码
    assertTrue(kefuService.kfAccountDel("a+b@test"));
    ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
    verify(mpService).get(urlCaptor.capture(), any());
    assertTrue(urlCaptor.getValue().contains("kf_account=a%2Bb%40test"));

    // 参数拦截
    expectThrows(IllegalArgumentException.class, () -> kefuService.kfAccountDel(" "));
    expectThrows(IllegalArgumentException.class, () -> kefuService.kfSessionGet(""));
    expectThrows(IllegalArgumentException.class, () -> kefuService.kfSessionList(null));
    expectThrows(IllegalArgumentException.class, () -> kefuService.sendKfTypingState("", "Typing", null));
    expectThrows(IllegalArgumentException.class, () -> kefuService.kfMsgList(null, new Date(), 1L, 10));
    expectThrows(WxErrorException.class, () -> kefuService.kfMsgList(new Date(), new Date(), 1L, 0));
    File missingFile = new File("non_existent_avatar.jpg");
    expectThrows(IllegalArgumentException.class, () -> kefuService.kfAccountUploadHeadImg("kf@gh", missingFile));

    // 客服 Bean 脱敏检查
    WxMpKfAccountRequest kfAccReq = WxMpKfAccountRequest.builder()
      .kfAccount("kf_secret@gh").nickName("张客服").inviteWx("wx_inv_secret").build();
    assertFalse(kfAccReq.toString().contains("kf_secret@gh"));
    assertFalse(kfAccReq.toString().contains("wx_inv_secret"));

    WxMpKfSessionRequest sessReq = new WxMpKfSessionRequest("kf_secret@gh", "open_sess_secret");
    assertFalse(sessReq.toString().contains("open_sess_secret"));

    WxMpKfMsgRecord record = new WxMpKfMsgRecord();
    record.setOpenid("open_msg_secret");
    record.setText("客户聊天隐私内容");
    record.setWorker("kf_secret@gh");
    assertFalse(record.toString().contains("open_msg_secret"));
    assertFalse(record.toString().contains("客户聊天隐私内容"));
    WxMpKfMsgList msgList = new WxMpKfMsgList();
    msgList.setRecords(Collections.singletonList(record));
    assertFalse(msgList.toString().contains("客户聊天隐私内容"));

    WxMpKfSession session = new WxMpKfSession();
    session.setOpenid("open_wait_secret");
    session.setKfAccount("kf_secret@gh");
    assertFalse(session.toString().contains("open_wait_secret"));
    WxMpKfSessionGetResult sessGet = new WxMpKfSessionGetResult();
    sessGet.setKfAccount("kf_secret@gh");
    assertFalse(sessGet.toString().contains("kf_secret@gh"));
    WxMpKfSessionList sessList = new WxMpKfSessionList();
    sessList.setKfSessionList(Collections.singletonList(session));
    assertFalse(sessList.toString().contains("open_wait_secret"));
    WxMpKfSessionWaitCaseList waitList = new WxMpKfSessionWaitCaseList();
    waitList.setKfSessionWaitCaseList(Collections.singletonList(session));
    assertFalse(waitList.toString().contains("open_wait_secret"));
  }

  @Test
  public void testInvoiceUserMenuContractsAndRedaction() throws Exception {
    // 报销发票：trip_pdf_ur 官方拼写与 trip_pdf_url 兼容 + 脱敏
    String invJsonUr = "{\"card_id\":\"c1\",\"openid\":\"open_inv_secret\","
      + "\"user_info\":{\"title\":\"公司A\",\"pdf_url\":\"https://inv/pdf_secret\",\"trip_pdf_ur\":\"https://inv/trip_ur\","
      + "\"buyer_number\":\"91110000SECRET\",\"buyer_bank_account\":\"622202SECRET\"}}";
    InvoiceInfoResponse respUr = InvoiceInfoResponse.fromJson(invJsonUr);
    assertEquals(respUr.getUserInfo().getTripPdfUrl(), "https://inv/trip_ur");
    assertFalse(respUr.toString().contains("open_inv_secret"));
    assertFalse(respUr.getUserInfo().toString().contains("91110000SECRET"));
    assertFalse(respUr.getUserInfo().toString().contains("622202SECRET"));

    String invJsonUrl = "{\"card_id\":\"c2\",\"user_info\":{\"trip_pdf_url\":\"https://inv/trip_url\"}}";
    assertEquals(InvoiceInfoResponse.fromJson(invJsonUrl).getUserInfo().getTripPdfUrl(), "https://inv/trip_url");

    // 商户/报销发票服务参数校验与脱敏
    WxMpService mpService = mock(WxMpService.class);
    WxMpCardService cardService = mock(WxMpCardService.class);
    when(mpService.post(any(WxMpApiUrl.class), anyString()))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(40001).errorMsg("err access_token=tok_inv_secret").build()));

    WxMpMerchantInvoiceServiceImpl merchantInv = new WxMpMerchantInvoiceServiceImpl(mpService, cardService);
    InvoiceAuthDataRequest authDataReq = new InvoiceAuthDataRequest();
    authDataReq.setSPappid("pappid_secret");
    authDataReq.setOrderId("ord_1");
    assertFalse(authDataReq.toString().contains("pappid_secret"));
    WxErrorException invErr = expectThrows(WxErrorException.class, () -> merchantInv.getAuthData(authDataReq));
    assertFalse(invErr.getMessage().contains("tok_inv_secret"));
    expectThrows(IllegalArgumentException.class, () -> merchantInv.getAuthPageUrl(new InvoiceAuthPageRequest()));
    expectThrows(IllegalArgumentException.class, () -> merchantInv.rejectInvoice(new InvoiceRejectRequest()));

    WxMpReimburseInvoiceServiceImpl reimburseInv = new WxMpReimburseInvoiceServiceImpl(mpService);
    InvoiceInfoRequest infoReq = InvoiceInfoRequest.builder().cardId("c1").encryptCode("enc_secret").build();
    assertFalse(infoReq.toString().contains("enc_secret"));
    WxErrorException reErr = expectThrows(WxErrorException.class, () -> reimburseInv.getInvoiceInfo(infoReq));
    assertFalse(reErr.getMessage().contains("tok_inv_secret"));
    expectThrows(IllegalArgumentException.class, () -> reimburseInv.getInvoiceBatch(new InvoiceBatchRequest()));
    expectThrows(IllegalArgumentException.class, () -> reimburseInv.updateInvoiceStatus(new UpdateInvoiceStatusRequest()));
    expectThrows(IllegalArgumentException.class, () -> reimburseInv.updateStatusBatch(new UpdateStatusBatchRequest()));

    // 商户发票结果脱敏与 Serializable
    InvoiceAuthPageResult authPageRes = new InvoiceAuthPageResult();
    authPageRes.setAuthUrl("https://auth/secret_token_url");
    authPageRes.setAppid("wx_inv_secret");
    assertFalse(authPageRes.toString().contains("secret_token_url"));

    InvoiceAuthDataResult authDataRes = new InvoiceAuthDataResult();
    InvoiceAuthDataResult.UserAuthInfo uai = new InvoiceAuthDataResult.UserAuthInfo();
    InvoiceAuthDataResult.BizField bf = new InvoiceAuthDataResult.BizField();
    bf.setTaxNo("91310000SECRET");
    bf.setBankNo("62148300SECRET");
    uai.setBizField(bf);
    authDataRes.setUserAuthInfo(uai);
    assertFalse(authDataRes.toString().contains("91310000SECRET"));
    assertFalse(bf.toString().contains("62148300SECRET"));

    MerchantContactInfo contactInfo = new MerchantContactInfo();
    contactInfo.setPhone("13811112222");
    assertFalse(contactInfo.toString().contains("13811112222"));

    InvoiceResult invResult = new InvoiceResult();
    InvoiceResult.InvoiceDetail invDetail = new InvoiceResult.InvoiceDetail();
    invDetail.setPdfurl("https://inv/pdf_secret");
    invResult.setInvoicedetail(invDetail);
    assertFalse(invResult.toString().contains("pdf_secret"));

    // User 参数编码、校验与脱敏
    WxMpService userMp = mock(WxMpService.class);
    when(userMp.get(eq(WxMpApiUrl.User.USER_INFO_URL), anyString()))
      .thenReturn("{\"subscribe\":1,\"openid\":\"open_u_secret\",\"unionid\":\"union_u_secret\",\"nickname\":\"敏感昵称\"}");
    when(userMp.get(eq(WxMpApiUrl.User.USER_GET_URL), any()))
      .thenReturn("{\"total\":1,\"count\":1,\"data\":{\"openid\":[\"open_list_secret\"]},\"next_openid\":\"next_secret\"}");
    WxMpUserServiceImpl userService = new WxMpUserServiceImpl(userMp);

    WxMpUser mpUser = userService.userInfo("o+1=2", null);
    ArgumentCaptor<String> qCaptor = ArgumentCaptor.forClass(String.class);
    verify(userMp).get(eq(WxMpApiUrl.User.USER_INFO_URL), qCaptor.capture());
    assertTrue(qCaptor.getValue().contains("openid=o%2B1%3D2"));
    assertFalse(mpUser.toString().contains("open_u_secret"));
    assertFalse(mpUser.toString().contains("union_u_secret"));
    assertFalse(mpUser.toString().contains("敏感昵称"));

    WxMpUserList uList = userService.userList("next+1");
    assertFalse(uList.toString().contains("open_list_secret"));
    assertFalse(uList.toString().contains("next_secret"));

    expectThrows(IllegalArgumentException.class, () -> userService.userInfo(" ", null));
    expectThrows(IllegalArgumentException.class, () -> userService.changeOpenid("gh_1", Collections.emptyList()));
    expectThrows(IllegalArgumentException.class, () -> userService.userInfoList((WxMpUserQuery) null));

    WxMpChangeOpenid chOpen = new WxMpChangeOpenid();
    chOpen.setOriOpenid("ori_secret");
    chOpen.setNewOpenid("new_secret");
    assertFalse(chOpen.toString().contains("ori_secret"));
    assertFalse(chOpen.toString().contains("new_secret"));

    WxMpUserBlacklistGetResult blRes = new WxMpUserBlacklistGetResult();
    blRes.getOpenidList().add("bl_secret");
    assertFalse(blRes.toString().contains("bl_secret"));

    WxMpUserQuery uQuery = new WxMpUserQuery(Collections.singletonList("q_open_secret"));
    assertFalse(uQuery.toString().contains("q_open_secret"));

    // Serializable 检查
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
      oos.writeObject(mpUser);
    }
    try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
      WxMpUser restored = (WxMpUser) ois.readObject();
      assertEquals(restored.getOpenId(), "open_u_secret");
    }

    // Menu 校验与 article_id 兼容性
    WxMpMenuServiceImpl menuService = new WxMpMenuServiceImpl(userMp);
    expectThrows(IllegalArgumentException.class, () -> menuService.menuTryMatch(" "));
    expectThrows(IllegalArgumentException.class, () -> menuService.menuDelete(" "));
    WxMenu menu = new WxMenu();
    WxMenuButton btn = new WxMenuButton();
    btn.setType("article_view_limited");
    btn.setArticleId("art_123");
    menu.setButtons(Collections.singletonList(btn));
    assertEquals(GsonParser.parse(menu.toJson()).getAsJsonArray("button").get(0).getAsJsonObject().get("article_id").getAsString(), "art_123");
  }
}
