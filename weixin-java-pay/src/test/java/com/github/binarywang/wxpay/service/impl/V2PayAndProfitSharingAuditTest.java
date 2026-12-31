package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.profitsharing.request.ProfitSharingMerchantRatioQueryRequest;
import com.github.binarywang.wxpay.bean.profitsharing.request.ProfitSharingOrderAmountQueryRequest;
import com.github.binarywang.wxpay.bean.profitsharing.request.ProfitSharingQueryRequest;
import com.github.binarywang.wxpay.bean.profitsharing.request.ProfitSharingReceiverRequest;
import com.github.binarywang.wxpay.bean.profitsharing.request.ProfitSharingRequest;
import com.github.binarywang.wxpay.bean.profitsharing.request.ProfitSharingReturnQueryRequest;
import com.github.binarywang.wxpay.bean.profitsharing.request.ProfitSharingReturnRequest;
import com.github.binarywang.wxpay.bean.profitsharing.request.ProfitSharingUnfreezeRequest;
import com.github.binarywang.wxpay.bean.profitsharing.result.ProfitSharingOrderAmountQueryResult;
import com.github.binarywang.wxpay.bean.profitsharing.result.ProfitSharingQueryResult;
import com.github.binarywang.wxpay.bean.profitsharing.result.ProfitSharingReceiverResult;
import com.github.binarywang.wxpay.bean.profitsharing.result.ProfitSharingResult;
import com.github.binarywang.wxpay.bean.profitsharing.result.ProfitSharingReturnResult;
import com.github.binarywang.wxpay.bean.request.WxPayAuthcode2OpenidRequest;
import com.github.binarywang.wxpay.bean.request.WxPayDownloadBillRequest;
import com.github.binarywang.wxpay.bean.request.WxPayDownloadFundFlowRequest;
import com.github.binarywang.wxpay.bean.request.WxPayMicropayRequest;
import com.github.binarywang.wxpay.bean.request.WxPayOrderCloseRequest;
import com.github.binarywang.wxpay.bean.request.WxPayOrderQueryRequest;
import com.github.binarywang.wxpay.bean.request.WxPayOrderReverseRequest;
import com.github.binarywang.wxpay.bean.request.WxPayRefundQueryRequest;
import com.github.binarywang.wxpay.bean.request.WxPayRefundRequest;
import com.github.binarywang.wxpay.bean.request.WxPayReportRequest;
import com.github.binarywang.wxpay.bean.request.WxPayShorturlRequest;
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderRequest;
import com.github.binarywang.wxpay.bean.result.WxPayAuthcode2OpenidResult;
import com.github.binarywang.wxpay.bean.result.WxPayBillResult;
import com.github.binarywang.wxpay.bean.result.WxPayFundFlowResult;
import com.github.binarywang.wxpay.bean.result.WxPayMicropayResult;
import com.github.binarywang.wxpay.bean.result.WxPayOrderCloseResult;
import com.github.binarywang.wxpay.bean.result.WxPayOrderQueryResult;
import com.github.binarywang.wxpay.bean.result.WxPayOrderReverseResult;
import com.github.binarywang.wxpay.bean.result.WxPayRefundQueryResult;
import com.github.binarywang.wxpay.bean.result.WxPayRefundResult;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderResult;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.constant.WxPayConstants;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.ProfitSharingService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.util.SignUtils;
import com.sun.net.httpserver.HttpServer;
import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.ProtocolVersion;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.message.BasicHttpResponse;
import org.apache.http.protocol.HttpContext;
import org.testng.annotations.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * V2 扩展分账（#53~#61）与 V2 支付产品（#62~#73, #90）离线审计单测.
 */
public class V2PayAndProfitSharingAuditTest {
  private static final String MCH_KEY = "0123456789abcdef0123456789abcdef";

