package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.ecommerce.*;
import com.github.binarywang.wxpay.bean.ecommerce.enums.SpAccountTypeEnum;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.bean.request.CombineTransactionsRequest;
import com.github.binarywang.wxpay.bean.request.WxPayPartnerOrderQueryV3Request;
import com.github.binarywang.wxpay.bean.result.CombineTransactionsResult;
import com.github.binarywang.wxpay.bean.result.WxPayPartnerOrderQueryV3Result;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.testbase.ApiTestModule;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.test.MockWeixinServer;
import me.chanjar.weixin.common.util.RandomUtils;
import org.testng.annotations.Guice;
import org.testng.annotations.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

@Slf4j
@Test
@Guice(modules = ApiTestModule.class)
public class EcommerceServiceImplTest {

  @Inject
  private WxPayService wxPayService;

  @Test
  public void testNotifySign() {
    //通知报文主体
    String notifyData = MockWeixinServer.isLiveMode() ? "" : "{\"id\":\"EV-MOCK-0001\"}";
    //请求头  Wechatpay-Timestamp
    String timeStamp = MockWeixinServer.isLiveMode() ? "" : String.valueOf(System.currentTimeMillis() / 1000L);
    //请求头  Wechatpay-Nonce
    String nonce = MockWeixinServer.isLiveMode() ? "" : "mocknonce123";
    //请求头  Wechatpay-Serial
    String serialNo = MockWeixinServer.isLiveMode() ? "" : ApiTestModule.getPlatformCertSerial();
    //请求头  Wechatpay-Signature
    String signed = MockWeixinServer.isLiveMode() ? "" : ApiTestModule.signV3Message(timeStamp + "\n" + nonce + "\n" + notifyData + "\n");

    SignatureHeader header = new SignatureHeader();
    header.setNonce(nonce);
    header.setSerial(serialNo);
    header.setTimeStamp(timeStamp);
    header.setSignature(signed);

    String beforeSign = String.format("%s\n%s\n%s\n",
      header.getTimeStamp(),
      header.getNonce(),
      notifyData);
    boolean signResult = wxPayService.getConfig().getVerifier().verify(header.getSerial(),
      beforeSign.getBytes(StandardCharsets.UTF_8), header.getSignature());
    log.info("签名结果:{} \nheader:{} \ndata:{}", signResult, header, notifyData);
    if (!MockWeixinServer.isLiveMode()) {
      org.testng.Assert.assertTrue(signResult);
    }
  }

  @Test
  public void testCombinePay() throws WxPayException {
    String outTradeNo = RandomUtils.getRandomStr();
    String notifyUrl = "https://api.qq.com/";
    System.out.println("outTradeNo = " + outTradeNo);
    CombineTransactionsRequest request = new CombineTransactionsRequest();
    request.setCombineAppid("");
    request.setCombineMchid("");
    request.setCombineOutTradeNo(outTradeNo);
    request.setNotifyUrl(notifyUrl);

    CombineTransactionsRequest.CombinePayerInfo payerInfo = new CombineTransactionsRequest.CombinePayerInfo();
    payerInfo.setOpenid("");
    request.setCombinePayerInfo(payerInfo);

    //构建金额信息
    CombineTransactionsRequest.Amount requestAmount = new CombineTransactionsRequest.Amount();
    //设置币种信息
    requestAmount.setCurrency("CNY");
    //设置金额
    requestAmount.setTotalAmount(1);

    CombineTransactionsRequest.SubOrders subOrder1 = new CombineTransactionsRequest.SubOrders();
    //设置 子单商户号  mchId 和 combine_mchId 取值一样
    subOrder1.setMchid("");
    String subOrderNo1 = outTradeNo + "1";
    subOrder1.setAttach(subOrderNo1);
    subOrder1.setOutTradeNo(subOrderNo1);
    subOrder1.setDescription("订单1");
    subOrder1.setAmount(requestAmount);

    CombineTransactionsRequest.SubOrders subOrder2 = new CombineTransactionsRequest.SubOrders();
    //设置 子单商户号  mchId 和 combine_mchId 取值一样
    subOrder2.setMchid("");
    String subOrderNo2 = outTradeNo + "2";
    subOrder2.setAttach(subOrderNo2);
    subOrder2.setOutTradeNo(subOrderNo2);
    subOrder2.setSubMchid("");
    subOrder2.setDescription("订单2");
    subOrder2.setAmount(requestAmount);

    request.setSubOrders(Arrays.asList(subOrder1, subOrder2));
    CombineTransactionsResult result = wxPayService.getEcommerceService().combine(TradeTypeEnum.JSAPI, request);

    System.out.println("result = " + result);
  }

  @Test
  public void testQueryPartnerTransactions() throws WxPayException {
    WxPayPartnerOrderQueryV3Request request = new WxPayPartnerOrderQueryV3Request();
    //服务商商户号
    request.setSpMchId("1900000001");
    //二级商户号
    request.setSubMchId("1900000002");
    //商户订单号
    request.setOutTradeNo("mockOrder001");
    WxPayPartnerOrderQueryV3Result result = wxPayService.getEcommerceService().queryPartnerOrder(request);
    System.out.println("result = " + result);
  }

  @Test
  public void testSubNowBalance() throws WxPayException {
    String subMchid = "1900000002";
    wxPayService.getEcommerceService().subNowBalance(subMchid);
  }

  @Test
  public void testSubNowBalanceWithAccountType() throws WxPayException {
    String subMchid = "1900000002";
    wxPayService.getEcommerceService().subNowBalance(subMchid, SpAccountTypeEnum.BASIC);
  }

  @Test
  public void testAddReceivers() throws WxPayException {
    ProfitSharingReceiverRequest request = new ProfitSharingReceiverRequest();
    request.setAppid("wx8888888888888888");
    request.setType("MERCHANT_ID");
    request.setAccount("190001001");
    request.setName("张三网络公司");
    request.setRelationType("SUPPLIER");

    ProfitSharingReceiverResult result = wxPayService.getEcommerceService().addReceivers(request);
    System.out.println("result = " + result);
  }

  @Test
  public void testSubDayEndBalance() throws WxPayException {
    String subMchid = "1900000002";
    String date = "2020-05-20";
    wxPayService.getEcommerceService().subDayEndBalance(subMchid, date);
  }

  @Test
  public void testCreatedAccountCancelApplication() throws WxPayException {
    AccountCancelApplicationsRequest request = new AccountCancelApplicationsRequest();
    request.setSubMchid("");
    request.setOutApplyNo("");
    request.setApplicationInfo(Lists.newArrayList());

    AccountCancelApplicationsResult result = wxPayService.getEcommerceService().createdAccountCancelApplication(request);
    log.info("请求参数:{} 响应结果:{}", request, result);
  }

  @Test
  public void testGetAccountCancelApplication() throws WxPayException {
    String request = "申请单号";
    AccountCancelApplicationsResult result = wxPayService.getEcommerceService().getAccountCancelApplication(request);
    log.info("请求参数:{} 响应结果:{}", request, result);
  }

  @Test
  public void testUploadMediaAccountCancelApplication() throws WxPayException, IOException {
    File tmpImg = java.nio.file.Files.createTempFile("wxpay-ecom-", ".jpeg").toFile();
    tmpImg.deleteOnExit();
    java.nio.file.Files.write(tmpImg.toPath(), new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xD9});
    AccountCancelApplicationsMediaResult result = wxPayService.getEcommerceService()
      .uploadMediaAccountCancelApplication(tmpImg);
    log.info("响应结果:{}", result);
  }
}
