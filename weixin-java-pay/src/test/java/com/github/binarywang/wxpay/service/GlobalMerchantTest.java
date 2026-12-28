package com.github.binarywang.wxpay.service;

import com.github.binarywang.wxpay.bean.global.GlobalMerchantRequest;
import com.github.binarywang.wxpay.bean.global.GlobalMerchantResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.impl.WxPayServiceJoddHttpImpl;
import com.google.gson.JsonObject;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.util.EntityUtils;
import org.testng.annotations.Test;

import javax.crypto.Cipher;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;

import static org.testng.Assert.*;

public class GlobalMerchantTest {
  private static final String KEY = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";

  private static class Client extends RecordingV3PayService {
    private String key;

    Client() throws Exception {
      getConfig().setAppId("app");
      getConfig().setMchId("institution");
    }

    @Override
    public String postV3(String url, HttpPost post) throws WxPayException {
      assertEquals(post.getURI().toString(), url);
      key = post.getFirstHeader("Idempotency-Key").getValue();
      assertTrue(post.getEntity().getContentType().getValue().startsWith("application/json"));
      try {
        return super.postV3(url, EntityUtils.toString(post.getEntity(), StandardCharsets.UTF_8));
      } catch (IOException e) {
        throw new AssertionError(e);
      }
    }

    void checkContact() throws Exception {
      Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
      cipher.init(Cipher.DECRYPT_MODE, getConfig().getPrivateKey());
      JsonObject contact = json().getAsJsonObject("contact");
      String[] keys = {"name", "phone", "email"};
      String[] expected = {"测试联系人", "private-phone", "private@example.com"};
      for (int i = 0; i < keys.length; i++) {
        assertFalse(body.contains(expected[i]));
        byte[] encrypted = Base64.getDecoder().decode(contact.get(keys[i]).getAsString());
        assertEquals(new String(cipher.doFinal(encrypted), StandardCharsets.UTF_8), expected[i]);
      }
    }
  }

  private GlobalMerchantRequest request() {
    return new GlobalMerchantRequest().setName("Company").setShortname("Shop").setMerchantCountryCode("001")
      .setMerchantType("ENTERPRISE").setRegistrationCertificateNumber("registration")
      .setRegistrationCertificateDate("PERMANENT").setDirector(new GlobalMerchantRequest.Person().setName("director"))
      .setContact(new GlobalMerchantRequest.Contact().setName("测试联系人").setPhone("private-phone")
        .setEmail("private@example.com"))
      .setBusiness(new GlobalMerchantRequest.Business().setBusinessType("BOTH").setWebsite("https://example.com")
        .setStoreAddress("test-address").setStorePhotos(Arrays.asList("a", "b", "c")).setMcc("0011"));
  }

  @Test
  public void encryptsOnlyContactAndReusesIdempotencyKey() throws Exception {
    Client client = new Client();
    GlobalMerchantRequest request = request().setAttach("attachment").setApplyH5Payment(true)
      .setH5PaymentApplyInfo(new GlobalMerchantRequest.H5PaymentApplyInfo().setWebsiteUrl("https://example.com")
        .setDomains(Arrays.asList("example.com", "shop.example.com")));
    client.response = "{\"sub_mchid\":\"0001\",\"verification_status\":\"Under Review\","
      + "\"description\":\"pending\",\"h5_authorization_state\":\"APPROVED\"}";
    for (int i = 0; i < 2; i++) {
      GlobalMerchantResult result = client.getGlobalMerchantService().create(KEY, request);
      assertEquals(client.url, "https://apihk.mch.weixin.qq.com/v3/global/merchants");
      assertEquals(client.key, KEY);
      client.checkContact();
      assertEquals(client.json().get("sp_appid").getAsString(), "app");
      assertEquals(client.json().get("sp_mchid").getAsString(), "institution");
      assertEquals(client.json().get("name").getAsString(), "Company");
      assertEquals(client.json().get("attach").getAsString(), "attachment");
      assertEquals(client.json().getAsJsonObject("business").getAsJsonArray("store_photos").size(), 3);
      assertEquals(client.json().getAsJsonObject("h5_payment_apply_info").getAsJsonArray("domains").size(), 2);
      assertEquals(result.getSubMchId(), "0001");
      assertEquals(result.getH5AuthorizationState(), "APPROVED");
      assertEquals(result.getVerificationStatus(), "Under Review");
      assertEquals(request.getContact().getName(), "测试联系人");
      assertNull(request.getSpAppId());
    }
  }

  @Test(expectedExceptions = WxPayException.class)
  public void rejectsInvalidKey() throws Exception {
    new Client().getGlobalMerchantService().create(KEY.substring(1) + "\n", request());
  }

  @Test(expectedExceptions = WxPayException.class)
  public void checksH5Website() throws Exception {
    new Client().getGlobalMerchantService().create(KEY, request().setApplyH5Payment(true));
  }

  @Test(expectedExceptions = WxPayException.class)
  public void checksIndividualPrincipal() throws Exception {
    new Client().getGlobalMerchantService().create(KEY, request().setMerchantType("INDIVIDUAL").setContact(null));
  }

  @Test(expectedExceptions = UnsupportedOperationException.class)
  public void rejectsJoddBeforeSending() {
    new WxPayServiceJoddHttpImpl().getGlobalMerchantService();
  }
}
