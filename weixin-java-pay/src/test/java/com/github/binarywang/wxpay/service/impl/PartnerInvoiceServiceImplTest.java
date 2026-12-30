package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.service.PartnerInvoiceService;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.bean.invoice.GeneralInvoiceRequest;
import com.github.binarywang.wxpay.bean.invoice.PassengerTransportInvoiceRequest;
import com.github.binarywang.wxpay.bean.invoice.InvoiceResult;
import com.github.binarywang.wxpay.bean.invoice.InvoiceStatusNotifyResult;
import com.github.binarywang.wxpay.bean.invoice.InvoiceUserAppliedNotifyResult;
import com.github.binarywang.wxpay.bean.invoice.ReverseInvoiceRequest;
import com.github.binarywang.wxpay.bean.invoice.InvoiceFileResult;
import com.github.binarywang.wxpay.bean.invoice.SubMerchantInvoiceStatus;
import com.github.binarywang.wxpay.bean.invoice.TitleUrlRequest;
import com.github.binarywang.wxpay.bean.notify.SignatureHeader;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.v3.auth.PublicCertificateVerifier;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.testng.Assert;
import org.testng.annotations.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.Signature;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicReference;

/**
 * {@link PartnerInvoiceServiceImpl} 测试。
 */
public class PartnerInvoiceServiceImplTest {

  @Test
  public void shouldKeepPassengerTransportInvoiceMethodSourceCompatible() throws Exception {
    Assert.assertTrue(PartnerInvoiceService.class
      .getMethod("issuePassengerTransportInvoice", PassengerTransportInvoiceRequest.class).isDefault());
  }

  @Test
  public void shouldRequestInviteUrlWithOptionalSubMchId() throws Exception {
    AtomicReference<String> requestedUrl = new AtomicReference<>();
    WxPayService payService = (WxPayService) Proxy.newProxyInstance(
      getClass().getClassLoader(), new Class[]{WxPayService.class}, (proxy, method, args) -> {
        if ("getPayBaseUrl".equals(method.getName())) {
          return "https://api.mch.weixin.qq.com";
        }
        if ("getV3".equals(method.getName())) {
          requestedUrl.set((String) args[0]);
          return "{\"invite_url\":\"https://wxacurl.cn?xxx=\"}";
        }
        throw new UnsupportedOperationException(method.getName());
      });

    PartnerInvoiceServiceImpl service = new PartnerInvoiceServiceImpl(payService);

    Assert.assertEquals(service.getInviteUrl("19998278783").getInviteUrl(), "https://wxacurl.cn?xxx=");
    Assert.assertEquals(requestedUrl.get(),
      "https://api.mch.weixin.qq.com/v3/new-tax-control-fapiao/fapiaomerchant/getspinviteurl?sub_mchid=19998278783");
  }

  @Test
  public void shouldPostGeneralInvoiceToV3Endpoint() throws Exception {
    AtomicReference<String> requestedUrl = new AtomicReference<>();
    AtomicReference<String> requestedBody = new AtomicReference<>();
    WxPayService payService = (WxPayService) Proxy.newProxyInstance(
      getClass().getClassLoader(), new Class[]{WxPayService.class}, (proxy, method, args) -> {
        if ("getPayBaseUrl".equals(method.getName())) {
          return "https://api.mch.weixin.qq.com";
        }
        if ("postV3".equals(method.getName())) {
          requestedUrl.set((String) args[0]);
          requestedBody.set((String) args[1]);
          return "";
        }
        throw new UnsupportedOperationException(method.getName());
      });
    GeneralInvoiceRequest request = new GeneralInvoiceRequest();
    request.setSubMchid("1900000109");
    request.setFapiaoApplyId("invoice-001");

    new PartnerInvoiceServiceImpl(payService).issueGeneralInvoice(request);

    Assert.assertEquals(requestedUrl.get(),
      "https://api.mch.weixin.qq.com/v3/new-tax-control-fapiao/fapiao-applications/issue-general");
    Assert.assertTrue(requestedBody.get().contains("\"fapiao_apply_id\":\"invoice-001\""));
  }

