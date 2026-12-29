package cn.binarywang.wx.miniapp.bean.xpay;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.impl.WxMaXPayServiceImpl;
import cn.binarywang.wx.miniapp.constant.WxMaConstants;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;

/**
 * 验证虚拟支付会员订阅前端签约签名参数组装（安卓纯签约、支付中签约、iOS 苹果签约）与向后兼容构造器。
 */
public class WxMaXPaySubscribeSignTest {

  private static final WxMaXPaySigParams SIG_PARAMS = WxMaXPaySigParams.builder()
    .appKey("FAKE_APP_KEY_123456")
    .sessionKey("FAKE_SESSION_KEY_123456")
    .build();

  @Test
  public void preservesLegacyRequestConstructors() {
    WxMaXPayQuerySubscribeContractRequest contractRequest =
      new WxMaXPayQuerySubscribeContractRequest("oUser123", "vip_monthly", "C100001256");
    assertNull(contractRequest.getMode());
    assertEquals(contractRequest.getOutContractCode(), "C100001256");

    WxMaXPayRequestVirtualPaymentRequest payRequest = new WxMaXPayRequestVirtualPaymentRequest(
      "1450032323", 1, 0, "CNY", "vip_monthly", 3000, "trade_2026122901", "uid=1");
    assertNull(payRequest.getActivitySellingPrice());
    assertNull(payRequest.getSignContractInfo());
    assertEquals(payRequest.createPayData(SIG_PARAMS).getMode(), WxMaConstants.XPayPaymentMode.GOODS);
  }

