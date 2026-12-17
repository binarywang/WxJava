package cn.binarywang.wx.miniapp.api.impl;

import static org.testng.AssertJUnit.*;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.intractiy.*;
import cn.binarywang.wx.miniapp.bean.openapi.WxMiniGetApiQuotaResult;
import cn.binarywang.wx.miniapp.constant.WxMaApiUrlConstants;
import cn.binarywang.wx.miniapp.test.ApiTestModule;
import cn.binarywang.wx.miniapp.test.TestConfig;
import com.google.gson.JsonObject;
import com.google.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import me.chanjar.weixin.common.bean.ToJson;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.test.MockWeixinServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Guice;
import org.testng.annotations.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

@Test
@Guice(modules = ApiTestModule.class)
public class WxMaIntracityServiceImpleTest {
  private static final Logger logger = LoggerFactory.getLogger(WxMaIntracityServiceImpleTest.class);

  @Inject private WxMaService wxService;

  private String prevWechatMpAppid;
  private String prevAesKey;
  private String prevAesKeySn;
  private String prevRsaPrivateKey;
  private String prevRsaPrivateKeySn;
  private boolean mockConfigured;

  @BeforeClass
  public void setupMockSignature() throws Exception {
    if (MockWeixinServer.isLiveMode()) {
      return;
    }
    MockWeixinServer server = ApiTestModule.getMockServer();
    if (server == null) {
      return;
    }
    TestConfig config = (TestConfig) this.wxService.getWxMaConfig();
    this.prevWechatMpAppid = config.getWechatMpAppid();
    this.prevAesKey = config.getApiSignatureAesKey();
    this.prevAesKeySn = config.getApiSignatureAesKeySn();
    this.prevRsaPrivateKey = config.getApiSignatureRsaPrivateKey();
    this.prevRsaPrivateKeySn = config.getApiSignatureRsaPrivateKeySn();

    byte[] aesBytes = new byte[32];
    new SecureRandom().nextBytes(aesBytes);
    final String aesKeyB64 = Base64.getEncoder().encodeToString(aesBytes);
    final String aesKeySn = "mock_aes_sn";
    final String appId = config.getAppid();

    KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
    kpg.initialize(2048);
    KeyPair kp = kpg.generateKeyPair();
    String pkcs8Pem = "-----BEGIN PRIVATE KEY-----\n"
      + Base64.getMimeEncoder(64, "\n".getBytes(StandardCharsets.UTF_8)).encodeToString(kp.getPrivate().getEncoded())
      + "\n-----END PRIVATE KEY-----";

    config.setWechatMpAppid(appId);
    config.setApiSignatureAesKey(aesKeyB64);
    config.setApiSignatureAesKeySn(aesKeySn);
    config.setApiSignatureRsaPrivateKey(pkcs8Pem);
    config.setApiSignatureRsaPrivateKeySn("mock_rsa_sn");
    this.mockConfigured = true;

    final AtomicBoolean storeCreated = new AtomicBoolean(false);
    final AtomicReference<String> payModeRef = new AtomicReference<>("PAY_MODE_STORE");
    final AtomicBoolean orderCanceled = new AtomicBoolean(false);

    server.stubJson("/cgi-bin/express/intracity/apply", "{\"errcode\":0,\"errmsg\":\"ok\"}");
    server.stubHandler("/cgi-bin/express/intracity/createstore", req -> {
      storeCreated.set(true);
      return encryptedJson(req.getPath(), appId, aesBytes, aesKeySn,
        "{\"errcode\":0,\"errmsg\":\"ok\",\"wx_store_id\":\"mock_wx_store_001\"}");
    });
    server.stubHandler("/cgi-bin/express/intracity/querystore", req -> {
      if (!storeCreated.get()) {
        return encryptedJson(req.getPath(), appId, aesBytes, aesKeySn,
          "{\"errcode\":0,\"errmsg\":\"ok\",\"store_list\":[]}");
      }
      return encryptedJson(req.getPath(), appId, aesBytes, aesKeySn,
        "{\"errcode\":0,\"errmsg\":\"ok\",\"store_list\":[{\"wx_store_id\":\"mock_wx_store_001\",\"out_store_id\":\"test_out_store_001\",\"store_name\":\"MockStore\"}]}");
    });
    server.stubHandler("/cgi-bin/express/intracity/updatestore", req ->
      encryptedJson(req.getPath(), appId, aesBytes, aesKeySn, "{\"errcode\":0,\"errmsg\":\"ok\"}"));
    server.stubHandler("/cgi-bin/express/intracity/getpaymode", req ->
      encryptedJson(req.getPath(), appId, aesBytes, aesKeySn,
        "{\"errcode\":0,\"errmsg\":\"ok\",\"pay_mode\":\"" + payModeRef.get() + "\"}"));
    server.stubHandler("/cgi-bin/express/intracity/setpaymode", req -> {
      payModeRef.set(PayMode.STORE == PayMode.valueOf(payModeRef.get().replace("PAY_MODE_", "")) ? "PAY_MODE_APP" : "PAY_MODE_STORE");
      return encryptedJson(req.getPath(), appId, aesBytes, aesKeySn, "{\"errcode\":0,\"errmsg\":\"ok\"}");
    });
    server.stubHandler("/cgi-bin/express/intracity/storecharge", req ->
      encryptedJson(req.getPath(), appId, aesBytes, aesKeySn,
        "{\"errcode\":0,\"errmsg\":\"ok\",\"payurl\":\"weixin://wxpay/bizpayurl?pr=mock\"}"));
    server.stubHandler("/cgi-bin/express/intracity/balancequery", req ->
      encryptedJson(req.getPath(), appId, aesBytes, aesKeySn,
        "{\"errcode\":0,\"errmsg\":\"ok\",\"balance\":10000}"));
    server.stubHandler("/cgi-bin/express/intracity/storerefund", req ->
      encryptedJson(req.getPath(), appId, aesBytes, aesKeySn,
        "{\"errcode\":0,\"errmsg\":\"ok\",\"refund_amount\":100}"));
    server.stubHandler("/cgi-bin/express/intracity/queryflow", req ->
      encryptedJson(req.getPath(), appId, aesBytes, aesKeySn,
        "{\"errcode\":0,\"errmsg\":\"ok\",\"flow_list\":[]}"));
    server.stubHandler("/cgi-bin/express/intracity/getcity", req ->
      encryptedJson(req.getPath(), appId, aesBytes, aesKeySn,
        "{\"errcode\":0,\"errmsg\":\"ok\",\"support_list\":[{\"service_trans_id\":\"SFTC\",\"city_list\":[{\"city_name\":\"北京市\",\"city_code\":\"110000\"}]}]}"));
    server.stubHandler("/cgi-bin/express/intracity/preaddorder", req ->
      encryptedJson(req.getPath(), appId, aesBytes, aesKeySn,
        "{\"errcode\":0,\"errmsg\":\"ok\",\"est_fee\":1200}"));
    server.stubHandler("/cgi-bin/express/intracity/addorder", req ->
      encryptedJson(req.getPath(), appId, aesBytes, aesKeySn,
        "{\"errcode\":0,\"errmsg\":\"ok\",\"wx_order_id\":\"mock_wx_order_001\"}"));
    server.stubHandler("/cgi-bin/express/intracity/queryorder", req ->
      encryptedJson(req.getPath(), appId, aesBytes, aesKeySn,
        "{\"errcode\":0,\"errmsg\":\"ok\",\"wx_order_id\":\"mock_wx_order_001\",\"store_order_id\":\"store-order-001\"}"));
    server.stubHandler("/cgi-bin/express/intracity/cancelorder", req -> {
      if (orderCanceled.compareAndSet(false, true)) {
        return encryptedJson(req.getPath(), appId, aesBytes, aesKeySn,
          "{\"errcode\":0,\"errmsg\":\"ok\",\"deductfee\":100}");
      }
      return encryptedJson(req.getPath(), appId, aesBytes, aesKeySn,
        "{\"errcode\":934011,\"errmsg\":\"order already canceled\"}");
    });
    server.stubHandler("/cgi-bin/openapi/quota/get", req ->
      encryptedJson(req.getPath(), appId, aesBytes, aesKeySn,
        "{\"errcode\":0,\"errmsg\":\"ok\",\"quota\":{\"daily_limit\":100000,\"used\":1,\"remain\":99999}}"));
    server.stubHandler("/cgi-bin/clear_quota", req ->
      encryptedJson(req.getPath(), appId, aesBytes, aesKeySn,
        "{\"errcode\":0,\"errmsg\":\"ok\"}"));
  }

