package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaXPayService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.xpay.*;
import cn.binarywang.wx.miniapp.config.impl.WxMaDefaultConfigImpl;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

/**
 * 小程序虚拟支付（#1~#29）离线审计单测.
 */
public class WxMaXPayBatch2AuditTest {

  private static WxMaXPaySigParams sigParams() {
    return WxMaXPaySigParams.builder()
      .appKey("secret_app_key_001")
      .sessionKey("secret_session_key_002")
      .build();
  }

  @Test
  public void shouldHandleAll29VirtualPaymentApisSafely() throws Exception {
    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> bodyRef = new AtomicReference<>();
    AtomicReference<String> respRef = new AtomicReference<>("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxMaServiceHttpClientImpl maService = new WxMaServiceHttpClientImpl() {
      @Override
      public String post(String url, String postData) throws WxErrorException {
        uriRef.set(url);
        bodyRef.set(postData);
        if (postData != null && postData.contains("trigger_sanitize")) {
          throw new WxErrorException(
            "请求异常 access_token=tok_secret_1&pay_sig=sig_secret_2&signature=usr_sig_3&openid=secret_op_1");
        }
        return respRef.get();
      }
    };
    WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
    config.setAppid("wx_test_app");
    maService.setWxMaConfig(config);

    WxMaXPayService xpay = maService.getWxMaXPayService();
    WxMaXPaySigParams sig = sigParams();

    // 验证签名参数与请求/响应 Bean 脱敏
    assertFalse(sig.toString().contains("secret_app_key_001"));
    assertFalse(sig.toString().contains("secret_session_key_002"));

    // #1 绑定广告金充值账户
    WxMaXPayBindTransferAccountRequest bindReq = WxMaXPayBindTransferAccountRequest.builder()
      .transferAccountUid(987654321L).transferAccountOrgName("测试保密主体有限公司").env(0).build();
    assertFalse(bindReq.toString().contains("987654321"));
    assertFalse(bindReq.toString().contains("测试保密主体有限公司"));
    xpay.bindTransferAccount(bindReq, sig);
    assertTrue(uriRef.get().contains("/xpay/bind_transfer_accout?pay_sig="));

    // #2 代币支付退款
    WxMaXPayCancelCurrencyPayRequest cancelReq = WxMaXPayCancelCurrencyPayRequest.builder()
      .openid("secret_xpay_openid_1").env(0).userIp("10.1.1.2").orderId("RF_1").payOrderId("ORD_1").amount(100L).build();
    assertFalse(cancelReq.toString().contains("secret_xpay_openid_1"));
    assertFalse(cancelReq.toString().contains("10.1.1.2"));
    xpay.cancelCurrencyPay(cancelReq, sig);
    assertTrue(uriRef.get().contains("/xpay/cancel_currency_pay?pay_sig="));
    assertTrue(uriRef.get().contains("&signature="));

    // #3 完成投诉处理 & #26 回复用户
    xpay.completeComplaint(WxMaXPayCompleteComplaintRequest.builder().env(0).complaintId("CMP_1").build(), sig);
    assertTrue(uriRef.get().contains("/xpay/complete_complaint?pay_sig="));
    xpay.responseComplaint(WxMaXPayResponseComplaintRequest.builder().env(0).complaintId("CMP_1").responseContent("已处理").build(), sig);
    assertTrue(uriRef.get().contains("/xpay/response_complaint?pay_sig="));

    // #4 充值广告金 & #15 #17 #20 #21
    WxMaXPayCreateFundsBillRequest fundsReq = WxMaXPayCreateFundsBillRequest.builder()
      .transferAmount(1000).transferAccountUid(888999L).transferAccountName("保密代理账户")
      .transferAccountAgencyId(666777).requestId("REQ_1").env(0).build();
    assertFalse(fundsReq.toString().contains("888999"));
    assertFalse(fundsReq.toString().contains("保密代理账户"));
    assertFalse(fundsReq.toString().contains("666777"));
    xpay.createFundsBill(fundsReq, sig);
    assertTrue(uriRef.get().contains("/xpay/create_funds_bill?pay_sig="));

    xpay.queryAdverFunds(WxMaXPayQueryAdverFundsRequest.builder().page(1).pageSize(10).env(0).build(), sig);
    assertTrue(uriRef.get().contains("/xpay/query_adver_funds?pay_sig="));

    respRef.set("{\"errcode\":0,\"bill_list\":[{\"bill_id\":\"B1\",\"transfer_account_name\":\"保密账户名\",\"transfer_account_uid\":777888}]}");
    WxMaXPayQueryFundsBillResponse fundsBillRes = xpay.queryFundsBill(
      WxMaXPayQueryFundsBillRequest.builder().page(1).pageSize(10).env(0).build(), sig);
    assertTrue(uriRef.get().contains("/xpay/query_funds_bill?pay_sig="));
    assertFalse(fundsBillRes.toString().contains("保密账户名"));
    assertFalse(fundsBillRes.getBillList().get(0).toString().contains("777888"));

    respRef.set("{\"errcode\":0,\"bill_list\":[{\"bill_id\":\"R1\",\"recover_account_name\":\"保密回收主体\"}]}");
    WxMaXPayQueryRecoverBillResponse recoverRes = xpay.queryRecoverBill(
      WxMaXPayQueryRecoverBillRequest.builder().page(1).pageSize(10).env(0).build(), sig);
    assertTrue(uriRef.get().contains("/xpay/query_recover_bill?pay_sig="));
    assertFalse(recoverRes.toString().contains("保密回收主体"));
    assertFalse(recoverRes.getBillList().get(0).toString().contains("保密回收主体"));

    respRef.set("{\"errcode\":0,\"acct_list\":[{\"transfer_account_name\":\"保密户名\",\"transfer_account_uid\":12345,\"transfer_account_agency_name\":\"代理商秘名\"}]}");
    WxMaXPayQueryTransferAccountResponse acctRes = xpay.queryTransferAccount(
      WxMaXPayQueryTransferAccountRequest.builder().env(0).build(), sig);
    assertTrue(uriRef.get().contains("/xpay/query_transfer_account?pay_sig="));
    assertFalse(acctRes.toString().contains("保密户名"));
    assertFalse(acctRes.getAcctList().get(0).toString().contains("代理商秘名"));

    // #5 #16 #24 提现与商家余额
    respRef.set("{\"errcode\":0,\"errmsg\":\"ok\"}");
    xpay.createWithdrawOrder(WxMaXPayCreateWithdrawOrderRequest.builder().withdrawNo("W1").withdrawAmount("100").env(0).build(), sig);
    assertTrue(uriRef.get().contains("/xpay/create_withdraw_order?pay_sig="));
    xpay.queryWithdrawOrder(WxMaXPayQueryWithdrawOrderRequest.builder().withdrawNo("W1").env(0).build(), sig);
    assertTrue(uriRef.get().contains("/xpay/query_withdraw_order?pay_sig="));
    xpay.queryBizBalance(WxMaXPayQueryBizBalanceRequest.builder().env(0).build(), sig);
    assertTrue(uriRef.get().contains("/xpay/query_biz_balance?pay_sig="));

    // #6 #13 #14 #18 #23 #25 代币与订单核心链路
    WxMaXPayCurrencyPayRequest payReq = WxMaXPayCurrencyPayRequest.builder()
      .openid("secret_pay_openid").userIp("10.2.2.3").env(0).amount(50L).orderId("O1").build();
    assertFalse(payReq.toString().contains("secret_pay_openid"));
    assertFalse(payReq.toString().contains("10.2.2.3"));
    xpay.currencyPay(payReq, sig);
    assertTrue(uriRef.get().contains("/xpay/currency_pay?pay_sig="));

    assertTrue(xpay.notifyProvideGoods(WxMaXPayNotifyProvideGoodsRequest.builder().orderId("O1").env(0).build(), sig));
    assertTrue(uriRef.get().contains("/xpay/notify_provide_goods?pay_sig="));

    WxMaXPayPresentCurrencyRequest presReq = WxMaXPayPresentCurrencyRequest.builder()
      .openid("secret_pres_openid").orderId("P1").amount(10L).env(0).build();
    assertFalse(presReq.toString().contains("secret_pres_openid"));
    xpay.presentCurrency(presReq, sig);
    assertTrue(uriRef.get().contains("/xpay/present_currency?pay_sig="));

    WxMaXPayQueryOrderRequest qoReq = WxMaXPayQueryOrderRequest.builder().openid("secret_qo_openid").orderId("O1").env(0).build();
    assertFalse(qoReq.toString().contains("secret_qo_openid"));
    respRef.set("{\"errcode\":0,\"order\":{\"order_id\":\"O1\",\"token\":\"secret_order_token_88\"}}");
    WxMaXPayQueryOrderResponse qoRes = xpay.queryOrder(qoReq, sig);
    assertTrue(uriRef.get().contains("/xpay/query_order?pay_sig="));
    assertFalse(qoRes.getOrder().toString().contains("secret_order_token_88"));

    WxMaXPayQueryUserBalanceRequest ubReq = WxMaXPayQueryUserBalanceRequest.builder()
      .openid("secret_ub_openid").userIp("10.3.3.4").env(0).build();
    assertFalse(ubReq.toString().contains("secret_ub_openid"));
    assertFalse(ubReq.toString().contains("10.3.3.4"));
    respRef.set("{\"errcode\":0,\"balance\":100}");
    xpay.queryUserBalance(ubReq, sig);
    assertTrue(uriRef.get().contains("/xpay/query_user_balance?pay_sig="));

    WxMaXPayRefundOrderRequest rfReq = WxMaXPayRefundOrderRequest.builder()
      .openid("secret_rf_openid").orderId("O1").refundOrderId("R1").refundFee(10L).leftFee(40L).env(0).build();
    assertFalse(rfReq.toString().contains("secret_rf_openid"));
    xpay.refundOrder(rfReq, sig);
    assertTrue(uriRef.get().contains("/xpay/refund_order?pay_sig="));

    // #7 #8 #12 #29 账单与媒体上传 + 脱敏与构造器/序列化兼容
    respRef.set("{\"errcode\":0,\"url\":\"https://bill.example/secret_adver_1?sig=abc\"}");
    WxMaXPayDownloadAdverfundsOrderResponse adverDlRes = xpay.downloadAdverfundsOrder(
      WxMaXPayDownloadAdverfundsOrderRequest.builder().fundId("F1").env(0).build(), sig);
    assertTrue(uriRef.get().contains("/xpay/download_adverfunds_order?pay_sig="));
    assertFalse(adverDlRes.toString().contains("secret_adver_1"));
    assertTrue(adverDlRes instanceof Serializable);
    assertNotNull(new WxMaXPayDownloadAdverfundsOrderResponse("https://bill.example/secret"));

    respRef.set("{\"errcode\":0,\"url\":\"https://bill.example/secret_bill_2?sig=xyz\"}");
    WxMaXPayDownloadBillResponse billDlRes = xpay.downloadBill(
      WxMaXPayDownloadBillRequest.builder().beginDs(20261201).endDs(20261230).build(), sig);
    assertTrue(uriRef.get().contains("/xpay/download_bill?pay_sig="));
    assertFalse(billDlRes.toString().contains("secret_bill_2"));
    assertTrue(billDlRes instanceof Serializable);
    assertNotNull(new WxMaXPayDownloadBillResponse("https://bill.example/secret"));

    WxMaXPayGetUploadFileSignRequest signReq = WxMaXPayGetUploadFileSignRequest.builder()
      .env(0).wxpayUrl("https://wx.example/secret_img_99").complaintId("CMP_SIGN_1").build();
    assertFalse(signReq.toString().contains("secret_img_99"));
    assertTrue(signReq.toString().contains("CMP_SIGN_1"));
    respRef.set("{\"errcode\":0,\"sign\":\"secret_upload_sign_11\",\"cos_url\":\"https://cos.example/secret_cos_22\"}");
    WxMaXPayGetUploadFileSignResponse signRes = xpay.getUploadFileSign(signReq, sig);
    assertTrue(uriRef.get().contains("/xpay/get_upload_file_sign?pay_sig="));
    assertFalse(signRes.toString().contains("secret_upload_sign_11"));
    assertFalse(signRes.toString().contains("secret_cos_22"));
    assertTrue(signRes instanceof Serializable);
    assertNotNull(new WxMaXPayGetUploadFileSignResponse("s", "u"));

    WxMaXPayUploadVpFileRequest vpFileReq = WxMaXPayUploadVpFileRequest.builder()
      .env(0).fileName("a.png").base64Img("SECRET_BASE64_DATA").imgUrl("https://img.example/secret_vp.png").build();
    assertFalse(vpFileReq.toString().contains("SECRET_BASE64_DATA"));
    assertFalse(vpFileReq.toString().contains("secret_vp.png"));
    assertTrue(vpFileReq.toString().contains("a.png"));
    respRef.set("{\"errcode\":0,\"errmsg\":\"ok\"}");
    xpay.uploadVpFile(vpFileReq, sig);
    assertTrue(uriRef.get().contains("/xpay/upload_vp_file?pay_sig="));

    // #9 #10 #11 投诉详情、列表、协商历史 + 脱敏
    respRef.set("{\"errcode\":0,\"complaint\":{\"complaint_id\":\"CMP1\",\"payer_phone\":\"13812345678\",\"payer_openid\":\"secret_cmp_openid\"}}");
    WxMaXPayGetComplaintDetailResponse cmpDetail = xpay.getComplaintDetail(
      WxMaXPayGetComplaintDetailRequest.builder().env(0).complaintId("CMP1").build(), sig);
    assertTrue(uriRef.get().contains("/xpay/get_complaint_detail?pay_sig="));
    assertFalse(cmpDetail.toString().contains("13812345678"));
    assertFalse(cmpDetail.toString().contains("secret_cmp_openid"));
    assertFalse(cmpDetail.getComplaint().toString().contains("13812345678"));
    assertFalse(cmpDetail.getComplaint().toString().contains("secret_cmp_openid"));

    respRef.set("{\"errcode\":0,\"total\":1,\"complaints\":[{\"complaint_id\":\"CMP1\",\"payer_phone\":\"13912345678\",\"payer_openid\":\"secret_cmp_list_openid\"}]}");
    WxMaXPayGetComplaintListResponse cmpList = xpay.getComplaintList(
      WxMaXPayGetComplaintListRequest.builder().env(0).offset(0).limit(10).build(), sig);
    assertTrue(uriRef.get().contains("/xpay/get_complaint_list?pay_sig="));
    assertFalse(cmpList.toString().contains("13912345678"));
    assertFalse(cmpList.getComplaints().get(0).toString().contains("secret_cmp_list_openid"));

    respRef.set("{\"errcode\":0,\"total\":0}");
    xpay.getNegotiationHistory(WxMaXPayGetNegotiationHistoryRequest.builder().env(0).complaintId("CMP1").build(), sig);
    assertTrue(uriRef.get().contains("/xpay/get_negotiation_history?pay_sig="));

    // #19 #22 #27 #28 道具上传与发布
    assertTrue(xpay.startUploadGoods(WxMaXPayStartUploadGoodsRequest.builder().env(0)
      .uploadItem(Collections.singletonList(new WxMaXPayStartUploadGoodsRequest.UploadItem())).build(), sig));
    assertTrue(uriRef.get().contains("/xpay/start_upload_goods?pay_sig="));
    xpay.queryUploadGoods(WxMaXPayQueryUploadGoodsRequest.builder().env(0).build(), sig);
    assertTrue(uriRef.get().contains("/xpay/query_upload_goods?pay_sig="));
    assertTrue(xpay.startPublishGoods(WxMaXPayStartPublishGoodsRequest.builder().env(0)
      .publishItem(Collections.singletonList(new WxMaXPayStartPublishGoodsRequest.PublishItem())).build(), sig));
    assertTrue(uriRef.get().contains("/xpay/start_publish_goods?pay_sig="));
    xpay.queryPublishGoods(WxMaXPayQueryPublishGoodsRequest.builder().env(0).build(), sig);
    assertTrue(uriRef.get().contains("/xpay/query_publish_goods?pay_sig="));

    // null 安全：errcode 缺失时不抛 NPE，入参或 sigParams 为 null 明确拒绝
    respRef.set("{\"errmsg\":\"no errcode\"}");
    WxMaBaseResponse noErrCodeResp = xpay.bindTransferAccount(bindReq, sig);
    assertEquals(noErrCodeResp.getErrmsg(), "no errcode");

    expectThrows(WxErrorException.class, () -> xpay.queryUserBalance(null, sig));
    expectThrows(WxErrorException.class, () -> xpay.queryUserBalance(ubReq, null));
    expectThrows(WxErrorException.class, () -> xpay.queryPunishmentReasons(null));

    // 异常脱敏与 BaseWxMaServiceImpl.isSensitiveRequest 全覆盖
    WxMaXPayQueryOrderRequest errReq = WxMaXPayQueryOrderRequest.builder().openid("trigger_sanitize").env(0).build();
    WxErrorException sanitized = expectThrows(WxErrorException.class, () -> xpay.queryOrder(errReq, sig));
    assertFalse(sanitized.getMessage().contains("tok_secret_1"));
    assertFalse(sanitized.getMessage().contains("sig_secret_2"));
    assertFalse(sanitized.getMessage().contains("usr_sig_3"));

    assertTrue(maService.isSensitiveRequest("https://api.weixin.qq.com/xpay/query_user_balance?pay_sig=a&signature=b"));
    assertTrue(maService.isSensitiveRequest("https://api.weixin.qq.com/xpay/currency_pay?pay_sig=a&signature=b"));
    assertTrue(maService.isSensitiveRequest("https://api.weixin.qq.com/xpay/get_complaint_detail?pay_sig=a"));
    assertTrue(maService.isSensitiveRequest("https://api.weixin.qq.com/xpay/bind_transfer_accout?pay_sig=a"));

    // Serializable 往返检查（含嵌套内部类）
    assertTrue(cmpDetail instanceof Serializable);
    assertTrue(cmpDetail.getComplaint() instanceof Serializable);
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
      oos.writeObject(cmpDetail);
    }
    try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
      WxMaXPayGetComplaintDetailResponse decoded = (WxMaXPayGetComplaintDetailResponse) ois.readObject();
      assertNotNull(decoded);
      assertEquals(decoded.getComplaint().getComplaintId(), "CMP1");
    }
  }
}