  @Test
  public void shouldPostPassengerTransportInvoiceToV3Endpoint() throws Exception {
    AtomicReference<String> requestedUrl = new AtomicReference<>();
    AtomicReference<String> requestedBody = new AtomicReference<>();
    WxPayService payService = (WxPayService) Proxy.newProxyInstance(
      getClass().getClassLoader(), new Class[]{WxPayService.class}, (proxy, method, args) -> {
        if ("getPayBaseUrl".equals(method.getName())) {
          return "https://api.mch.weixin.qq.com";
        }
        if ("postV3".equals(method.getName())) {
          requestedUrl.set((String) args[0]);
          requestedBody.set((String) args[1]);
          return null;
        }
        throw new UnsupportedOperationException(method.getName());
      });
    PassengerTransportInvoiceRequest request = new PassengerTransportInvoiceRequest();
    request.setSubMchid("1900000109");
    request.setFapiaoApplyId("invoice-002");
    PassengerTransportInvoiceRequest.PassengerInformation passenger =
      new PassengerTransportInvoiceRequest.PassengerInformation();
    passenger.setCertificateNumber("encrypted-certificate-number");
    PassengerTransportInvoiceRequest.InvoiceItem item = new PassengerTransportInvoiceRequest.InvoiceItem();
    item.setPassengerInformation(passenger);
    PassengerTransportInvoiceRequest.FapiaoInformation fapiao =
      new PassengerTransportInvoiceRequest.FapiaoInformation();
    fapiao.setItems(java.util.Collections.singletonList(item));
    request.setFapiaoInformation(fapiao);

    new PartnerInvoiceServiceImpl(payService).issuePassengerTransportInvoice(request);

    Assert.assertEquals(requestedUrl.get(),
      "https://api.mch.weixin.qq.com/v3/new-tax-control-fapiao/fapiao-applications/issue-passenger-transport");
    Assert.assertTrue(requestedBody.get().contains("\"fapiao_apply_id\":\"invoice-002\""));
    Assert.assertTrue(requestedBody.get().contains("\"passenger_information\""));
    Assert.assertTrue(requestedBody.get().contains("\"certificate_number\":\"encrypted-certificate-number\""));
  }