  @AfterClass(alwaysRun = true)
  public void cleanupMockSignature() {
    if (!this.mockConfigured) {
      return;
    }
    TestConfig config = (TestConfig) this.wxService.getWxMaConfig();
    config.setWechatMpAppid(this.prevWechatMpAppid);
    config.setApiSignatureAesKey(this.prevAesKey);
    config.setApiSignatureAesKeySn(this.prevAesKeySn);
    config.setApiSignatureRsaPrivateKey(this.prevRsaPrivateKey);
    config.setApiSignatureRsaPrivateKeySn(this.prevRsaPrivateKeySn);
    MockWeixinServer server = ApiTestModule.getMockServer();
    if (server != null) {
      server.stubJson("/cgi-bin/openapi/quota/get",
        "{\"errcode\":0,\"errmsg\":\"ok\",\"quota\":{\"daily_limit\":100000,\"used\":1,\"remain\":99999}}");
      server.stubJson("/cgi-bin/clear_quota", "{\"errcode\":0,\"errmsg\":\"ok\"}");
    }
  }

  private static MockWeixinServer.MockResponse encryptedJson(
      String path, String appId, byte[] aesBytes, String aesKeySn, String plainJson) {
    try {
      String respTs = String.valueOf(System.currentTimeMillis() / 1000);
      String urlPath = "https://api.weixin.qq.com" + path;
      String aad = urlPath + "|" + appId + "|" + respTs + "|" + aesKeySn;
      byte[] iv = new byte[12];
      new SecureRandom().nextBytes(iv);
      Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
      cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(aesBytes, "AES"), new GCMParameterSpec(128, iv));
      cipher.updateAAD(aad.getBytes(StandardCharsets.UTF_8));
      byte[] out = cipher.doFinal(plainJson.getBytes(StandardCharsets.UTF_8));
      byte[] enc = Arrays.copyOfRange(out, 0, out.length - 16);
      byte[] tag = Arrays.copyOfRange(out, out.length - 16, out.length);
      Base64.Encoder b64 = Base64.getEncoder();
      String body = "{\"iv\":\"" + b64.encodeToString(iv)
        + "\",\"data\":\"" + b64.encodeToString(enc)
        + "\",\"authtag\":\"" + b64.encodeToString(tag) + "\"}";
      return MockWeixinServer.MockResponse.json(200, body)
        .withHeader("Wechatmp-Appid", appId)
        .withHeader("Wechatmp-TimeStamp", respTs);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  @Test
  public void testApiSignature() throws Exception {
    WxMiniGetApiQuotaResult result =
        wxService
            .getWxMaOpenApiService()
            .getApiQuota(
                WxMaApiUrlConstants.Intracity.APPLY_URL.substring(
                    "https://api.weixin.qq.com".length()));
    logger.info("apply 额度剩余 :{}", result.getQuota());
  }

  @Test
  public void testApiGetPostNullData() throws Exception {
    try {
      wxService.get(WxMaApiUrlConstants.Analysis.GET_USER_PORTRAIT_URL, null);
    } catch (NullPointerException npe) {
      logger.error("NullPointerException", npe);
      fail("遇到空指针 get(url, null)");
    } catch (WxErrorException wxErrorException) {
      // 这个是正常的，因为这里的调用没按照接口规则
    }
    // 走加密路径url
    try {
      wxService.post(WxMaApiUrlConstants.OpenApi.CLEAR_QUOTA, (Object) null);
    } catch (NullPointerException npe) {
      logger.error("NullPointerException", npe);
      fail("遇到空指针 post(url, Object null)");
    } catch (WxErrorException wxErrorException) {
      // 这个是正常的，因为这里的调用没按照接口规则
    }
    try {
      wxService.post(WxMaApiUrlConstants.OpenApi.CLEAR_QUOTA, (String) null);
    } catch (NullPointerException npe) {
      logger.error("NullPointerException", npe);
      fail("遇到空指针 post(url, String null)");
    } catch (WxErrorException wxErrorException) {
      // 这个是正常的，因为这里的调用没按照接口规则
    }
    try {
      wxService.post(WxMaApiUrlConstants.OpenApi.CLEAR_QUOTA, (JsonObject) null);
    } catch (NullPointerException npe) {
      logger.error("NullPointerException", npe);
      fail("遇到空指针 post(url, JsonObject null)");
    } catch (WxErrorException wxErrorException) {
      // 这个是正常的，因为这里的调用没按照接口规则
    }
    try {
      wxService.post(WxMaApiUrlConstants.OpenApi.CLEAR_QUOTA, (ToJson) null);
    } catch (NullPointerException npe) {
      logger.error("NullPointerException", npe);
      fail("遇到空指针 post(url, ToJson null)");
    } catch (WxErrorException wxErrorException) {
      // 这个是正常的，因为这里的调用没按照接口规则
    }

    // 不走加密路径URL
    try {
      wxService.post(WxMaApiUrlConstants.Intracity.APPLY_URL, (Object) null);
    } catch (NullPointerException npe) {
      logger.error("NullPointerException", npe);
      fail("遇到空指针 post(url, Object null)");
    } catch (WxErrorException wxErrorException) {
      // 这个是正常的，因为这里的调用没按照接口规则
    }
    try {
      wxService.post(WxMaApiUrlConstants.Intracity.APPLY_URL, (String) null);
    } catch (NullPointerException npe) {
      logger.error("NullPointerException", npe);
      fail("遇到空指针 post(url, String null)");
    } catch (WxErrorException wxErrorException) {
      // 这个是正常的，因为这里的调用没按照接口规则
    }
    try {
      wxService.post(WxMaApiUrlConstants.Intracity.APPLY_URL, (JsonObject) null);
    } catch (NullPointerException npe) {
      logger.error("NullPointerException", npe);
      fail("遇到空指针 post(url, JsonObject null)");
    } catch (WxErrorException wxErrorException) {
      // 这个是正常的，因为这里的调用没按照接口规则
    }
    try {
      wxService.post(WxMaApiUrlConstants.Intracity.APPLY_URL, (ToJson) null);
    } catch (NullPointerException npe) {
      logger.error("NullPointerException", npe);
      fail("遇到空指针 post(url, ToJson null)");
    } catch (WxErrorException wxErrorException) {
      // 这个是正常的，因为这里的调用没按照接口规则
    }
  }

  @Test
  public void testApply() throws Exception {
    logger.debug("testApply");
    try {
      wxService.getIntracityService().apply();
    } catch (WxErrorException wxEx) {
      if (wxEx.getError().getErrorCode() == 45009) {
        // 调用分钟频率受限
      } else {
        throw wxEx;
      }
    }
  }

  @Test
  public void testStoreRelatedApis() throws Exception {
    WxMaStore store = new WxMaStore();
    store.setStoreName("南京东路店");
    store.setOutStoreId("njdl-001");
    WxMaStore.AddressInfo addr = new WxMaStore.AddressInfo();
    addr.setProvince("上海市");
    addr.setCity("上海市");
    addr.setArea("黄浦区");
    addr.setStreet("");
    addr.setHouse("南京东路690号");
    addr.setLat(31.235318);
    addr.setLng(121.477284);
    addr.setPhone("021-23456789");
    store.setAddressInfo(addr);
    String wxStoreId;
    List<WxMaStore> result =
        wxService.getIntracityService().queryStoreByOutStoreId(store.getOutStoreId());
    if (result.isEmpty()) {
      wxStoreId = wxService.getIntracityService().createStore(store);
      logger.debug("create store result:{}", wxStoreId);
    } else {
      wxStoreId = result.get(0).getWxStoreId();
    }
    store.setWxStoreId(wxStoreId);
    addr.setPhone("021-23450000");
    store.setStoreName(null);
    wxService.getIntracityService().updateStore(store);
    List<WxMaStore> stores = wxService.getIntracityService().listAllStores();
    logger.info("listAllStores 查询到 {} 个门店 {}", stores.size(), stores);
    if (stores.size() > 0) {
      WxMaStore s =
          wxService.getIntracityService().queryStoreByWxStoreId(stores.get(0).getWxStoreId());
      assertNotNull(s);
      List<WxMaStore> list =
          wxService.getIntracityService().queryStoreByOutStoreId(stores.get(0).getOutStoreId());
      logger.info("queryStoreByOutStoreId 查询到 {} 个门店 {}", list.size(), list);
    }
  }

  @Test
  public void testStoreChargeRelated() throws Exception {
    List<WxMaStore> stores = wxService.getIntracityService().listAllStores();
    if (stores.isEmpty()) {
      logger.warn("没有门店，无法测试");
      return;
    }
    WxMaStore store = stores.get(0);

    WxMaGetPayModeResponse resp = wxService.getIntracityService().getPayMode();
    logger.debug("查询付费主体 {}", resp);
    PayMode currentPayMode = resp.getPayMode();
    // 只能用当前付费模式充值；否则微信接口会返回 错误代码：934025, 错误信息：pay_mode not match
    WxMaStoreChargeRequest request = new WxMaStoreChargeRequest();
    request.setPayMode(currentPayMode);
    request.setWxStoreId(store.getWxStoreId());
    request.setServiceTransId("DADA");
    request.setAmount(5000);
    String payUrl = wxService.getIntracityService().storeCharge(request);
    logger.debug("充值URL:{}", payUrl);

    // 查询余额
    WxMaStoreBalance balance =
        wxService.getIntracityService().balanceQuery(store.getWxStoreId(), null, PayMode.STORE);
    logger.debug("余额 {}", balance);

    // 退款
    WxMaStoreRefundRequest rr = new WxMaStoreRefundRequest();
    rr.setPayMode(PayMode.STORE);
    rr.setWxStoreId(store.getWxStoreId());
    rr.setServiceTransId("DADA");
    int refundAmount = wxService.getIntracityService().storeRefund(rr);
    logger.debug("退款:{}", refundAmount);

    // 查询流水
    WxMaQueryFlowRequest qfr = new WxMaQueryFlowRequest();
    qfr.setWxStoreId(store.getWxStoreId());
    WxMaStoreFlowResponse flowResponse = wxService.getIntracityService().queryFlow(qfr);
    logger.debug("查询流水 {}", flowResponse);
  }

  @Test
  public void testPayMode() throws Exception {
    WxMaGetPayModeResponse resp = wxService.getIntracityService().getPayMode();
    logger.debug("查询付费主体 {}", resp);
    PayMode newMode = resp.getPayMode() == PayMode.APP ? PayMode.STORE : PayMode.APP;
    logger.debug("set pay mode to {}", newMode);
    wxService.getIntracityService().setPayMode(newMode);
    WxMaGetPayModeResponse resp2 = wxService.getIntracityService().getPayMode();
    logger.debug("查询付费主体 {}", resp2);
  }

  @Test
  public void testGetCity() throws Exception {
    List<WxMaTransCity> list = wxService.getIntracityService().getCity(null);
    logger.debug("支持的城市 {}", list);
    List<WxMaTransCity> list2 = wxService.getIntracityService().getCity("SFTC");
    logger.debug("SFTC支持的城市有{}个", list2.get(0).getCityList().size());
  }

  @Test
  public void testOrderRelatived() throws Exception {
    List<WxMaStore> stores = wxService.getIntracityService().listAllStores();
    if (stores.isEmpty()) {
      logger.warn("没有门店，无法测试");
      return;
    }
    String wxStoreId = stores.get(0).getWxStoreId();
    {
      WxMaPreAddOrderRequest request = new WxMaPreAddOrderRequest();
      request.setWxStoreId(wxStoreId);
      request.setUseSandbox(1);
      request.setUserName("顺丰同城");
      request.setUserPhone("13800000138");
      request.setUserAddress("北京市海淀区学清嘉创大厦A座15层");
      request.setUserLat(40.01496);
      request.setUserLng(116.353093);
      WxMaPreAddOrderRequest.Cargo cargo = new WxMaPreAddOrderRequest.Cargo();
      cargo.setCargoName("蛋糕");
      cargo.setCargoType(13);
      cargo.setCargoNum(1);
      cargo.setCargoPrice(10000);
      cargo.setCargoWeight(1000);
      request.setCargo(cargo);
      WxMaPreAddOrderResponse response = wxService.getIntracityService().preAddOrder(request);
      logger.debug("查询运费返回 {}， 预估运费{}元", response, response.getEstFee() / 100.0);
    }
    String wxOrderId = null;
    {
      TestConfig config = (TestConfig) this.wxService.getWxMaConfig();
      WxMaAddOrderRequest request = new WxMaAddOrderRequest();
      request.setWxStoreId(wxStoreId);
      request.setStoreOrderId("store-order-" + System.currentTimeMillis());
      request.setOrderSeq("0001");
      request.setUserOpenid(config.getOpenid());
      request.setUseSandbox(1);
      request.setUserName("顺丰同城");
      request.setUserPhone("13800000138");
      request.setUserAddress("北京市海淀区学清嘉创大厦A座15层");
      request.setUserLat(40.01496);
      request.setUserLng(116.353093);
      request.setOrderDetailPath("/pages/user-center/order/detail/detail?id=xxx");
      WxMaAddOrderRequest.Cargo cargo = new WxMaAddOrderRequest.Cargo();
      cargo.setCargoName("蛋糕");
      cargo.setCargoType(13);
      cargo.setCargoNum(1);
      cargo.setCargoPrice(10000);
      cargo.setCargoWeight(1000);
      WxMaAddOrderRequest.ItemDetail detail = new WxMaAddOrderRequest.ItemDetail();
      detail.setItemName("蛋糕A");
      detail.setItemPicUrl("https://www.somehost.com/aaa.jpg");
      detail.setCount(1);
      List<WxMaAddOrderRequest.ItemDetail> itemList = new ArrayList<>();
      itemList.add(detail);
      cargo.setItemList(itemList);
      request.setCargo(cargo);
      WxMaAddOrderResponse response = wxService.getIntracityService().addOrder(request);
      wxOrderId = response.getWxOrderId();
      logger.debug("创建订单返回 {}， wxOrderId:{}", response, wxOrderId);
    }
    WxMaOrder order = wxService.getIntracityService().queryOrderByWxOrderId(wxOrderId);
    logger.debug("查询订单返回 {}， storeOrderId:{} ", order, order.getStoreOrderId());
    WxMaOrder order2 =
        wxService
            .getIntracityService()
            .queryOrderByStoreOrderId(wxStoreId, order.getStoreOrderId());
    logger.debug("查询订单返回 {}，  ", order);
    assertEquals(order2.getWxOrderId(), wxOrderId);

    WxMaCancelOrderResponse cancelOrderResp =
        wxService.getIntracityService().cancelOrderByWxOrderId(wxOrderId, 1, "不再需要");
    logger.debug("取消订单返回 {}， 扣费：{} ", cancelOrderResp, cancelOrderResp.getDeductfee());

    try {
      wxService
          .getIntracityService()
          .cancelOrderByStoreOrderId(wxStoreId, order.getStoreOrderId(), 1, "不再需要");
      fail("重复取消未抛异常，疑似第一次取消未成功");
    } catch (WxErrorException wxErrorException) {
      // 订单已经被取消了，重复取消会报错，这里才正常
    }
  }
}
