package cn.binarywang.wx.miniapp.api.impl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaGetUserNotifyRequest;
import cn.binarywang.wx.miniapp.bean.WxMaGetUserNotifyResult;
import cn.binarywang.wx.miniapp.bean.WxMaPhoneNumberInfo;
import cn.binarywang.wx.miniapp.bean.WxMaServiceNotifyExtRequest;
import cn.binarywang.wx.miniapp.bean.WxMaServiceNotifyRequest;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressAccount;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressPath;
import cn.binarywang.wx.miniapp.bean.express.WxMaExpressPrinter;
import cn.binarywang.wx.miniapp.bean.express.request.WxMaExpressAddOrderRequest;
import cn.binarywang.wx.miniapp.bean.express.request.WxMaExpressBindAccountRequest;
import cn.binarywang.wx.miniapp.bean.express.request.WxMaExpressGetOrderRequest;
import cn.binarywang.wx.miniapp.bean.express.request.WxMaExpressOrderPerson;
import cn.binarywang.wx.miniapp.bean.express.request.WxMaExpressPrinterUpdateRequest;
import cn.binarywang.wx.miniapp.bean.express.result.WxMaExpressOrderInfoResult;
import cn.binarywang.wx.miniapp.bean.internet.WxMaInternetResponse;
import cn.binarywang.wx.miniapp.bean.internet.WxMaInternetUserKeyInfo;
import cn.binarywang.wx.miniapp.bean.security.WxMaMediaSecCheckCheckRequest;
import cn.binarywang.wx.miniapp.bean.security.WxMaMsgSecCheckCheckRequest;
import cn.binarywang.wx.miniapp.bean.urllink.request.QueryUrlLinkRequest;
import cn.binarywang.wx.miniapp.bean.urllink.response.QueryUrlLinkResponse;
import cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Collections;
import java.util.Map;
import me.chanjar.weixin.common.error.WxErrorException;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

/**
 * 微信小程序 35 项核心接口深度审计补充离线单元测试.
 */
public class WxMaCoreAudit1Test {

  @Test
  public void testGetPaidUnionIdEncodingAndSanitization() throws WxErrorException {
    final String[] capturedQuery = new String[1];
    WxMaServiceHttpClientImpl service = new WxMaServiceHttpClientImpl() {
      @Override
      public String get(String url, String queryParam) throws WxErrorException {
        capturedQuery[0] = queryParam;
        if ("trigger_err".equals(queryParam) || (queryParam != null && queryParam.contains("err_open"))) {
          throw new WxErrorException("请求失败 access_token=secret_tok_999&openid=err_open");
        }
        return "{\"unionid\":\"u_123456\"}";
      }
    };

    String unionId = service.getPaidUnionId("open id+1", "tx&id=1", "mch_1", "out=2");
    assertEquals(unionId, "u_123456");
    assertTrue(capturedQuery[0].contains("openid=open+id%2B1"));
    assertTrue(capturedQuery[0].contains("transaction_id=tx%26id%3D1"));
    assertTrue(capturedQuery[0].contains("out_trade_no=out%3D2"));

    expectThrows(WxErrorException.class, () -> service.getPaidUnionId(" ", null, null, null));
    WxErrorException err = expectThrows(WxErrorException.class,
      () -> service.getPaidUnionId("err_open", "tx1", null, null));
    assertFalse(err.getMessage().contains("secret_tok_999"));
  }

  @Test
  public void testUserEncryptKeyAndPhoneNumberSanitization() throws WxErrorException {
    WxMaService maService = mock(WxMaService.class);
    when(maService.post(anyString(), eq(""))).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"key_info_list\":[{\"encrypt_key\":\"aes_secret_key_01\","
        + "\"version\":10,\"expire_in\":3600,\"iv\":\"iv_secret_01\",\"create_time\":1710000000}]}");

    WxMaInternetServiceImpl internetService = new WxMaInternetServiceImpl(maService);
    WxMaInternetResponse resp = internetService.getUserEncryptKey("open+id/1", "sig+val=", "hmac_sha256");
    ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
    verify(maService).post(urlCaptor.capture(), eq(""));
    assertTrue(urlCaptor.getValue().contains("openid=open%2Bid%2F1"));
    assertTrue(urlCaptor.getValue().contains("signature=sig%2Bval%3D"));

    WxMaInternetUserKeyInfo keyInfo = resp.getKeyInfoList().get(0);
    assertEquals(keyInfo.getEncryptKey(), "aes_secret_key_01");
    assertFalse(resp.toString().contains("aes_secret_key_01"));
    assertFalse(keyInfo.toString().contains("aes_secret_key_01"));
    assertFalse(keyInfo.toString().contains("iv_secret_01"));