  @Test
  public void shouldQueryInvoiceWithRequiredSubMchId() throws Exception {
    AtomicReference<String> requestedUrl = new AtomicReference<>();
    WxPayService payService = (WxPayService) Proxy.newProxyInstance(
      getClass().getClassLoader(), new Class[]{WxPayService.class}, (proxy, method, args) -> {
        if ("getPayBaseUrl".equals(method.getName())) {
          return "https://api.mch.weixin.qq.com";
        }
        if ("getV3".equals(method.getName())) {
          requestedUrl.set((String) args[0]);
          return "{\"total_count\":1,\"fapiao_information\":[{\"fapiao_id\":\"fapiao-001\",\"status\":\"ISSUED\","
            + "\"blue_fapiao\":{\"fapiao_code\":\"123\",\"fapiao_number\":\"456\",\"check_code\":\"789\",\"password\":\"pwd-secret\",\"fapiao_time\":\"2026-01-01T10:00:00+08:00\"},"
            + "\"card_information\":{\"card_appid\":\"wx-card\",\"card_openid\":\"card-openid-secret\",\"card_id\":\"cid\",\"card_code\":\"ccode\",\"card_status\":\"INSERTED\"},"
            + "\"total_amount\":1060,\"tax_amount\":60,\"amount\":1000,"
            + "\"seller_information\":{\"name\":\"销售方\",\"taxpayer_id\":\"9111\",\"address\":\"地址\",\"telephone\":\"seller-tel-secret\",\"bank_name\":\"招行\",\"bank_account\":\"seller-bank-secret\"},"
            + "\"buyer_information\":{\"type\":\"ORGANIZATION\",\"name\":\"购买方\",\"taxpayer_id\":\"9122\",\"telephone\":\"buyer-tel-secret\",\"bank_account\":\"buyer-bank-secret\",\"phone\":\"buyer-phone-secret\",\"email\":\"buyer@example.com\"},"
            + "\"extra_information\":{\"drawer\":\"**伟 0010\"},"
            + "\"items\":[{\"tax_code\":\"101\",\"goods_name\":\"服务费\",\"specification\":\"标准\",\"unit\":\"次\",\"quantity\":100000000,\"unit_price\":100000000,\"amount\":1000,\"tax_amount\":60,\"total_amount\":1060,\"tax_rate\":600,\"tax_prefer_mark\":\"NO_FAVORABLE\",\"discount\":false}],"
            + "\"remark\":\"备注测试\"}]}";
        }
        throw new UnsupportedOperationException(method.getName());
      });

    InvoiceResult result = new PartnerInvoiceServiceImpl(payService)
      .getInvoice("apply-001", "1900000109", "fapiao-001");

    Assert.assertEquals(requestedUrl.get(), "https://api.mch.weixin.qq.com/v3/new-tax-control-fapiao/fapiao-applications/apply-001?sub_mchid=1900000109&fapiao_id=fapiao-001");
    Assert.assertEquals(result.getTotalCount(), Integer.valueOf(1));
    InvoiceResult.InvoiceInformation info = result.getFapiaoInformation().get(0);
    Assert.assertEquals(info.getStatus(), "ISSUED");
    Assert.assertEquals(info.getCardInformation().getCardStatus(), "INSERTED");
    Assert.assertEquals(info.getSellerInformation().getTaxpayerId(), "9111");
    Assert.assertEquals(info.getBuyerInformation().getName(), "购买方");
    Assert.assertEquals(info.getExtraInformation().getDrawer(), "**伟 0010");
    Assert.assertEquals(info.getItems().get(0).getTaxRate(), Long.valueOf(600L));
    Assert.assertEquals(info.getRemark(), "备注测试");
    String printed = result.toString();
    Assert.assertFalse(printed.contains("pwd-secret"));
    Assert.assertFalse(printed.contains("card-openid-secret"));
    Assert.assertFalse(printed.contains("seller-tel-secret"));
    Assert.assertFalse(printed.contains("seller-bank-secret"));
    Assert.assertFalse(printed.contains("buyer-tel-secret"));
    Assert.assertFalse(printed.contains("buyer-bank-secret"));
    Assert.assertFalse(printed.contains("buyer-phone-secret"));
    Assert.assertFalse(printed.contains("buyer@example.com"));
  }

  @Test
  public void shouldReverseInvoiceUsingPathApplyId() throws Exception {
    AtomicReference<String> requestedUrl = new AtomicReference<>();
    AtomicReference<String> requestedBody = new AtomicReference<>();
    WxPayService payService = (WxPayService) Proxy.newProxyInstance(
      getClass().getClassLoader(), new Class[]{WxPayService.class}, (proxy, method, args) -> {
        if ("getPayBaseUrl".equals(method.getName())) {
          return "https://api.mch.weixin.qq.com";
        }
        if ("postV3".equals(method.getName())) {
          requestedUrl.set((String) args[0]);
          requestedBody.set((String) args[1]);
          return "";
        }
        throw new UnsupportedOperationException(method.getName());
      });
    ReverseInvoiceRequest request = new ReverseInvoiceRequest();
    request.setFapiaoApplyId("apply-001");
    request.setSubMchid("1900000109");
    request.setReverseReason("SALES_RETURN");

    new PartnerInvoiceServiceImpl(payService).reverseInvoice(request);

    Assert.assertEquals(requestedUrl.get(),
      "https://api.mch.weixin.qq.com/v3/new-tax-control-fapiao/fapiao-applications/apply-001/reverse");
    Assert.assertTrue(requestedBody.get().contains("\"sub_mchid\":\"1900000109\""));
    Assert.assertFalse(requestedBody.get().contains("fapiao_apply_id"));
  }

