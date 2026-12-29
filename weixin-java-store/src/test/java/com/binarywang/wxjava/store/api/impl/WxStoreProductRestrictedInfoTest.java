package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.bean.product.ProductRestrictedInfoResponse;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

/**
 * 获取商品受限场景信息单元测试.
 */
public class WxStoreProductRestrictedInfoTest extends WxStoreJsonRequestTestSupport {

  @Test
  public void testGetProductRestrictedInfo() throws Exception {
    response = "{\"errcode\":0,\"errmsg\":\"ok\",\"data\":{\"restricted_info_list\":["
      + "{\"product_id\":100000001,\"scene_info\":[{\"scene\":3,\"source\":5},{\"scene\":4,\"source\":5},{\"scene\":8,\"source\":5}]}"
      + "]}}";

    ProductRestrictedInfoResponse result = service.getProductService()
      .getProductRestrictedInfo(Arrays.asList(100000001L, 100000002L));

    verifyPost("/channels/ec/product/getproductrestrictedinfo",
      "{\"product_ids\":[100000001,100000002]}");
    assertTrue(result.isSuccess());
    assertNotNull(result.getData());
    assertEquals(result.getData().getRestrictedInfoList().size(), 1);
    ProductRestrictedInfoResponse.RestrictedInfo info = result.getData().getRestrictedInfoList().get(0);
    assertEquals(info.getProductId(), Long.valueOf(100000001L));
    assertEquals(info.getSceneInfo().size(), 3);
    assertEquals(info.getSceneInfo().get(0).getScene(), Integer.valueOf(3));
    assertEquals(info.getSceneInfo().get(0).getSource(), Integer.valueOf(5));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectsEmptyProductIds() throws Exception {
    service.getProductService().getProductRestrictedInfo(Collections.emptyList());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectsMoreThanFiftyProductIds() throws Exception {
    List<Long> ids = new ArrayList<>();
    for (long i = 1; i <= 51; i++) {
      ids.add(i);
    }
    service.getProductService().getProductRestrictedInfo(ids);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void testRejectsInvalidProductIdElement() throws Exception {
    service.getProductService().getProductRestrictedInfo(Arrays.asList(100L, 0L));
  }
}
