package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.request.CombineCloseRequest;
import com.github.binarywang.wxpay.bean.request.CombineTransactionsRequest;
import com.github.binarywang.wxpay.bean.request.WxPayApplyFundFlowBillV3Request;
import com.github.binarywang.wxpay.bean.request.WxPayApplyTradeBillV3Request;
import com.github.binarywang.wxpay.bean.request.WxPayOrderCloseV3Request;
import com.github.binarywang.wxpay.bean.request.WxPayOrderQueryV3Request;
import com.github.binarywang.wxpay.bean.request.WxPayPartnerOrderCloseV3Request;
import com.github.binarywang.wxpay.bean.request.WxPayPartnerOrderQueryV3Request;
import com.github.binarywang.wxpay.bean.request.WxPayPartnerUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayApplyBillV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayOrderQueryV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayPartnerOrderQueryV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayRefundQueryV3Result;
import com.github.binarywang.wxpay.bean.result.WxPayRefundV3Result;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.ProtocolVersion;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.message.BasicHttpResponse;
import org.apache.http.protocol.HttpContext;
import org.testng.annotations.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 微信支付 V3 核心直连/服务商下单、查单、退款、账单契约与脱敏单元测试.
 */
public class WxPayCoreV3AuditTest {
  private static final Gson GSON = new GsonBuilder().create();

  @Test
  public void shouldMaskSensitiveFieldsInCoreOrderAndRefundBeans() {
    WxPayUnifiedOrderV3Request.Identity identity = new WxPayUnifiedOrderV3Request.Identity();
    identity.setType("IDCARD");
    identity.setNumber("43102119910910512X");
    identity.setName("张三");
    WxPayUnifiedOrderV3Request.Payer payer = new WxPayUnifiedOrderV3Request.Payer();
    payer.setOpenid("secret_direct_openid");
    payer.setIdentity(identity);
    WxPayUnifiedOrderV3Request directReq = new WxPayUnifiedOrderV3Request();
    directReq.setAppid("wx123").setMchid("1900000109").setPayer(payer);

    assertFalse(directReq.toString().contains("secret_direct_openid"));
    assertFalse(directReq.toString().contains("43102119910910512X"));
    assertFalse(directReq.toString().contains("张三"));
    assertFalse(payer.toString().contains("secret_direct_openid"));
    assertFalse(identity.toString().contains("43102119910910512X"));
    assertFalse(identity.toString().contains("张三"));

    WxPayPartnerUnifiedOrderV3Request.Payer partnerPayer = new WxPayPartnerUnifiedOrderV3Request.Payer();
    partnerPayer.setSpOpenid("secret_sp_openid");
    partnerPayer.setSubOpenid("secret_sub_openid");
    WxPayPartnerUnifiedOrderV3Request partnerReq = new WxPayPartnerUnifiedOrderV3Request();
    partnerReq.setSpMchId("1900000109").setPayer(partnerPayer);

    assertFalse(partnerReq.toString().contains("secret_sp_openid"));
    assertFalse(partnerReq.toString().contains("secret_sub_openid"));
    assertFalse(partnerPayer.toString().contains("secret_sp_openid"));

    CombineTransactionsRequest.CombinePayerInfo combinePayer = new CombineTransactionsRequest.CombinePayerInfo();
    combinePayer.setOpenid("secret_combine_openid");
    combinePayer.setSubOpenid("secret_combine_sub_openid");
    CombineTransactionsRequest combineReq = new CombineTransactionsRequest();
    combineReq.setCombinePayerInfo(combinePayer);

    assertFalse(combineReq.toString().contains("secret_combine_openid"));
    assertFalse(combineReq.toString().contains("secret_combine_sub_openid"));

    WxPayOrderQueryV3Result directQuery = GSON.fromJson(
      "{\"appid\":\"wx1\",\"mchid\":\"m1\",\"bank_type\":\"ICBC_DEBIT\",\"payer\":{\"openid\":\"secret_q_openid\"}}",
      WxPayOrderQueryV3Result.class);
    assertEquals(directQuery.getBankType(), "ICBC_DEBIT");
    assertEquals(directQuery.getPayer().getOpenid(), "secret_q_openid");
    assertFalse(directQuery.toString().contains("secret_q_openid"));
    assertFalse(directQuery.toString().contains("ICBC_DEBIT"));

    WxPayPartnerOrderQueryV3Result partnerQuery = GSON.fromJson(
      "{\"sp_mchid\":\"m1\",\"bank_type\":\"CMB_CREDIT\",\"payer\":{\"sp_openid\":\"secret_pq_sp\",\"sub_openid\":\"secret_pq_sub\"}}",
      WxPayPartnerOrderQueryV3Result.class);
    assertFalse(partnerQuery.toString().contains("secret_pq_sp"));
    assertFalse(partnerQuery.toString().contains("secret_pq_sub"));
    assertFalse(partnerQuery.toString().contains("CMB_CREDIT"));

    WxPayRefundV3Result refundRes = GSON.fromJson(
      "{\"refund_id\":\"r1\",\"funds_account\":\"ECNY_BASIC\",\"user_received_account\":\"招商银行信用卡0403\"}",
      WxPayRefundV3Result.class);
    assertEquals(refundRes.getFundsAccount(), "ECNY_BASIC");
    assertEquals(refundRes.getUserReceivedAccount(), "招商银行信用卡0403");
    assertFalse(refundRes.toString().contains("招商银行信用卡0403"));

    WxPayRefundQueryV3Result refundQueryRes = GSON.fromJson(
      "{\"refund_id\":\"r2\",\"funds_account\":\"ECNY_BASIC\",\"user_received_account\":\"工商银行借记卡9999\"}",
      WxPayRefundQueryV3Result.class);
    assertEquals(refundQueryRes.getFundsAccount(), "ECNY_BASIC");
    assertFalse(refundQueryRes.toString().contains("工商银行借记卡9999"));
  }