  @Test
  public void shouldGetInvoiceFileDownloadInfo() throws Exception {
    AtomicReference<String> requestedUrl = new AtomicReference<>();
    WxPayService payService = (WxPayService) Proxy.newProxyInstance(
      getClass().getClassLoader(), new Class[]{WxPayService.class}, (proxy, method, args) -> {
        if ("getPayBaseUrl".equals(method.getName())) {
          return "https://api.mch.weixin.qq.com";
        }
        if ("getV3".equals(method.getName())) {
          requestedUrl.set((String) args[0]);
          return "{\"fapiao_download_info_list\":[{\"fapiao_id\":\"fapiao-001\",\"download_url\":\"https://download.example.com/file\",\"status\":\"ISSUED\"}]}";
        }
        throw new UnsupportedOperationException(method.getName());
      });

    InvoiceFileResult result = new PartnerInvoiceServiceImpl(payService)
      .getInvoiceFileDownloadInfo("apply-001", "1900000109", "fapiao-001");

    Assert.assertEquals(requestedUrl.get(), "https://api.mch.weixin.qq.com/v3/new-tax-control-fapiao/fapiao-applications/apply-001/fapiao-files?sub_mchid=1900000109&fapiao_id=fapiao-001");
    Assert.assertEquals(result.getFapiaoDownloadInfoList().get(0).getDownloadUrl(), "https://download.example.com/file");
  }

  @Test
  public void shouldCheckSubMerchantInvoiceStatus() throws Exception {
    AtomicReference<String> requestedUrl = new AtomicReference<>();
    WxPayService payService = (WxPayService) Proxy.newProxyInstance(
      getClass().getClassLoader(), new Class[]{WxPayService.class}, (proxy, method, args) -> {
        if ("getPayBaseUrl".equals(method.getName())) {
          return "https://api.mch.weixin.qq.com";
        }
        if ("getV3".equals(method.getName())) {
          requestedUrl.set((String) args[0]);
          return "{\"sub_mchid\":\"1900000109\",\"third_mode\":{\"status\":\"ENABLED\"},"
            + "\"digital_tax_mode\":{\"status\":\"ENABLED\",\"ability_info\":[{\"type\":\"BASE_ABILITY\",\"status\":\"AUTHORIZE_FAILED\",\"authorize_fail_reason\":\"未确认\"}]}}";
        }
        throw new UnsupportedOperationException(method.getName());
      });

    SubMerchantInvoiceStatus result = new PartnerInvoiceServiceImpl(payService).getSubMerchantInvoiceStatus("1900000109");

    Assert.assertEquals(requestedUrl.get(), "https://api.mch.weixin.qq.com/v3/new-tax-control-fapiao/merchant/1900000109/check-status");
    Assert.assertEquals(result.getThirdMode().getStatus(), "ENABLED");
    Assert.assertEquals(result.getDigitalTaxMode().getAbilityInfo().get(0).getAuthorizeFailReason(), "未确认");
  }

  @Test
  public void shouldEncodeTitleUrlParametersAndIncludeOptionalFields() throws Exception {
    AtomicReference<String> requestedUrl = new AtomicReference<>();
    WxPayService payService = (WxPayService) Proxy.newProxyInstance(
      getClass().getClassLoader(), new Class[]{WxPayService.class}, (proxy, method, args) -> {
        if ("getPayBaseUrl".equals(method.getName())) {
          return "https://api.mch.weixin.qq.com";
        }
        if ("getV3".equals(method.getName())) {
          requestedUrl.set((String) args[0]);
          return "{}";
        }
        throw new UnsupportedOperationException(method.getName());
      });
    TitleUrlRequest request = new TitleUrlRequest();
    request.setSubMchid("1900000109");
    request.setFapiaoApplyId("apply|001");
    request.setSource("WEB");
    request.setAppid("wx123");
    request.setOpenid("openid");
    request.setTotalAmount(100);
    request.setSellerName("测试 商户");
    request.setShowPhoneCell(true);

    new PartnerInvoiceServiceImpl(payService).getUserTitleUrl(request);

    Assert.assertTrue(requestedUrl.get().contains("fapiao_apply_id=apply%7C001"));
    Assert.assertTrue(requestedUrl.get().contains("seller_name=%E6%B5%8B%E8%AF%95+%E5%95%86%E6%88%B7"));
    Assert.assertTrue(requestedUrl.get().contains("show_phone_cell=true"));
  }