    // 双参 sessionKey 重载 + 空参校验 + 异常脱敏
    WxMaInternetResponse sessionKeyResp = internetService.getUserEncryptKey("open+id/2", "raw_session_key==");
    assertEquals(sessionKeyResp.getKeyInfoList().get(0).getVersion(), Integer.valueOf(10));
    expectThrows(WxErrorException.class, () -> internetService.getUserEncryptKey("", "sig", "hmac_sha256"));
    expectThrows(WxErrorException.class, () -> internetService.getUserEncryptKey("open", null));

    when(maService.post(anyString(), eq("")))
      .thenThrow(new WxErrorException("请求异常 access_token=secret_tok_enc&openid=oEncSecret"));
    WxErrorException encErr = expectThrows(WxErrorException.class,
      () -> internetService.getUserEncryptKey("oEncSecret", "sig", "hmac_sha256"));
    assertFalse(encErr.getMessage().contains("secret_tok_enc"));
    assertFalse(encErr.getMessage().contains("oEncSecret"));

    when(maService.post(eq(WxMaApiUrlConstants.User.GET_PHONE_NUMBER_URL), anyString()))
      .thenReturn("{\"errcode\":0,\"phone_info\":{\"phoneNumber\":\"13800138000\",\"purePhoneNumber\":\"13800138000\",\"countryCode\":\"86\"}}");
    WxMaUserServiceImpl userService = new WxMaUserServiceImpl(maService);
    WxMaPhoneNumberInfo phoneInfo = userService.getPhoneNumber("code_1", "open_1");
    assertEquals(phoneInfo.getPhoneNumber(), "13800138000");
    assertFalse(phoneInfo.toString().contains("13800138000"));
  }

  @Test
  public void testQueryUrlLinkNewFieldsAndSanitization() throws Exception {
    WxMaService maService = mock(WxMaService.class);
    when(maService.post(eq(WxMaApiUrlConstants.Link.QUERY_URLLINK_URL), any(QueryUrlLinkRequest.class)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"visit_openid\":\"oVisitSecret\","
        + "\"url_link_info\":{\"appid\":\"wx1\",\"path\":\"pages/index\",\"query\":\"a=1\","
        + "\"env_version\":\"release\",\"cloud_base\":{\"env\":\"prod-env\",\"domain\":\"example.com\"}},"
        + "\"quota_info\":{\"remain_visit_quota\":99999}}");

    WxMaLinkServiceImpl linkService = new WxMaLinkServiceImpl(maService);
    QueryUrlLinkRequest req = QueryUrlLinkRequest.builder().urlLink("https://wxaurl.cn/abc").queryType(1).build();
    assertTrue(WxMaGsonBuilder.create().toJson(req).contains("\"query_type\":1"));

    QueryUrlLinkResponse resp = linkService.queryUrlLink(req);
    assertEquals(resp.getQuotaInfo().getRemainVisitQuota(), Long.valueOf(99999L));
    assertEquals(resp.getUrlLinkInfo().getCloudBase().getEnv(), "prod-env");
    assertFalse(resp.toString().contains("oVisitSecret"));

    // Java 原生序列化往返验证 CloudBase 与 QueryUrlLinkResponse 可序列化
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
      oos.writeObject(resp);
    }
    QueryUrlLinkResponse deserialized;
    try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
      deserialized = (QueryUrlLinkResponse) ois.readObject();
    }
    assertEquals(deserialized.getUrlLinkInfo().getCloudBase().getEnv(), "prod-env");
    assertEquals(deserialized.getQuotaInfo().getRemainVisitQuota(), Long.valueOf(99999L));

    // 旧全参构造器兼容性回归
    QueryUrlLinkRequest legacyReq = new QueryUrlLinkRequest("https://wxaurl.cn/legacy");
    assertEquals(legacyReq.getUrlLink(), "https://wxaurl.cn/legacy");
    QueryUrlLinkResponse.UrlLinkInfo legacyInfo = new QueryUrlLinkResponse.UrlLinkInfo(
      "wx_legacy", "pages/legacy", "x=1", 100L, 200L, "release");
    QueryUrlLinkResponse legacyResp = new QueryUrlLinkResponse("oLegacy", legacyInfo);
    assertEquals(legacyResp.getVisitOpenid(), "oLegacy");
    assertEquals(legacyResp.getUrlLinkInfo().getAppid(), "wx_legacy");
  }

  @Test
  public void testBaseServiceSensitiveRequestPaths() {
    BaseWxMaServiceImpl<?, ?> baseService = new WxMaServiceHttpClientImpl();
    assertTrue(baseService.isSensitiveRequest(WxMaService.GET_PAID_UNION_ID_URL));
    assertTrue(baseService.isSensitiveRequest(WxMaService.GET_PAID_UNION_ID_URL + "?openid=o1"));
    assertTrue(baseService.isSensitiveRequest(WxMaApiUrlConstants.Internet.GET_USER_ENCRYPT_KEY));
    assertTrue(baseService.isSensitiveRequest(WxMaApiUrlConstants.Internet.GET_USER_ENCRYPT_KEY + "?openid=o1"));
    assertTrue(baseService.isSensitiveRequest(WxMaApiUrlConstants.User.GET_PHONE_NUMBER_URL));
    assertTrue(baseService.isSensitiveRequest(WxMaApiUrlConstants.Express.ADD_ORDER_URL));
    assertTrue(baseService.isSensitiveRequest(WxMaApiUrlConstants.Express.GET_ORDER_URL));
    assertTrue(baseService.isSensitiveRequest(WxMaApiUrlConstants.Express.GET_PATH_URL));
    assertTrue(baseService.isSensitiveRequest(WxMaApiUrlConstants.SecCheck.MSG_SEC_CHECK_URL));
    assertTrue(baseService.isSensitiveRequest(WxMaApiUrlConstants.SecCheck.MEDIA_CHECK_ASYNC_URL));
    assertTrue(baseService.isSensitiveRequest(WxMaApiUrlConstants.Subscribe.SERVICE_NOTIFY_SET_URL));
    assertTrue(baseService.isSensitiveRequest(WxMaApiUrlConstants.Subscribe.SERVICE_NOTIFY_SET_EXT_URL));
    assertTrue(baseService.isSensitiveRequest(WxMaApiUrlConstants.Subscribe.SERVICE_NOTIFY_GET_URL));
    assertFalse(baseService.isSensitiveRequest(null));
    assertFalse(baseService.isSensitiveRequest(WxMaApiUrlConstants.Qrcode.CREATE_QRCODE_URL));
  }

  @Test
  public void testSubscribeNotifyAndSecCheckBeanSanitization() {
    WxMaServiceNotifyRequest notifyReq = WxMaServiceNotifyRequest.builder()
      .openid("oCardSecret").notifyType(1).notifyCode("tok_card_secret")
      .contentJson("{\"status\":1}").checkJson("{\"tx\":\"420001\"}").build();
    String notifyStr = notifyReq.toString();
    assertFalse(notifyStr.contains("oCardSecret"));
    assertFalse(notifyStr.contains("tok_card_secret"));
    assertFalse(notifyStr.contains("420001"));

    WxMaServiceNotifyExtRequest extReq = WxMaServiceNotifyExtRequest.builder()
      .openid("oCardSecret").notifyType(1).notifyCode("tok_card_secret").extJson("{\"ext\":1}").build();
    assertFalse(extReq.toString().contains("oCardSecret"));
    assertFalse(extReq.toString().contains("tok_card_secret"));

    WxMaGetUserNotifyRequest getReq = WxMaGetUserNotifyRequest.builder()
      .openid("oCardSecret").notifyCode("tok_card_secret").notifyType(1).build();
    assertFalse(getReq.toString().contains("oCardSecret"));
    assertFalse(getReq.toString().contains("tok_card_secret"));

    WxMaGetUserNotifyResult.NotifyInfo info = new WxMaGetUserNotifyResult.NotifyInfo();
    info.setNotifyType(1);
    info.setContentJson("{\"secret\":\"val\"}");
    assertFalse(info.toString().contains("secret"));

    WxMaMsgSecCheckCheckRequest msgReq = WxMaMsgSecCheckCheckRequest.builder()
      .openid("oSecSecret").content("敏感待审文本").nickname("用户昵称").signature("个性签名").scene(1).version("2").build();
    String msgStr = msgReq.toString();
    assertFalse(msgStr.contains("oSecSecret"));
    assertFalse(msgStr.contains("敏感待审文本"));
    assertFalse(msgStr.contains("用户昵称"));
    assertFalse(msgStr.contains("个性签名"));

    WxMaMediaSecCheckCheckRequest mediaReq = WxMaMediaSecCheckCheckRequest.builder()
      .openid("oMediaSecret").mediaUrl("https://private.example.org/a.png").mediaType(2).version(2).scene(1).build();
    assertFalse(mediaReq.toString().contains("oMediaSecret"));
    assertFalse(mediaReq.toString().contains("private.example.org"));
  }

  @Test
  public void testExpressNewFieldsAndSensitiveSanitization() {
    WxMaExpressAddOrderRequest addOrder = WxMaExpressAddOrderRequest.builder()
      .orderId("ord_exp_001")
      .openid("oExpSecret")
      .deliveryId("YTO")
      .bizId("biz_001")
      .takeMode(1)
      .customRemark("易碎物品")
      .sender(new WxMaExpressOrderPerson("张三", "010-1234", "13800001111", "公司", "100000", "CN", "北京", "北京", "朝阳", "秘密街道1号"))
      .receiver(new WxMaExpressOrderPerson("李四", null, "13900002222", null, null, null, "上海", "上海", "浦东", "秘密街道2号"))
      .build();
    String addJson = addOrder.toJson();
    assertTrue(addJson.contains("\"take_mode\":1"));
    String addStr = addOrder.toString();
    assertFalse(addStr.contains("ord_exp_001"));
    assertFalse(addStr.contains("oExpSecret"));
    assertFalse(addStr.contains("13800001111"));
    assertFalse(addStr.contains("秘密街道1号"));

    WxMaExpressGetOrderRequest getOrder = WxMaExpressGetOrderRequest.builder()
      .orderId("ord_exp_002")
      .openid("oGetSecret")
      .deliveryId("SF")
      .waybillId("wb_exp_002")
      .printType(1)
      .build();
    assertTrue(getOrder.toJson().contains("\"print_type\":1"));
    assertFalse(getOrder.toString().contains("oGetSecret"));
    assertFalse(getOrder.toString().contains("wb_exp_002"));

    WxMaExpressOrderInfoResult orderResult = WxMaExpressOrderInfoResult.fromJson(
      "{\"errcode\":0,\"order_id\":\"ord_exp_002\",\"delivery_id\":\"SF\","
        + "\"waybill_id\":\"wb_exp_002\",\"print_html\":\"PGh0bWw+\",\"order_status\":0,"
        + "\"waybill_data\":[{\"key\":\"secret_k\",\"value\":\"secret_v\"}]}");
    assertEquals(orderResult.getDeliveryId(), "SF");
    String orderResultStr = orderResult.toString();
    assertFalse(orderResultStr.contains("ord_exp_002"));
    assertFalse(orderResultStr.contains("wb_exp_002"));
    assertFalse(orderResultStr.contains("PGh0bWw+"));
    assertFalse(orderResultStr.contains("secret_v"));

    // 旧全参构造器兼容性回归（物流）
    WxMaExpressGetOrderRequest legacyGetOrder = new WxMaExpressGetOrderRequest(
      "ord_leg", "o_leg", "YTO", "wb_leg");
    assertEquals(legacyGetOrder.getWaybillId(), "wb_leg");
    WxMaExpressOrderInfoResult legacyOrderRes = new WxMaExpressOrderInfoResult(
      "ord_leg", "wb_leg", "html", Collections.<Map<String, String>>emptyList(), 0);
    assertEquals(legacyOrderRes.getOrderStatus(), Integer.valueOf(0));
    WxMaExpressAddOrderRequest legacyAddOrder = new WxMaExpressAddOrderRequest(
      0, "wx1", "ord_leg", "o_leg", "YTO", "biz_leg", "remark", 1, 100L,
      null, null, null, null, null, null);
    assertEquals(legacyAddOrder.getOrderId(), "ord_leg");

    WxMaExpressBindAccountRequest bindReq = WxMaExpressBindAccountRequest.builder()
      .type("bind").bizId("biz_secret").deliveryId("EMS").password("pwd_secret").remarkContent("电话:13800009999").build();
    String bindStr = bindReq.toString();
    assertFalse(bindStr.contains("pwd_secret"));
    assertFalse(bindStr.contains("biz_secret"));
    assertFalse(bindStr.contains("13800009999"));

    WxMaExpressPrinterUpdateRequest printerReq = WxMaExpressPrinterUpdateRequest.builder()
      .openid("oPrinterSecret").updateType("bind").tagidList("1,2").build();
    assertFalse(printerReq.toString().contains("oPrinterSecret"));

    WxMaExpressPrinter printer = new WxMaExpressPrinter(1, Collections.singletonList("oPrinterSecret"), null);
    assertFalse(printer.toString().contains("oPrinterSecret"));

    WxMaExpressPath path = new WxMaExpressPath("oPathSecret", "SF", "wb_secret", 0, Collections.emptyList());
    assertFalse(path.toString().contains("oPathSecret"));
    assertFalse(path.toString().contains("wb_secret"));

    WxMaExpressAccount account = new WxMaExpressAccount();
    account.setBizId("biz_secret");
    account.setRemarkContent("联系人:王五");
    assertFalse(account.toString().contains("biz_secret"));
    assertFalse(account.toString().contains("王五"));
  }
}