  @Test
  public void shouldHandleOptionalBillParamsAndOrderQueryRouting() throws Exception {
    for (WxPayService service : new WxPayService[]{new WxPayServiceApacheHttpImpl(), new WxPayServiceHttpComponentsImpl()}) {
      AtomicReference<String> uriRef = new AtomicReference<>();
      AtomicReference<String> respJsonRef = new AtomicReference<>("{\"hash_type\":\"SHA1\",\"hash_value\":\"abc\",\"download_url\":\"https://api.mch.weixin.qq.com/v3/billdownload/file?token=1\"}");

      WxPayConfig config = new WxPayConfig();
      config.setMchId("1900000109");
      config.setSubMchId("1900000110");
      config.setApiV3HttpClient(new CloseableHttpClient() {
        @Override
        protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) {
          uriRef.set(request.getRequestLine().getUri());
          BasicHttpResponse resp = new BasicHttpResponse(new ProtocolVersion("HTTP", 1, 1), 200, "OK");
          resp.setEntity(new StringEntity(respJsonRef.get(), org.apache.http.entity.ContentType.APPLICATION_JSON));
          return new CloseableResponse(resp);
        }

        @Override
        public void close() {
        }

        @Override
        public org.apache.http.params.HttpParams getParams() {
          return null;
        }

        @Override
        public org.apache.http.conn.ClientConnectionManager getConnectionManager() {
          return null;
        }
      });
      service.setConfig(config);

      WxPayApplyTradeBillV3Request tradeReq = new WxPayApplyTradeBillV3Request();
      tradeReq.setBillDate("2025-01-10");
      WxPayApplyBillV3Result tradeRes = service.applyTradeBill(tradeReq);
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/bill/tradebill?bill_date=2025-01-10");
      assertFalse(uriRef.get().contains("null"));
      assertEquals(tradeRes.getHashType(), "SHA1");

      WxPayApplyFundFlowBillV3Request fundReq = new WxPayApplyFundFlowBillV3Request();
      fundReq.setBillDate("2025-01-10");
      fundReq.setTarType("GZIP");
      service.applyFundFlowBill(fundReq);
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/bill/fundflowbill?bill_date=2025-01-10&tar_type=GZIP");

      respJsonRef.set("{\"out_trade_no\":\"OUT_1\",\"transaction_id\":\"TX_1\",\"trade_state\":\"SUCCESS\"}");
      WxPayOrderQueryV3Request queryByTx = new WxPayOrderQueryV3Request();
      queryByTx.setOutTradeNo("   ");
      queryByTx.setTransactionId("TX_1");
      service.queryOrderV3(queryByTx);
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/pay/transactions/id/TX_1?mchid=1900000109");

      WxPayPartnerOrderQueryV3Request partnerQueryByTx = new WxPayPartnerOrderQueryV3Request();
      partnerQueryByTx.setOutTradeNo("");
      partnerQueryByTx.setTransactionId("TX_2");
      service.queryPartnerOrderV3(partnerQueryByTx);
      assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/v3/pay/partner/transactions/id/TX_2?sp_mchid=1900000109&sub_mchid=1900000110");

      try {
        service.queryOrderV3(new WxPayOrderQueryV3Request());
        fail("缺失订单号时应抛出 WxPayException");
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("订单号"));
      }
    }
  }

  @Test
  public void shouldEnforceP2PathTraversalSceneInfoMaskingAndSensitiveUrlFlags() throws Exception {
    // P2-2: 3 处 SceneInfo (及废弃包同名类) toString 不输出 payerClientIp / deviceId
    WxPayUnifiedOrderV3Request.SceneInfo directScene = new WxPayUnifiedOrderV3Request.SceneInfo();
    directScene.setPayerClientIp("10.20.30.40");
    directScene.setDeviceId("DEV_DIRECT_999");
    assertFalse(directScene.toString().contains("10.20.30.40"));
    assertFalse(directScene.toString().contains("DEV_DIRECT_999"));

    WxPayPartnerUnifiedOrderV3Request.SceneInfo partnerScene = new WxPayPartnerUnifiedOrderV3Request.SceneInfo();
    partnerScene.setPayerClientIp("10.20.30.41");
    partnerScene.setDeviceId("DEV_PARTNER_999");
    assertFalse(partnerScene.toString().contains("10.20.30.41"));
    assertFalse(partnerScene.toString().contains("DEV_PARTNER_999"));

    CombineTransactionsRequest.SceneInfo combineScene = new CombineTransactionsRequest.SceneInfo();
    combineScene.setPayerClientIp("10.20.30.42");
    combineScene.setDeviceId("DEV_COMBINE_999");
    assertFalse(combineScene.toString().contains("10.20.30.42"));
    assertFalse(combineScene.toString().contains("DEV_COMBINE_999"));

    com.github.binarywang.wxpay.bean.ecommerce.CombineTransactionsRequest.SceneInfo legacyCombineScene =
      new com.github.binarywang.wxpay.bean.ecommerce.CombineTransactionsRequest.SceneInfo();
    legacyCombineScene.setPayerClientIp("10.20.30.43");
    legacyCombineScene.setDeviceId("DEV_LEGACY_999");
    assertFalse(legacyCombineScene.toString().contains("10.20.30.43"));
    assertFalse(legacyCombineScene.toString().contains("DEV_LEGACY_999"));

    com.github.binarywang.wxpay.bean.ecommerce.CombineTransactionsRequest.CombinePayerInfo legacyCombinePayer =
      new com.github.binarywang.wxpay.bean.ecommerce.CombineTransactionsRequest.CombinePayerInfo();
    legacyCombinePayer.setOpenid("secret_legacy_combine_openid");
    assertFalse(legacyCombinePayer.toString().contains("secret_legacy_combine_openid"));

    com.github.binarywang.wxpay.bean.ecommerce.CombineTransactionsRequest legacyCombineReq =
      new com.github.binarywang.wxpay.bean.ecommerce.CombineTransactionsRequest();
    legacyCombineReq.setCombineOutTradeNo("COMB_LEGACY_001");
    legacyCombineReq.setSceneInfo(legacyCombineScene);
    legacyCombineReq.setCombinePayerInfo(legacyCombinePayer);
    String legacyReqStr = legacyCombineReq.toString();
    assertFalse(legacyReqStr.contains("secret_legacy_combine_openid"));
    assertFalse(legacyReqStr.contains("10.20.30.43"));
    assertFalse(legacyReqStr.contains("DEV_LEGACY_999"));
    assertTrue(legacyReqStr.contains("COMB_LEGACY_001"));

    // P2-1: queryOrderV3 / queryPartnerOrderV3 / queryCombine 拒绝 "." / ".." / "/"
    WxPayService service = new WxPayServiceApacheHttpImpl();
    WxPayConfig config = new WxPayConfig();
    config.setMchId("1900000109");
    config.setSubMchId("1900000110");
    service.setConfig(config);

    for (String bad : new String[]{".", "..", "a/b"}) {
      try {
        service.queryOrderV3(null, bad);
        fail("queryOrderV3 outTradeNo 非法路径应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("非法路径"));
      }
      try {
        service.queryOrderV3(bad, null);
        fail("queryOrderV3 transactionId 非法路径应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("非法路径"));
      }
      try {
        service.queryPartnerOrderV3(null, bad);
        fail("queryPartnerOrderV3 outTradeNo 非法路径应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("非法路径"));
      }
      try {
        service.queryPartnerOrderV3(bad, null);
        fail("queryPartnerOrderV3 transactionId 非法路径应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("非法路径"));
      }
      try {
        service.queryCombine(bad);
        fail("queryCombine 非法路径应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("非法路径"));
      }
      try {
        WxPayOrderCloseV3Request closeReq = new WxPayOrderCloseV3Request();
        closeReq.setOutTradeNo(bad);
        service.closeOrderV3(closeReq);
        fail("closeOrderV3 非法路径应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("非法路径"));
      }
      try {
        WxPayPartnerOrderCloseV3Request closePartnerReq = new WxPayPartnerOrderCloseV3Request();
        closePartnerReq.setOutTradeNo(bad);
        service.closePartnerOrderV3(closePartnerReq);
        fail("closePartnerOrderV3 非法路径应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("非法路径"));
      }
      try {
        CombineCloseRequest closeCombineReq = new CombineCloseRequest();
        closeCombineReq.setCombineOutTradeNo(bad);
        service.closeCombine(closeCombineReq);
        fail("closeCombine 非法路径应被拒绝: " + bad);
      } catch (WxPayException expected) {
        assertTrue(expected.getMessage().contains("非法路径"));
      }
    }

    try {
      service.closeOrderV3((WxPayOrderCloseV3Request) null);
      fail("closeOrderV3 null 请求应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }
    try {
      service.closePartnerOrderV3((WxPayPartnerOrderCloseV3Request) null);
      fail("closePartnerOrderV3 null 请求应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }
    try {
      service.closeCombine(null);
      fail("closeCombine null 请求应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }

    // P2-4: V2 企业微信红包/付款与 V3 电商分账 URL 纳入敏感日志脱敏
    assertTrue(BaseWxPayServiceImpl.isSensitiveV2Url("https://api.mch.weixin.qq.com/mmpaymkttransfers/sendworkwxredpack"));
    assertTrue(BaseWxPayServiceImpl.isSensitiveV2Url("https://api.mch.weixin.qq.com/mmpaymkttransfers/promotion/paywwsptrans2pocket"));

    java.lang.reflect.Method isSensitiveV3Url = AbstractWxPayApacheHttpServiceImpl.class
      .getDeclaredMethod("isSensitiveV3Url", String.class);
    isSensitiveV3Url.setAccessible(true);
    assertTrue((Boolean) isSensitiveV3Url.invoke(null, "https://api.mch.weixin.qq.com/v3/ecommerce/profitsharing/orders"));
    java.lang.reflect.Method logUrl = AbstractWxPayApacheHttpServiceImpl.class
      .getDeclaredMethod("logUrl", String.class);
    logUrl.setAccessible(true);
    assertEquals(logUrl.invoke(null, "https://api.mch.weixin.qq.com/v3/ecommerce/profitsharing/receivers/add"), "[ecommerce-profitsharing]");
  }

  private static class CloseableResponse extends org.apache.http.message.BasicHttpResponse implements CloseableHttpResponse {
    CloseableResponse(BasicHttpResponse delegate) {
      super(delegate.getStatusLine());
      setEntity(delegate.getEntity());
    }

    @Override
    public void close() {
    }
  }
}