  @Test
  public void shouldVerifyAndDecryptUserAppliedAndStatusNotificationsAcrossHttpClients() throws Exception {
    String publicKeyId = "PUB_KEY_ID_INVOICE_TEST";
    String apiV3Key = "0123456789abcdef0123456789abcdef";
    KeyPair wechatPayPair = generateRsaKeyPair();
    KeyPair wrongPair = generateRsaKeyPair();

    JsonObject appliedPlain = new JsonObject();
    appliedPlain.addProperty("mchid", "1900000100");
    appliedPlain.addProperty("sub_mchid", "1900000109");
    appliedPlain.addProperty("fapiao_apply_id", "4200000444201910177461284488");
    appliedPlain.addProperty("apply_time", "2020-07-01T12:00:00+08:00");

    String nonce = "123456789012";
    String aad = "fapiao";
    String appliedCipher = encryptAesGcm(appliedPlain.toString(), aad, nonce, apiV3Key);
    String appliedBody = buildNotifyJson("FAPIAO.USER_APPLIED", "fapiao", appliedCipher, nonce, aad);
    SignatureHeader appliedHeader = signNotify(appliedBody, wechatPayPair.getPrivate(), publicKeyId);
    SignatureHeader badAppliedHeader = signNotify(appliedBody, wrongPair.getPrivate(), publicKeyId);

    JsonObject infoItem = new JsonObject();
    infoItem.addProperty("fapiao_id", "20200701123456");
    infoItem.addProperty("fapiao_status", "ISSUED");
    infoItem.addProperty("card_status", "INSERTED");
    JsonArray infoArr = new JsonArray();
    infoArr.add(infoItem);

    JsonObject statusPlain = new JsonObject();
    statusPlain.addProperty("mchid", "1900000100");
    statusPlain.addProperty("sub_mchid", "1900000109");
    statusPlain.addProperty("fapiao_apply_id", "4200000444201910177461284488");
    statusPlain.add("fapiao_information", infoArr);

    String statusCipher = encryptAesGcm(statusPlain.toString(), aad, nonce, apiV3Key);
    String statusBody = buildNotifyJson("FAPIAO.ISSUED", "fapiao", statusCipher, nonce, aad);
    SignatureHeader statusHeader = signNotify(statusBody, wechatPayPair.getPrivate(), publicKeyId);

    for (WxPayService service : new WxPayService[]{
      new WxPayServiceApacheHttpImpl(),
      new WxPayServiceHttpComponentsImpl()
    }) {
      WxPayConfig config = new WxPayConfig();
      config.setApiV3Key(apiV3Key);
      config.setPublicKeyId(publicKeyId);
      config.setVerifier(new PublicCertificateVerifier(wechatPayPair.getPublic(), publicKeyId));
      service.setConfig(config);

      InvoiceUserAppliedNotifyResult appliedResult = service.getPartnerInvoiceService()
        .parseUserAppliedNotifyResult(appliedBody, appliedHeader);
      Assert.assertNotNull(appliedResult.getResult());
      Assert.assertEquals(appliedResult.getResult().getMchid(), "1900000100");
      Assert.assertEquals(appliedResult.getResult().getSubMchid(), "1900000109");
      Assert.assertEquals(appliedResult.getResult().getFapiaoApplyId(), "4200000444201910177461284488");
      Assert.assertEquals(appliedResult.getResult().getApplyTime(), "2020-07-01T12:00:00+08:00");
      Assert.assertFalse(appliedResult.toString().contains(appliedCipher));

      Assert.assertThrows(WxPayException.class,
        () -> service.getPartnerInvoiceService().parseUserAppliedNotifyResult(appliedBody, badAppliedHeader));

      InvoiceStatusNotifyResult statusResult = service.getPartnerInvoiceService()
        .parseInvoiceStatusNotifyResult(statusBody, statusHeader);
      Assert.assertNotNull(statusResult.getResult());
      Assert.assertEquals(statusResult.getResult().getFapiaoApplyId(), "4200000444201910177461284488");
      Assert.assertEquals(statusResult.getResult().getFapiaoInformation().size(), 1);
      Assert.assertEquals(statusResult.getResult().getFapiaoInformation().get(0).getFapiaoId(), "20200701123456");
      Assert.assertEquals(statusResult.getResult().getFapiaoInformation().get(0).getFapiaoStatus(), "ISSUED");
      Assert.assertEquals(statusResult.getResult().getFapiaoInformation().get(0).getCardStatus(), "INSERTED");
      Assert.assertFalse(statusResult.toString().contains(statusCipher));

      byte[] rawCipher = Base64.getDecoder().decode(statusCipher);
      rawCipher[0] ^= 0x01;
      String tamperedBody = buildNotifyJson("FAPIAO.ISSUED", "fapiao",
        Base64.getEncoder().encodeToString(rawCipher), nonce, aad);
      SignatureHeader tamperedHeader = signNotify(tamperedBody, wechatPayPair.getPrivate(), publicKeyId);
      Assert.assertThrows(WxPayException.class,
        () -> service.getPartnerInvoiceService().parseInvoiceStatusNotifyResult(tamperedBody, tamperedHeader));
    }
  }

