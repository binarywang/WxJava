package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.bean.audit.CategoryAuditInfo;
import com.binarywang.wxjava.store.bean.brand.Brand;
import com.binarywang.wxjava.store.bean.brand.BrandApplicationDetail;
import com.binarywang.wxjava.store.bean.brand.BrandGrantDetail;
import com.binarywang.wxjava.store.bean.brand.BrandRegisterDetail;
import com.binarywang.wxjava.store.bean.category.BizCatFlowAuditInfo;
import com.binarywang.wxjava.store.bean.category.CategoryQualificationResponse;
import com.binarywang.wxjava.store.bean.token.StableTokenParam;
import com.binarywang.wxjava.store.config.impl.WxStoreDefaultConfigImpl;
import com.binarywang.wxjava.store.util.JsonUtils;
import com.sun.net.httpserver.HttpServer;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertThrows;
import static org.testng.Assert.assertTrue;

/**
 * 微信小店凭证、基础资源、品牌与类目（Audit2 子域 1）回归测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxStoreBasicBrandCategoryAudit2Test extends WxStoreJsonRequestTestSupport {

  @Test
  public void testTokenEncodingValidationAndConfigDesensitization() {
    WxStoreDefaultConfigImpl cfg = new WxStoreDefaultConfigImpl();
    cfg.setAppid("wx&app=1");
    cfg.setSecret("sec+ret=2&3");
    cfg.setAccessToken("tok_plain_secret");
    cfg.setAesKey("aes_plain_secret");
    cfg.setHttpProxyPassword("proxy_plain_secret");
    cfg.setToken("cb_plain_token");

    String cfgStr = cfg.toString();
    assertFalse(cfgStr.contains("sec+ret=2&3"));
    assertFalse(cfgStr.contains("tok_plain_secret"));
    assertFalse(cfgStr.contains("aes_plain_secret"));
    assertFalse(cfgStr.contains("proxy_plain_secret"));
    assertFalse(cfgStr.contains("cb_plain_token"));

    StableTokenParam tokenParam = new StableTokenParam("client_credential", "wx1", "secret_abc", false);
    assertFalse(tokenParam.toString().contains("secret_abc"));

    WxStoreServiceHttpClientImpl httpClientSvc = new WxStoreServiceHttpClientImpl();
    httpClientSvc.setConfig(cfg);
    WxStoreServiceHttpComponentsImpl hcSvc = new WxStoreServiceHttpComponentsImpl();
    hcSvc.setConfig(cfg);
    WxStoreServiceOkHttpImpl okSvc = new WxStoreServiceOkHttpImpl();
    okSvc.setConfig(cfg);

    String url1 = httpClientSvc.buildAccessTokenRequestUrl();
    String url2 = hcSvc.buildAccessTokenRequestUrl();
    String url3 = okSvc.buildAccessTokenRequestUrl();
    assertEquals(url1, url2);
    assertEquals(url2, url3);
    assertTrue(url1.contains("appid=wx%26app%3D1"));
    assertTrue(url1.contains("secret=sec%2Bret%3D2%263"));

    String stableJson = httpClientSvc.buildStableAccessTokenRequestJson(true);
    assertEquals(hcSvc.buildStableAccessTokenRequestJson(true), stableJson);
    assertEquals(okSvc.buildStableAccessTokenRequestJson(true), stableJson);
    assertTrue(stableJson.contains("\"force_refresh\":true"));

    WxStoreDefaultConfigImpl emptyCfg = new WxStoreDefaultConfigImpl();
    httpClientSvc.setConfig(emptyCfg);
    assertThrows(IllegalArgumentException.class, httpClientSvc::buildAccessTokenRequestUrl);
    assertThrows(IllegalArgumentException.class, () -> httpClientSvc.buildStableAccessTokenRequestJson(false));
  }

  @Test
  public void testBasicBrandAndCategorySecurityAndNewFields() throws Exception {
    assertThrows(IllegalArgumentException.class, () -> service.getBasicService().getImg(" "));
    assertThrows(IllegalArgumentException.class, () -> service.getBasicService().uploadImg(2, "https://a.com/1.png"));
    assertThrows(IllegalArgumentException.class, () -> service.getBasicService().uploadImg(1, " "));
    assertThrows(IllegalArgumentException.class, () -> service.getBasicService().uploadImg(1, (File) null, 10, 10));
    assertThrows(IllegalArgumentException.class, () -> service.getBasicService().uploadQualificationFile(null));
    assertThrows(IllegalArgumentException.class, () -> service.getBasicService().getAddressCode(null));

    service.getBrandService().cancelBrandApply("100\"01", "aud\"it");
    verifyPost("/shop/ec/brand/audit/cancel", "{\"brand_id\":\"100\\\"01\",\"audit_id\":\"aud\\\"it\"}");
    assertThrows(IllegalArgumentException.class, () -> service.getBrandService().cancelBrandApply(" ", "1"));
    assertThrows(IllegalArgumentException.class, () -> service.getBrandService().deleteBrandApply(null));
    assertThrows(IllegalArgumentException.class, () -> service.getBrandService().getBrandApply(""));
    assertThrows(IllegalArgumentException.class, () -> service.getBrandService().addBrandApply(null));
    assertThrows(IllegalArgumentException.class, () -> service.getBrandService().listAllBrand(0, null));

    BrandGrantDetail.GrantLevelInfo lv1 = new BrandGrantDetail.GrantLevelInfo();
    lv1.setGrantCertifications(Collections.singletonList("file_lv1"));
    lv1.setPermanent(true);
    BrandGrantDetail.ContactInfo contact = new BrandGrantDetail.ContactInfo();
    contact.setKey("联系电话");
    contact.setValue("13800138000");
    BrandGrantDetail grantDetail = new BrandGrantDetail();
    grantDetail.setUseSplitGrantInfo(1);
    grantDetail.setGrantInfoLv1(lv1);
    grantDetail.setBrandOwnerIdPhotos(Collections.singletonList("id_photo_secret"));
    grantDetail.setContactInfoList(Collections.singletonList(contact));

    BrandRegisterDetail registerDetail = new BrandRegisterDetail();
    registerDetail.setRegistrant("张三商标人");
    registerDetail.setRegisterNo("REG_SECRET_99");

    BrandApplicationDetail appDetail = new BrandApplicationDetail();
    appDetail.setAcceptanceNo("TM_SECRET_88");

    Brand brand = new Brand();
    brand.setBrandId("10001");
    brand.setRegisterDetail(registerDetail);
    brand.setApplicationDetail(appDetail);
    brand.setGrantDetail(grantDetail);

    String brandJson = JsonUtils.encode(brand);
    assertTrue(brandJson.contains("\"use_split_grant_info\":1"));
    assertTrue(brandJson.contains("\"grant_info_lv1\""));
    assertTrue(brandJson.contains("\"contact_info_list\""));
    assertFalse(brand.toString().contains("13800138000"));
    assertFalse(brand.toString().contains("id_photo_secret"));
    assertFalse(brand.toString().contains("张三商标人"));
    assertFalse(brand.toString().contains("REG_SECRET_99"));
    assertFalse(brand.toString().contains("TM_SECRET_88"));
    roundTrip(brand);

    HttpServer catServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    AtomicReference<String> methodRef = new AtomicReference<>();
    catServer.createContext("/", exchange -> {
      methodRef.set(exchange.getRequestMethod());
      byte[] bytes = "{\"errcode\":0,\"cats\":[],\"cats_v2\":[]}".getBytes(StandardCharsets.UTF_8);
      exchange.sendResponseHeaders(200, bytes.length);
      exchange.getResponseBody().write(bytes);
      exchange.close();
    });
    catServer.start();
    WxStoreServiceImpl tmpStore = new WxStoreServiceImpl();
    try {
      WxStoreDefaultConfigImpl c = new WxStoreDefaultConfigImpl();
      c.setApiHostUrl("http://127.0.0.1:" + catServer.getAddress().getPort());
      c.updateAccessToken("t", 7200);
      tmpStore.setConfig(c);
      CategoryQualificationResponse catRes = tmpStore.getCategoryService().listAllCategory();
      assertTrue(catRes.isSuccess());
      assertEquals(methodRef.get(), "POST");
    } finally {
      catServer.stop(0);
      if (tmpStore.getRequestHttpClient() != null) {
        tmpStore.getRequestHttpClient().close();
      }
    }

    assertThrows(IllegalArgumentException.class,
      () -> service.getCategoryService().listAvailableCategories("1, \"extra\":1"));
    assertThrows(IllegalArgumentException.class, () -> service.getCategoryService().cancelCategoryAudit(" "));
    assertThrows(IllegalArgumentException.class, () -> service.getCategoryService().getAudit(null));

    service.getCategoryService().listAvailableCategories("0");
    verifyPost("/channels/ec/category/availablesoncategories/get", "{\"f_cat_id\":0}");

    BizCatFlowAuditInfo.LicenseField field = new BizCatFlowAuditInfo.LicenseField();
    field.setKey("cert_no");
    field.setValue("SECRET_CERT_NO");
    BizCatFlowAuditInfo.LicenseDetail ld = new BizCatFlowAuditInfo.LicenseDetail();
    ld.setLicenseId(10L);
    ld.setLicenseFieldList(Collections.singletonList(field));
    BizCatFlowAuditInfo.LicenseGroup group = new BizCatFlowAuditInfo.LicenseGroup();
    group.setLicenseGroupId(20L);
    group.setLicense(ld);
    CategoryAuditInfo legacyCatInfo = new CategoryAuditInfo(1L, 2L, 3L, null,
      Collections.singletonList("cert1"), null, null, null, null, null, null,
      "jd", "account_secret", null);
    legacyCatInfo.setLicenseGroupList(Collections.singletonList(group));
    assertTrue(JsonUtils.encode(legacyCatInfo).contains("\"license_group_list\""));
    assertFalse(legacyCatInfo.toString().contains("account_secret"));
    assertFalse(legacyCatInfo.toString().contains("SECRET_CERT_NO"));
  }

  @SuppressWarnings("unchecked")
  private static <T extends Serializable> T roundTrip(T obj) throws Exception {
    ByteArrayOutputStream bos = new ByteArrayOutputStream();
    try (ObjectOutputStream oos = new ObjectOutputStream(bos)) {
      oos.writeObject(obj);
    }
    try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()))) {
      return (T) ois.readObject();
    }
  }
}