  @Test
  public void buildsAndroidPureSubscribeSignData() {
    WxMaXPayServiceImpl service = new WxMaXPayServiceImpl(mock(WxMaService.class));
    WxMaXPayRequestSubscribeSignRequest request = WxMaXPayRequestSubscribeSignRequest.builder()
      .productId("vip_monthly")
      .outContractCode("C100001256")
      .contractAccountName("测试会员用户")
      .openid("oUser123")
      .build();

    WxMaXPaySubscribeSignData data = service.createRequestSubscribeSignData(request, SIG_PARAMS);
    String expectedJson = "{\"productId\":\"vip_monthly\",\"outContractCode\":\"C100001256\","
      + "\"contractAccountName\":\"测试会员用户\",\"openid\":\"oUser123\"}";
    assertEquals(data.getSignData(), expectedJson);
    assertEquals(data.getPaySig(), SIG_PARAMS.calcPaySig("requestSubscribeSign", expectedJson));
    assertEquals(data.getSignature(), SIG_PARAMS.calcSig(expectedJson));
    assertTrue(data.getPaySig().matches("[0-9a-f]{64}"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsInvalidAccountNameWithNewlineBypassInPureSubscribeSign() {
    WxMaXPayRequestSubscribeSignRequest.builder()
      .productId("vip_monthly")
      .outContractCode("C100001256")
      .contractAccountName("测试\n<会员>")
      .openid("oUser123")
      .build()
      .createSignData(SIG_PARAMS);
  }

  @Test
  public void buildsPayAndSubscribeSignData() {
    WxMaXPayServiceImpl service = new WxMaXPayServiceImpl(mock(WxMaService.class));
    WxMaXPayRequestVirtualPaymentRequest request = WxMaXPayRequestVirtualPaymentRequest.builder()
      .offerId("1450032323")
      .buyQuantity(1)
      .env(0)
      .currencyType("CNY")
      .productId("vip_monthly")
      .goodsPrice(3000)
      .activitySellingPrice(990)
      .outTradeNo("trade_2026122901")
      .attach("uid=1")
      .signContractInfo(WxMaXPayRequestVirtualPaymentRequest.SignContractInfo.builder()
        .signContractProductId("vip_monthly")
        .outContractCode("C100001256")
        .contractAccountName("测试会员")
        .build())
      .build();

    WxMaXPayRequestVirtualPaymentData payData = service.createRequestVirtualPaymentData(
      request, SIG_PARAMS, WxMaConstants.XPayPaymentMode.GOODS);
    assertEquals(payData.getMode(), "short_series_goods");
    assertTrue(payData.getSignData().contains("\"activitySellingPrice\":990"));
    assertTrue(payData.getSignData().contains("\"sign_contract_product_id\":\"vip_monthly\""));
    assertEquals(payData.getPaySig(), SIG_PARAMS.calcPaySig("requestVirtualPayment", payData.getSignData()));
    assertEquals(payData.getSignature(), SIG_PARAMS.calcSig(payData.getSignData()));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsEmptyContractCodeInPayAndSubscribe() {
    WxMaXPayRequestVirtualPaymentRequest.builder()
      .offerId("1450032323")
      .buyQuantity(1)
      .env(0)
      .currencyType("CNY")
      .outTradeNo("trade_2026122901")
      .attach("uid=1")
      .signContractInfo(WxMaXPayRequestVirtualPaymentRequest.SignContractInfo.builder()
        .signContractProductId("vip_monthly")
        .outContractCode("")
        .contractAccountName("测试会员")
        .build())
      .build()
      .createPayData(SIG_PARAMS);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsSandboxEnvForPayAndSubscribe() {
    WxMaXPayRequestVirtualPaymentRequest.builder()
      .offerId("1450032323")
      .buyQuantity(1)
      .env(1)
      .currencyType("CNY")
      .outTradeNo("trade_2026122901")
      .attach("uid=1")
      .signContractInfo(WxMaXPayRequestVirtualPaymentRequest.SignContractInfo.builder()
        .signContractProductId("vip_monthly")
        .outContractCode("C100001256")
        .build())
      .build()
      .createPayData(SIG_PARAMS);
  }

  @Test
  public void buildsAppleSubscribeSignDataForOriginalDiscountAndFreeTrial() {
    WxMaXPayServiceImpl service = new WxMaXPayServiceImpl(mock(WxMaService.class));

    WxMaXPayRequestAppleSubscribeSignRequest original = WxMaXPayRequestAppleSubscribeSignRequest.builder()
      .offerId("1450032323")
      .productId("subscription_vip_monthly")
      .goodsPrice(3000)
      .attach("uid=12345")
      .build();
    WxMaXPaySubscribeSignData originalData = service.createRequestAppleSubscribeSignData(original, SIG_PARAMS);
    assertFalse(originalData.getSignData().contains("activitySellingPrice"));
    assertEquals(originalData.getPaySig(),
      SIG_PARAMS.calcPaySig("requestAppleSubscribeSign", originalData.getSignData()));

    WxMaXPayRequestAppleSubscribeSignRequest discount = WxMaXPayRequestAppleSubscribeSignRequest.builder()
      .offerId("1450032323")
      .productId("subscription_vip_monthly")
      .goodsPrice(3000)
      .activitySellingPrice(990)
      .attach("uid=12345")
      .build();
    WxMaXPaySubscribeSignData discountData = service.createRequestAppleSubscribeSignData(discount, SIG_PARAMS);
    assertTrue(discountData.getSignData().contains("\"activitySellingPrice\":990"));
    assertEquals(discountData.getSignature(), SIG_PARAMS.calcSig(discountData.getSignData()));

    WxMaXPayRequestAppleSubscribeSignRequest freeTrial = WxMaXPayRequestAppleSubscribeSignRequest.builder()
      .offerId("1450032323")
      .productId("subscription_vip_monthly")
      .goodsPrice(3000)
      .activitySellingPrice(0)
      .attach("uid=12345")
      .build();
    WxMaXPaySubscribeSignData freeTrialData = service.createRequestAppleSubscribeSignData(freeTrial, SIG_PARAMS);
    String expectedJson = "{\"offerId\":\"1450032323\",\"productId\":\"subscription_vip_monthly\","
      + "\"goodsPrice\":3000,\"activitySellingPrice\":0,\"attach\":\"uid=12345\"}";
    assertEquals(freeTrialData.getSignData(), expectedJson);
    assertEquals(freeTrialData.getPaySig(), SIG_PARAMS.calcPaySig("requestAppleSubscribeSign", expectedJson));
    assertEquals(freeTrialData.getSignature(), SIG_PARAMS.calcSig(expectedJson));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsNegativeActivityPriceInAppleSubscribeSign() {
    WxMaXPayRequestAppleSubscribeSignRequest.builder()
      .offerId("1450032323")
      .productId("subscription_vip_monthly")
      .goodsPrice(3000)
      .activitySellingPrice(-1)
      .attach("uid=12345")
      .build()
      .createSignData(SIG_PARAMS);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsBlankAttachInAppleSubscribeSign() {
    WxMaXPayRequestAppleSubscribeSignRequest.builder()
      .offerId("1450032323")
      .productId("subscription_vip_monthly")
      .goodsPrice(3000)
      .attach("   ")
      .build()
      .createSignData(SIG_PARAMS);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsTooLongUtf8AttachInAppleSubscribeSign() {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < 67; i++) {
      sb.append('中');
    }
    WxMaXPayRequestAppleSubscribeSignRequest.builder()
      .offerId("1450032323")
      .productId("subscription_vip_monthly")
      .goodsPrice(3000)
      .attach(sb.toString())
      .build()
      .createSignData(SIG_PARAMS);
  }
}