  private static String buildNotifyJson(String eventType, String originalType, String ciphertext,
                                        String nonce, String associatedData) {
    JsonObject resource = new JsonObject();
    resource.addProperty("algorithm", "AEAD_AES_256_GCM");
    resource.addProperty("ciphertext", ciphertext);
    resource.addProperty("nonce", nonce);
    resource.addProperty("associated_data", associatedData);
    resource.addProperty("original_type", originalType);

    JsonObject notify = new JsonObject();
    notify.addProperty("id", "EV-INV-001");
    notify.addProperty("create_time", "2020-07-01T12:00:00+08:00");
    notify.addProperty("resource_type", "encrypt-resource");
    notify.addProperty("event_type", eventType);
    notify.addProperty("summary", "电子发票回调通知");
    notify.add("resource", resource);
    return notify.toString();
  }

  private static SignatureHeader signNotify(String body, PrivateKey privateKey, String publicKeyId) throws Exception {
    String timestamp = "1593576000";
    String signNonce = "nonce-inv-123";
    String msg = timestamp + "\n" + signNonce + "\n" + body + "\n";
    Signature sig = Signature.getInstance("SHA256withRSA");
    sig.initSign(privateKey);
    sig.update(msg.getBytes(StandardCharsets.UTF_8));
    return SignatureHeader.builder()
      .serial(publicKeyId)
      .timeStamp(timestamp)
      .nonce(signNonce)
      .signature(Base64.getEncoder().encodeToString(sig.sign()))
      .build();
  }

  private static String encryptAesGcm(String plaintext, String aad, String nonce, String apiV3Key) throws Exception {
    Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
    SecretKeySpec key = new SecretKeySpec(apiV3Key.getBytes(StandardCharsets.UTF_8), "AES");
    GCMParameterSpec spec = new GCMParameterSpec(128, nonce.getBytes(StandardCharsets.UTF_8));
    cipher.init(Cipher.ENCRYPT_MODE, key, spec);
    if (aad != null) {
      cipher.updateAAD(aad.getBytes(StandardCharsets.UTF_8));
    }
    return Base64.getEncoder().encodeToString(cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8)));
  }

  private static KeyPair generateRsaKeyPair() throws Exception {
    KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
    generator.initialize(2048);
    return generator.generateKeyPair();
  }
}