  @Test
  public void shouldHandleV2ProfitSharingAndPaymentApisWithMasking() throws Exception {
    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> reqBodyRef = new AtomicReference<>();
    AtomicReference<String> respBodyRef = new AtomicReference<>();

    WxPayService service = createV2StubService(uriRef, reqBodyRef, respBodyRef);
    ProfitSharingService psService = service.getProfitSharingService();

    // #53~#61 V2 分账全部 9 个接口 + 脱敏 + profitSharingQuery 不篡改原 appid
    String receiverJson = "{\"type\":\"PERSONAL_OPENID\",\"account\":\"secret_v2_ps_openid\",\"name\":\"王五\"}";
    ProfitSharingReceiverRequest addReq = ProfitSharingReceiverRequest.newBuilder().receiver(receiverJson).build();
    assertFalse(addReq.toString().contains("secret_v2_ps_openid"));
    assertFalse(addReq.toString().contains("王五"));
    respBodyRef.set(signedXml(WxPayConstants.SignType.HMAC_SHA256,
      "return_code", "SUCCESS", "result_code", "SUCCESS", "receiver", receiverJson));
    ProfitSharingReceiverResult addRes = psService.addReceiver(addReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/pay/profitsharingaddreceiver");
    assertFalse(addRes.toString().contains("secret_v2_ps_openid"));
    assertFalse(addRes.toString().contains("王五"));

    psService.removeReceiver(addReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/pay/profitsharingremovereceiver");

    String receiversListJson = "[{\"type\":\"PERSONAL_OPENID\",\"account\":\"secret_v2_ps_openid\",\"amount\":10,\"result\":\"SUCCESS\"}]";
    ProfitSharingRequest psReq = ProfitSharingRequest.newBuilder()
      .transactionId("4200000001").outOrderNo("PS_V2_01").receivers(receiversListJson).build();
    assertFalse(psReq.toString().contains("secret_v2_ps_openid"));
    respBodyRef.set(signedXml(WxPayConstants.SignType.HMAC_SHA256,
      "return_code", "SUCCESS", "result_code", "SUCCESS", "order_id", "30001", "receivers", receiversListJson));
    ProfitSharingResult psRes = psService.profitSharing(psReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/secapi/pay/profitsharing");
    assertFalse(psRes.toString().contains("secret_v2_ps_openid"));
    assertFalse(psRes.getReceiverList().get(0).toString().contains("secret_v2_ps_openid"));

    psService.multiProfitSharing(psReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/secapi/pay/multiprofitsharing");

    ProfitSharingUnfreezeRequest finishReq = ProfitSharingUnfreezeRequest.newBuilder()
      .transactionId("4200000001").outOrderNo("PS_V2_FIN").description("完结").build();
    psService.profitSharingFinish(finishReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/secapi/pay/profitsharingfinish");

    ProfitSharingQueryRequest queryReq = ProfitSharingQueryRequest.newBuilder()
      .transactionId("4200000001").outOrderNo("PS_V2_01").build();
    queryReq.setAppid("wx_caller_orig_appid");
    respBodyRef.set(signedXml(WxPayConstants.SignType.HMAC_SHA256,
      "return_code", "SUCCESS", "result_code", "SUCCESS", "status", "FINISHED", "receivers", receiversListJson));
    ProfitSharingQueryResult queryRes = psService.profitSharingQuery(queryReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/pay/profitsharingquery");
    assertEquals(queryReq.getAppid(), "wx_caller_orig_appid");
    assertFalse(queryRes.toString().contains("secret_v2_ps_openid"));
    assertFalse(queryRes.getReceivers().get(0).toString().contains("secret_v2_ps_openid"));

    respBodyRef.set(signedXml(WxPayConstants.SignType.HMAC_SHA256,
      "return_code", "SUCCESS", "result_code", "SUCCESS", "unsplit_amount", "500"));
    ProfitSharingOrderAmountQueryResult amtRes = psService.profitSharingOrderAmountQuery(
      ProfitSharingOrderAmountQueryRequest.newBuilder().transactionId("4200000001").build());
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/pay/profitsharingorderamountquery");
    assertEquals(amtRes.getUnSplitAmount(), Integer.valueOf(500));

    ProfitSharingReturnRequest retReq = ProfitSharingReturnRequest.newBuilder()
      .outOrderNo("PS_V2_01").outReturnNo("RET_V2_01").returnAccountType("MERCHANT_ID")
      .returnAccount("secret_ret_mch_acc").returnAmount(10).description("回退").build();
    assertFalse(retReq.toString().contains("secret_ret_mch_acc"));
    respBodyRef.set(signedXml(WxPayConstants.SignType.HMAC_SHA256,
      "return_code", "SUCCESS", "result_code", "SUCCESS", "return_no", "R001", "return_account", "secret_ret_mch_acc"));
    ProfitSharingReturnResult retRes = psService.profitSharingReturn(retReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/secapi/pay/profitsharingreturn");
    assertFalse(retRes.toString().contains("secret_ret_mch_acc"));

    psService.profitSharingReturnQuery(ProfitSharingReturnQueryRequest.newBuilder()
      .outOrderNo("PS_V2_01").outReturnNo("RET_V2_01").build());
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/pay/profitsharingreturnquery");

    // #62~#73, #90 V2 支付产品 13 项接口 + 脱敏
    WxPayUnifiedOrderRequest unifiedReq = WxPayUnifiedOrderRequest.newBuilder()
      .body("商品").outTradeNo("V2_ORD_01").totalFee(100).spbillCreateIp("10.1.2.3")
      .notifyUrl("https://example.com/cb").tradeType("JSAPI").openid("secret_v2_uni_openid")
      .subOpenid("secret_v2_uni_sub_openid").build();
    assertFalse(unifiedReq.toString().contains("secret_v2_uni_openid"));
    assertFalse(unifiedReq.toString().contains("secret_v2_uni_sub_openid"));
    assertFalse(unifiedReq.toString().contains("10.1.2.3"));
    respBodyRef.set(signedXml(WxPayConstants.SignType.MD5,
      "return_code", "SUCCESS", "result_code", "SUCCESS", "prepay_id", "wx_prepay_1"));
    WxPayUnifiedOrderResult unifiedRes = service.unifiedOrder(unifiedReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/pay/unifiedorder");
    assertEquals(unifiedRes.getPrepayId(), "wx_prepay_1");

    respBodyRef.set(signedXml(WxPayConstants.SignType.MD5,
      "return_code", "SUCCESS", "result_code", "SUCCESS", "trade_state", "SUCCESS",
      "openid", "secret_v2_q_openid", "sub_openid", "secret_v2_q_sub_openid", "bank_type", "ICBC_DEBIT"));
    WxPayOrderQueryResult orderQueryRes = service.queryOrder(WxPayOrderQueryRequest.newBuilder().outTradeNo("V2_ORD_01").build());
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/pay/orderquery");
    assertFalse(orderQueryRes.toString().contains("secret_v2_q_openid"));
    assertFalse(orderQueryRes.toString().contains("secret_v2_q_sub_openid"));
    assertFalse(orderQueryRes.toString().contains("ICBC_DEBIT"));

    respBodyRef.set(signedXml(WxPayConstants.SignType.MD5, "return_code", "SUCCESS", "result_code", "SUCCESS"));
    WxPayOrderCloseResult closeRes = service.closeOrder(WxPayOrderCloseRequest.newBuilder().outTradeNo("V2_ORD_01").build());
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/pay/closeorder");
    assertEquals(closeRes.getResultCode(), "SUCCESS");

    respBodyRef.set(signedXml(WxPayConstants.SignType.MD5, "return_code", "SUCCESS", "result_code", "SUCCESS",
      "short_url", "weixin://wxpay/s/abc"));
    assertEquals(service.shorturl(new WxPayShorturlRequest("https://example.com/long")), "weixin://wxpay/s/abc");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/tools/shorturl");

    WxPayMicropayRequest micropayReq = WxPayMicropayRequest.newBuilder()
      .body("刷卡").outTradeNo("V2_MP_01").totalFee(100).spbillCreateIp("10.1.2.4").authCode("134567890123456789").build();
    assertFalse(micropayReq.toString().contains("134567890123456789"));
    assertFalse(micropayReq.toString().contains("10.1.2.4"));
    respBodyRef.set(signedXml(WxPayConstants.SignType.MD5, "return_code", "SUCCESS", "result_code", "SUCCESS",
      "openid", "secret_mp_openid", "sub_openid", "secret_mp_sub_openid", "bank_type", "CMB_DEBIT"));
    WxPayMicropayResult mpRes = service.micropay(micropayReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/pay/micropay");
    assertNotNull(mpRes);
    assertFalse(mpRes.toString().contains("secret_mp_openid"));
    assertFalse(mpRes.toString().contains("secret_mp_sub_openid"));
    assertFalse(mpRes.toString().contains("CMB_DEBIT"));

    WxPayAuthcode2OpenidRequest authReq = WxPayAuthcode2OpenidRequest.newBuilder().authCode("134567890123456789").build();
    assertFalse(authReq.toString().contains("134567890123456789"));
    respBodyRef.set(signedXml(WxPayConstants.SignType.MD5, "return_code", "SUCCESS", "result_code", "SUCCESS", "openid", "secret_auth_openid"));
    assertEquals(service.authcode2Openid(authReq), "secret_auth_openid");
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/tools/authcodetoopenid");
    WxPayAuthcode2OpenidResult authResObj = new WxPayAuthcode2OpenidResult();
    authResObj.setOpenid("secret_auth_openid");
    assertFalse(authResObj.toString().contains("secret_auth_openid"));

    respBodyRef.set(signedXml(WxPayConstants.SignType.MD5, "return_code", "SUCCESS", "result_code", "SUCCESS", "recall", "N"));
    WxPayOrderReverseResult revRes = service.reverseOrder(WxPayOrderReverseRequest.newBuilder().outTradeNo("V2_MP_01").build());
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/secapi/pay/reverse");
    assertEquals(revRes.getIsRecall(), "N");

    respBodyRef.set(signedXml(WxPayConstants.SignType.MD5, "return_code", "SUCCESS", "result_code", "SUCCESS", "refund_id", "RF_V2_1"));
    WxPayRefundResult rfRes = service.refund(WxPayRefundRequest.newBuilder()
      .outTradeNo("V2_ORD_01").outRefundNo("RF_01").totalFee(100).refundFee(100).build());
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/secapi/pay/refund");
    assertEquals(rfRes.getRefundId(), "RF_V2_1");

    respBodyRef.set(signedXml(WxPayConstants.SignType.MD5, "return_code", "SUCCESS", "result_code", "SUCCESS", "refund_count", "1"));
    WxPayRefundQueryResult rfQRes = service.refundQuery(WxPayRefundQueryRequest.newBuilder().outTradeNo("V2_ORD_01").build());
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/pay/refundquery");
    assertEquals(rfQRes.getRefundCount(), Integer.valueOf(1));

    respBodyRef.set(signedXml(WxPayConstants.SignType.MD5, "return_code", "SUCCESS", "result_code", "SUCCESS"));
    WxPayReportRequest rptReq = new WxPayReportRequest();
    rptReq.setInterfaceUrl("https://api.mch.weixin.qq.com/pay/unifiedorder");
    rptReq.setExecuteTime(100);
    rptReq.setReturnCode("SUCCESS");
    rptReq.setResultCode("SUCCESS");
    rptReq.setUserIp("10.1.2.3");
    service.report(rptReq);
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/payitil/report");

    respBodyRef.set(
      "交易时间,公众账号ID,商户号,特约商户号,设备号,微信订单号,商户订单号,用户标识,交易类型,交易状态,付款银行,货币种类,应结订单金额,代金券金额,微信退款单号,商户退款单号,退款金额,充值券退款金额,退款类型,退款状态,商品名称,商户数据包,手续费,费率\n"
        + "`2026-12-30,`wx_app,`1900,`0,`d1,`4201,`o1,`u1,`JSAPI,`SUCCESS,`CFT,`CNY,`1.00,`0,`0,`0,`0,`0,`ORIGINAL,`SUCCESS,`商品,`att,`0.01,`0.6%\n"
        + "总交易单数,总交易额,总退款金额,总代金券或立减优惠退款金额,手续费总金额\n`1,`1.00,`0.00,`0.00,`0.01");
    WxPayBillResult billRes = service.downloadBill(WxPayDownloadBillRequest.newBuilder().billDate("20261230").billType("ALL").build());
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/pay/downloadbill");
    assertEquals(billRes.getTotalRecord(), "1");

    respBodyRef.set(
      "记账时间,微信支付业务单号,资金流水单号,业务名称,业务类型,收支类型,收支金额,账户结余,资金变更提交申请人,备注,业务凭证号\n"
        + "`2026-12-30,`500001,`190001,`交易,`交易,`收入,`1.00,`1.00,`system,`memo,`V001\n"
        + "资金流水总笔数,收入笔数,收入金额,支出笔数,支出金额\n`1,`1,`1.00,`0,`0.00");
    WxPayFundFlowResult ffRes = service.downloadFundFlow(WxPayDownloadFundFlowRequest.newBuilder()
      .billDate("20261230").accountType("Basic").build());
    assertEquals(uriRef.get(), "https://api.mch.weixin.qq.com/pay/downloadfundflow");
    assertEquals(ffRes.getTotalRecord().trim(), "1");

    // V2 空参拒斥 & 敏感 URL 脱敏保护
    try {
      psService.profitSharing(null);
      fail("profitSharing null 应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }
    try {
      psService.profitSharingMerchantRatioQuery(null);
      fail("profitSharingMerchantRatioQuery null 应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }
    try {
      service.unifiedOrder(null);
      fail("unifiedOrder null 应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }
    try {
      service.authcode2Openid((WxPayAuthcode2OpenidRequest) null);
      fail("authcode2Openid null 应被拒绝");
    } catch (WxPayException expected) {
      assertTrue(expected.getMessage().contains("不能为空"));
    }

    assertTrue(BaseWxPayServiceImpl.isSensitiveV2Url("https://api.mch.weixin.qq.com/tools/authcodetoopenid"));
    assertTrue(BaseWxPayServiceImpl.isSensitiveV2Url("https://api.mch.weixin.qq.com/pay/profitsharingaddreceiver"));
    assertTrue(BaseWxPayServiceImpl.isSensitiveV2Url("https://api.mch.weixin.qq.com/secapi/pay/profitsharing"));
    assertTrue(BaseWxPayServiceImpl.isSensitiveV2Url("https://api.mch.weixin.qq.com/secapi/pay/multiprofitsharing"));
  }

  @Test
  public void shouldMaskThreeArgPostLogsAndApiDataAcrossAllClients() throws Exception {
    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    String secretReq = "<xml><receiver>secret_openid_3arg</receiver></xml>";
    String secretResp = "<xml><return_code>SUCCESS</return_code><secret>resp_secret_3arg</secret></xml>";
    server.createContext("/", exchange -> {
      byte[] bytes = secretResp.getBytes(StandardCharsets.UTF_8);
      exchange.sendResponseHeaders(200, bytes.length);
      try (OutputStream os = exchange.getResponseBody()) {
        os.write(bytes);
      }
    });
    server.start();
    int port = server.getAddress().getPort();
    String baseUrl = "http://127.0.0.1:" + port;
    try {
      for (BaseWxPayServiceImpl client : Arrays.<BaseWxPayServiceImpl>asList(
        new WxPayServiceApacheHttpImpl(),
        new WxPayServiceHttpComponentsImpl(),
        new WxPayServiceJoddHttpImpl())) {
        WxPayConfig config = new WxPayConfig();
        config.setAppId("wx_v2_test_app");
        config.setMchId("1900000109");
        config.setMchKey(MCH_KEY);
        config.setIfSaveApiData(true);
        client.setConfig(config);

        // 先对非敏感路径写入 wxApiData，再调用敏感路径验证会主动清除且不保存
        client.post(baseUrl + "/pay/unifiedorder", "<xml><out_trade_no>OK</out_trade_no></xml>", false);
        assertNotNull(client.getWxApiData());

        String resp = client.post(baseUrl + "/pay/profitsharingaddreceiver", secretReq, false);
        assertEquals(resp, secretResp);
        assertNull(client.getWxApiData(), client.getClass().getSimpleName() + " 敏感 3 参 post 不得保存 wxApiData");
      }
    } finally {
      server.stop(0);
    }

    // 异常分支：端口已关闭，验证 3 端均不保存 wxApiData 且异常信息脱敏不含原始 XML
    for (BaseWxPayServiceImpl client : Arrays.<BaseWxPayServiceImpl>asList(
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl(),
      new WxPayServiceJoddHttpImpl())) {
      WxPayConfig config = new WxPayConfig();
      config.setAppId("wx_v2_test_app");
      config.setMchId("1900000109");
      config.setMchKey(MCH_KEY);
      config.setIfSaveApiData(true);
      client.setConfig(config);

      client.wxApiData.set(new com.github.binarywang.wxpay.bean.WxPayApiData(
        "prev", "prevReq", "prevResp", null));
      try {
        client.post(baseUrl + "/tools/authcodetoopenid", "<xml><auth_code>secret_auth_code_999</auth_code></xml>", false);
        fail("已关闭端口应抛出 WxPayException");
      } catch (WxPayException expected) {
        assertEquals(expected.getMessage(), "微信支付 V2 请求失败");
        assertFalse(expected.getMessage().contains("secret_auth_code_999"));
        assertNull(client.getWxApiData(), client.getClass().getSimpleName() + " 敏感 3 参 post 异常分支不得保留 wxApiData");
      }
    }
  }

  private static String signedXml(String signType, String... kv) {
    Map<String, String> params = new LinkedHashMap<>();
    for (int i = 0; i < kv.length; i += 2) {
      params.put(kv[i], kv[i + 1]);
    }
    String sign = SignUtils.createSign(params, signType, MCH_KEY, null);
    StringBuilder sb = new StringBuilder("<xml>");
    for (Map.Entry<String, String> e : params.entrySet()) {
      sb.append("<").append(e.getKey()).append("><![CDATA[").append(e.getValue()).append("]]></").append(e.getKey()).append(">");
    }
    sb.append("<sign><![CDATA[").append(sign).append("]]></sign></xml>");
    return sb.toString();
  }

  private static WxPayService createV2StubService(AtomicReference<String> uriRef,
                                                  AtomicReference<String> reqBodyRef,
                                                  AtomicReference<String> respBodyRef) {
    WxPayServiceApacheHttpImpl service = new WxPayServiceApacheHttpImpl() {
      @Override
      CloseableHttpClient createHttpClient(boolean useKey) {
        return new CloseableHttpClient() {
          @Override
          protected CloseableHttpResponse doExecute(HttpHost host, HttpRequest request, HttpContext context) throws IOException {
            uriRef.set(request.getRequestLine().getUri());
            if (request instanceof HttpEntityEnclosingRequest) {
              ByteArrayOutputStream baos = new ByteArrayOutputStream();
              ((HttpEntityEnclosingRequest) request).getEntity().writeTo(baos);
              reqBodyRef.set(new String(baos.toByteArray(), StandardCharsets.UTF_8));
            }
            BasicHttpResponse resp = new BasicHttpResponse(new ProtocolVersion("HTTP", 1, 1), 200, "OK");
            resp.setEntity(new StringEntity(respBodyRef.get() == null ? "<xml/>" : respBodyRef.get(),
              ContentType.create("application/xml", StandardCharsets.UTF_8)));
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
        };
      }
    };
    WxPayConfig config = new WxPayConfig();
    config.setAppId("wx_v2_test_app");
    config.setMchId("1900000109");
    config.setMchKey(MCH_KEY);
    config.setIfSaveApiData(false);
    service.setConfig(config);
    return service;
  }

  private static class CloseableResponse extends BasicHttpResponse implements CloseableHttpResponse {
    CloseableResponse(BasicHttpResponse delegate) {
      super(delegate.getStatusLine());
      setEntity(delegate.getEntity());
    }

    @Override
    public void close() {
    }
  }
}
