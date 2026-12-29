package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.bean.product.stock.StockBatchV2Response;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

/**
 * 批量获取商品全量库存单元测试.
 */
public class WxStoreProductStockBatchV2Test extends WxStoreJsonRequestTestSupport {

  @Test
  public void testBatchGetStockV2() throws Exception {
    response = "{\"errcode\":0,\"errmsg\":\"ok\",\"data\":{\"spu_stock_list\":[{"
      + "\"product_id\":\"10000017524246\",\"stock_status\":1,"
      + "\"total_sku_stock\":[{\"sku_id\":\"1000000001\",\"normal_stock_num\":99,\"limited_discount_stock_num\":0,"
      + "\"warehouse_stocks\":[{\"out_warehouse_id\":\"test1\",\"num\":20,\"lock_stock\":2}],\"finder_total_num\":5,\"exclusive_num\":0,\"total_stock_num\":119}],"
      + "\"stock_type_list\":[{\"stock_type\":0,\"stock_type_id\":\"\",\"sku_stock\":[{\"sku_id\":\"1000000001\",\"normal_stock_num\":99,\"total_stock_num\":119}]}]"
      + "}]}}";

    StockBatchV2Response result = service.getProductStockService()
      .batchGetStockV2(Collections.singletonList("10000017524246"));

    verifyPost("/channels/ec/product/stock/batchgetv2", "{\"product_id\":[\"10000017524246\"]}");
    assertTrue(result.isSuccess());
    assertNotNull(result.getData());
    StockBatchV2Response.SpuStock spuStock = result.getData().getSpuStockList().get(0);
    assertEquals(spuStock.getProductId(), "10000017524246");
    assertEquals(spuStock.getStockStatus(), Integer.valueOf(1));
    assertEquals(spuStock.getTotalSkuStock().get(0).getTotalStockNum(), Long.valueOf(119L));
    assertEquals(spuStock.getTotalSkuStock().get(0).getWarehouseStocks().get(0).getOutWarehouseId(), "test1");
    assertEquals(spuStock.getTotalSkuStock().get(0).getWarehouseStocks().get(0).getLockStock(), Long.valueOf(2L));
    assertEquals(spuStock.getStockTypeList().get(0).getStockType(), Integer.valueOf(0));
    assertEquals(spuStock.getStockTypeList().get(0).getSkuStock().get(0).getNormalStockNum(), Long.valueOf(99L));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectsEmptyProductIds() throws Exception {
    service.getProductStockService().batchGetStockV2(Collections.emptyList());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectsBlankProductId() throws Exception {
    service.getProductStockService().batchGetStockV2(Arrays.asList("100", " "));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectsMoreThanFiftyProductIds() throws Exception {
    List<String> ids = new ArrayList<>();
    for (int i = 0; i < 51; i++) {
      ids.add(String.valueOf(i + 1));
    }
    service.getProductStockService().batchGetStockV2(ids);
  }
}
