package me.chanjar.weixin.channel.api.impl;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import me.chanjar.weixin.channel.bean.voucher.LocalProductAuditFreeParam;
import me.chanjar.weixin.channel.bean.voucher.LocalProductCreateResponse;
import me.chanjar.weixin.channel.bean.voucher.LocalProductDetailParam;
import me.chanjar.weixin.channel.bean.voucher.LocalProductDetailResponse;
import me.chanjar.weixin.channel.bean.voucher.LocalProductFields;
import me.chanjar.weixin.channel.bean.voucher.LocalProductListParam;
import me.chanjar.weixin.channel.bean.voucher.LocalProductListResponse;
import me.chanjar.weixin.channel.bean.voucher.LocalProductSku;
import me.chanjar.weixin.channel.bean.voucher.LocalProductUpdateParam;
import me.chanjar.weixin.channel.bean.voucher.LocalProductWriteParam;
import me.chanjar.weixin.channel.config.impl.WxChannelDefaultConfigImpl;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.apache.commons.io.IOUtils;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class WxChannelLocalProductTest {
  private static final String BASE = "/channels/ec/product/locallife/";
  private static final String PRODUCT_ID = "18446744073709551615";
  private static final String SUCCESS = "{\"errcode\":0,\"errmsg\":\"ok\"}";
  private HttpServer server;
  private WxChannelServiceImpl channel;
  private volatile String request;
  private volatile String body;
  private volatile String response;

  @BeforeMethod
  public void start() throws IOException {
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/", exchange -> {
      try {
        body = IOUtils.toString(exchange.getRequestBody(), StandardCharsets.UTF_8);
        request = exchange.getRequestMethod() + " " + exchange.getRequestURI();
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
      } finally {
        exchange.close();
      }
    });
    server.start();
    WxChannelDefaultConfigImpl config = new WxChannelDefaultConfigImpl();
    config.setApiHostUrl("http://127.0.0.1:" + server.getAddress().getPort());
    config.updateAccessToken("offline-token", 7200);
    channel = new WxChannelServiceImpl();
    channel.setConfig(config);
  }

  @AfterMethod(alwaysRun = true)
  public void stop() throws IOException {
    if (server != null) {
      server.stop(0);
    }
    if (channel != null && channel.getRequestHttpClient() != null) {
      channel.getRequestHttpClient().close();
    }
  }

  @Test
  public void shouldCreateProductWithDocumentedFields() throws WxErrorException {
    response = "{\"errcode\":0,\"data\":{\"product_id\":\"" + PRODUCT_ID + "\",\"sku_ids\":[\"sku-1\",\"sku-2\"]}}";
    LocalProductWriteParam<Long> param = new LocalProductWriteParam<>();
    param.setOutProductId("merchant-id");
    param.setProductType(1);
    param.setProductName("测试代金券");
    param.setCategoryId("100");
    param.setBrandId("200");
    param.setHeadImgs(Collections.singletonList("https://example.org/cover.png"));
    param.setProductQuaInfos(qualification(42L));
    LocalProductFields.VerifyPage verifyPage = new LocalProductFields.VerifyPage();
    verifyPage.setAppId("offline-appid");
    verifyPage.setPath("pages/verify?id=1");
    param.setVerifyPage(verifyPage);
    param.setVerifyAtStore(0);
    param.setCodeSourceType(2);
    param.setAttrKvMap(Collections.singletonMap("use_date_rule", "{\"validate_type\":1}"));
    param.setSkus(Arrays.asList(sku(null, 100L), sku(null, 120L)));

    LocalProductCreateResponse result = channel.getVoucherService().addLocalProduct(param);

    verifyPost("add", "{\"out_product_id\":\"merchant-id\",\"product_type\":1,\"product_name\":\"测试代金券\","
      + "\"category_id\":\"100\",\"brand_id\":\"200\",\"head_imgs\":[\"https://example.org/cover.png\"],"
      + "\"product_qua_infos\":{\"qua_id\":42,\"qua_url\":[\"https://example.org/qualification.png\"]},"
      + "\"verify_page\":{\"appid\":\"offline-appid\",\"path\":\"pages/verify?id=1\"},"
      + "\"verify_at_storenumber\":0,\"code_source_type\":2,"
      + "\"attr_kv_map\":{\"use_date_rule\":\"{\\\"validate_type\\\":1}\"},"
      + "\"skus\":[{\"sale_price\":100},{\"sale_price\":120}]}");
    assertEquals(result.getData().getProductId(), PRODUCT_ID);
    assertEquals(result.getData().getSkuIds(), Arrays.asList("sku-1", "sku-2"));
  }

  @Test
  public void shouldListProductsAndPassTheNextKey() throws WxErrorException {
    response = "{\"errcode\":0,\"next_key\":\"page-2\",\"total_num\":2,\"product_ids\":[\"" + PRODUCT_ID + "\"]}";
    LocalProductListParam param = new LocalProductListParam();
    LocalProductListResponse firstPage = channel.getVoucherService().getLocalProductList(param);
    verifyPost("list/get", "{}");
    assertEquals(firstPage.getTotalNum(), Long.valueOf(2));
    assertEquals(firstPage.getProductIds(), Collections.singletonList(PRODUCT_ID));

    param.setNextKey(firstPage.getNextKey());
    param.setPageSize(10);
    param.setStatus(0);
    response = "{\"errcode\":0,\"next_key\":\"\",\"total_num\":2,\"product_ids\":[123]}";
    LocalProductListResponse nextPage = channel.getVoucherService().getLocalProductList(param);
    verifyPost("list/get", "{\"next_key\":\"page-2\",\"page_size\":10,\"status\":0}");
    assertEquals(nextPage.getNextKey(), "");
    assertEquals(nextPage.getProductIds(), Collections.singletonList("123"));
  }

  @Test
  public void shouldDecodeDraftAndOnlineDataIndependently() throws WxErrorException {
    LocalProductDetailParam param = new LocalProductDetailParam();
    param.setProductId(PRODUCT_ID);
    param.setDataType(3);
    response = "{\"errcode\":0,\"online_data\":{\"product_id\":" + PRODUCT_ID + ",\"online_status\":5},"
      + "\"draft_data\":{\"product_id\":\"" + PRODUCT_ID + "\",\"out_product_id\":\"external-id\","
      + "\"product_type\":1,\"product_name\":\"试用券\",\"category_id\":100,\"brand_id\":\"200\","
      + "\"head_imgs\":[\"https://example.org/cover.png\"],\"verify_at_storenumber\":0,\"code_source_type\":1,"
      + "\"verify_page\":{\"appid\":\"offline-appid\",\"path\":\"pages/verify\"},"
      + "\"attr_kv_map\":{\"voucher_amount\":\"100\",\"refund_policy\":1},\"draft_status\":1,"
      + "\"audit_result\":{\"audit_status\":2,\"audit_reason\":\"test-reason\"},"
      + "\"product_qua_infos\":[{\"qua_id\":42,\"qua_url\":[\"https://example.org/qualification.png\"]}],"
      + "\"skus\":[{\"sku_id\":\"sku-1\",\"sale_price\":123,\"stock_num\":21}]}}";

    LocalProductDetailResponse both = channel.getVoucherService().getLocalProduct(param);
    verifyPost("get", "{\"product_id\":\"" + PRODUCT_ID + "\",\"data_type\":3}");
    assertEquals(both.getOnlineData().getProductId(), PRODUCT_ID);
    assertEquals(both.getOnlineData().getOnlineStatus(), Integer.valueOf(5));
    LocalProductDetailResponse.ProductDetail draft = both.getDraftData();
    assertEquals(draft.getCategoryId(), "100");
    assertEquals(draft.getVerifyPage().getAppId(), "offline-appid");
    assertEquals(draft.getVerifyAtStore(), Integer.valueOf(0));
    assertEquals(draft.getAttrKvMap().get("refund_policy"), "1");
    assertEquals(draft.getDraftStatus(), Integer.valueOf(1));
    assertEquals(draft.getAuditResult().getAuditStatus(), Integer.valueOf(2));
    assertEquals(draft.getAuditResult().getAuditReason(), "test-reason");
    assertEquals(draft.getProductQuaInfos().get(0).getQuaId(), "42");
    assertEquals(draft.getSkus().get(0).getSalePrice(), Long.valueOf(123));
    assertEquals(draft.getSkus().get(0).getStockNum(), Long.valueOf(21));

    param.setDataType(2);
    response = "{\"errcode\":0,\"draft_data\":{\"draft_status\":1}}";
    assertNull(channel.getVoucherService().getLocalProduct(param).getOnlineData());
    verifyPost("get", "{\"product_id\":\"" + PRODUCT_ID + "\",\"data_type\":2}");
  }

  @Test
  public void shouldUpdateSalePriceWithoutReview() throws WxErrorException {
    response = SUCCESS;
    LocalProductAuditFreeParam param = new LocalProductAuditFreeParam();
    param.setProductId(PRODUCT_ID);
    param.setSkus(Collections.singletonList(sku("sku-1", 90L)));

    assertTrue(channel.getVoucherService().updateLocalProductAuditFree(param).isSuccess());
    verifyPost("auditfree", "{\"product_id\":\"" + PRODUCT_ID + "\",\"skus\":[{\"sku_id\":\"sku-1\",\"sale_price\":90}]}");
  }

  @Test
  public void shouldUpdateProductWithStringQualificationId() throws WxErrorException {
    response = SUCCESS;
    LocalProductUpdateParam param = new LocalProductUpdateParam();
    param.setProductId(PRODUCT_ID);
    param.setProductType(1);
    param.setProductName("更新后的券");
    param.setCategoryId("100");
    param.setBrandId("200");
    param.setHeadImgs(Collections.singletonList("https://example.org/cover.png"));
    param.setProductQuaInfos(qualification("42"));
    param.setCodeSourceType(1);
    param.setAttrKvMap(Collections.singletonMap("voucher_amount", "100"));
    param.setSkus(Collections.singletonList(sku("sku-1", 80L)));

    assertTrue(channel.getVoucherService().updateLocalProduct(param).isSuccess());
    verifyPost("update", "{\"product_id\":\"" + PRODUCT_ID + "\",\"product_type\":1,\"product_name\":\"更新后的券\","
      + "\"category_id\":\"100\",\"brand_id\":\"200\",\"head_imgs\":[\"https://example.org/cover.png\"],"
      + "\"product_qua_infos\":{\"qua_id\":\"42\",\"qua_url\":[\"https://example.org/qualification.png\"]},"
      + "\"code_source_type\":1,\"attr_kv_map\":{\"voucher_amount\":\"100\"},"
      + "\"skus\":[{\"sku_id\":\"sku-1\",\"sale_price\":80}]}");
  }

  @Test
  public void shouldPropagateProductErrorCode() {
    response = "{\"errcode\":10020065,\"errmsg\":\"product not found\"}";
    LocalProductDetailParam param = new LocalProductDetailParam();
    param.setProductId(PRODUCT_ID);
    WxErrorException failure = expectThrows(WxErrorException.class, () -> channel.getVoucherService().getLocalProduct(param));
    assertEquals(failure.getError().getErrorCode(), 10020065);
  }

  private static LocalProductSku sku(String skuId, long salePrice) {
    LocalProductSku sku = new LocalProductSku();
    sku.setSkuId(skuId);
    sku.setSalePrice(salePrice);
    return sku;
  }

  private static <T> LocalProductFields.Qualification<T> qualification(T id) {
    LocalProductFields.Qualification<T> result = new LocalProductFields.Qualification<>();
    result.setQuaId(id);
    result.setQuaUrls(Collections.singletonList("https://example.org/qualification.png"));
    return result;
  }

  private void verifyPost(String path, String expectedJson) {
    assertEquals(request, "POST " + BASE + path + "?access_token=offline-token");
    assertEquals(GsonParser.parse(body), GsonParser.parse(expectedJson));
  }
}
