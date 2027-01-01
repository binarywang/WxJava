package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.bean.product.AfterSaleInfo;
import com.binarywang.wxjava.store.bean.product.SkuStockBatchParam;
import com.binarywang.wxjava.store.bean.product.SkuStockBatchResponse;
import com.binarywang.wxjava.store.bean.product.SpuFastInfo;
import com.binarywang.wxjava.store.util.JsonUtils;
import java.util.Collections;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertThrows;
import static org.testng.Assert.assertTrue;

/**
 * 微信小店商品与库存（Audit3 子域 1）回归测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxStoreProductAndStockAudit3Test extends WxStoreJsonRequestTestSupport {

  @Test
  public void testProductIdJsonSafetyAndSpuFastInfoExtensions() throws Exception {
    response = "{\"errcode\":0,\"product\":{}}";
    service.getProductService().getProduct("123456", 1);
    verifyPost("/channels/ec/product/get", "{\"product_id\":123456,\"data_type\":1}");

    response = "{\"errcode\":0}";
    service.getProductService().deleteProduct("100\"01");
    verifyPost("/channels/ec/product/delete", "{\"product_id\":\"100\\\"01\"}");

    assertThrows(IllegalArgumentException.class, () -> service.getProductService().getProduct(null, 1));
    assertThrows(IllegalArgumentException.class, () -> service.getProductService().deleteProduct(" "));
    assertThrows(IllegalArgumentException.class, () -> service.getProductService().getProductH5Url(" "));
    assertThrows(IllegalArgumentException.class, () -> service.getProductService().cancelTimingSale(""));
    assertThrows(IllegalArgumentException.class, () -> service.getProductService().updateProductAuditFree(null));

    SpuFastInfo fastInfo = new SpuFastInfo();
    fastInfo.setProductId("10001");
    fastInfo.setHideInWindow(1);
    AfterSaleInfo afterSale = new AfterSaleInfo();
    afterSale.setAfterSaleAddressId(9988L);
    fastInfo.setAfterSaleInfo(afterSale);
    String json = JsonUtils.encode(fastInfo);
    assertTrue(json.contains("\"hide_in_window\":1"));
    assertTrue(json.contains("\"after_sale_address_id\":9988"));
    assertTrue(service.getProductService().updateProductAuditFree(fastInfo).isSuccess());
  }

  @Test
  public void testProductStockSafetyAndBatchGetStockWithStockType() throws Exception {
    service.getProductStockService().getSkuStock("10\"01", "sk\"02");
    verifyPost("/channels/ec/product/stock/get", "{\"product_id\":\"10\\\"01\",\"sku_id\":\"sk\\\"02\"}");
    assertThrows(IllegalArgumentException.class, () -> service.getProductStockService().getSkuStock(" ", "sk"));
    assertThrows(IllegalArgumentException.class, () -> service.getProductStockService().updateStock("1", "", 1, 1));

    // 原 1 参构造器向后兼容
    SkuStockBatchParam legacyParam = new SkuStockBatchParam(Collections.singletonList("10001"));
    assertEquals(legacyParam.getProductIds().size(), 1);

    SkuStockBatchParam param = new SkuStockBatchParam(Collections.singletonList("10001"), 1, "finder_001", null);
    response = "{\"errcode\":0,\"data\":{\"spu_stock_list\":[]}}";
    SkuStockBatchResponse res = service.getProductStockService().batchGetSkuStock(param);
    assertTrue(res.isSuccess());
    verifyPost("/channels/ec/product/stock/batchget",
      "{\"product_id\":[\"10001\"],\"stock_type\":1,\"finder_id\":\"finder_001\"}");

    SkuStockBatchParam invalid = new SkuStockBatchParam(Collections.singletonList("10001"), 1, " ", null);
    assertThrows(IllegalArgumentException.class, () -> service.getProductStockService().batchGetSkuStock(invalid));

    // P2: 非0/1库存类型必须传stockTypeId
    SkuStockBatchParam invalidType2 = new SkuStockBatchParam(Collections.singletonList("10001"), 2, null, " ");
    assertThrows(IllegalArgumentException.class, () -> service.getProductStockService().batchGetSkuStock(invalidType2));
    SkuStockBatchParam validType2 = new SkuStockBatchParam(Collections.singletonList("10001"), 2, null, "type_id_02");
    assertTrue(service.getProductStockService().batchGetSkuStock(validType2).isSuccess());
    verifyPost("/channels/ec/product/stock/batchget",
      "{\"product_id\":[\"10001\"],\"stock_type\":2,\"stock_type_id\":\"type_id_02\"}");
  }
}
