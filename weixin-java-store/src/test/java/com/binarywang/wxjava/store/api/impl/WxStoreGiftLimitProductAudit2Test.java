package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.api.WxStoreGiftService;
import com.binarywang.wxjava.store.api.WxStoreProductService;
import com.binarywang.wxjava.store.bean.base.AttrInfo;
import com.binarywang.wxjava.store.bean.product.AddProductThirdPartySourceParam;
import com.binarywang.wxjava.store.bean.product.GiftActivityInfo;
import com.binarywang.wxjava.store.bean.product.SetProductAsGiftParam;
import com.binarywang.wxjava.store.bean.product.SpuInfo;
import com.binarywang.wxjava.store.util.JsonUtils;
import java.util.Arrays;
import java.util.Collections;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertThrows;
import static org.testng.Assert.assertTrue;

/**
 * 微信小店赠品、买赠活动、限时抢购与商品（Audit2 子域 4）回归测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxStoreGiftLimitProductAudit2Test extends WxStoreJsonRequestTestSupport {

  @Test
  public void testGiftActivityAndSpuExtensions() throws Exception {
    WxStoreGiftService giftService = service.getGiftService();
    WxStoreProductService productService = service.getProductService();

    SetProductAsGiftParam.GiftSku sku = new SetProductAsGiftParam.GiftSku("sku1", 10);
    assertTrue(giftService.setProductAsGift("p100", Collections.singletonList(sku)).isSuccess());
    verifyPost("/channels/ec/product/gift/onsale/set",
      "{\"product_id\":\"p100\",\"skus\":[{\"sku_id\":\"sku1\",\"stock_num\":10}]}");
    assertTrue(productService.setProductAsGift("p100", Collections.singletonList(sku)).isSuccess());
    assertThrows(IllegalArgumentException.class, () -> giftService.setProductAsGift(" ", Collections.singletonList(sku)));
    assertThrows(IllegalArgumentException.class, () -> giftService.setProductAsGift("p100", Collections.emptyList()));

    GiftActivityInfo.Detail detail = new GiftActivityInfo.Detail();
    detail.setShowScene(0);
    detail.setActivityType(2);
    detail.setThresholdType(1);
    detail.setThresholdMoney(10000L);
    detail.setThresholdProductNum(3);
    GiftActivityInfo actInfo = new GiftActivityInfo();
    actInfo.setTitle("满赠活动");
    actInfo.setDetail(detail);
    String actJson = JsonUtils.encode(actInfo);
    assertTrue(actJson.contains("\"activity_type\":2"));
    assertTrue(actJson.contains("\"threshold_money\":10000"));
    assertTrue(actJson.contains("\"threshold_product_num\":3"));

    AttrInfo legacyAttr = new AttrInfo("颜色", "红色");
    assertEquals(legacyAttr.getKey(), "颜色");
    AttrInfo.AttrValueDetail vd = new AttrInfo.AttrValueDetail(0L, "棉", "80");
    AttrInfo richAttr = new AttrInfo();
    richAttr.setAttrId(1001L);
    richAttr.setAttrValueIdList(Arrays.asList(1L, 2L));
    richAttr.setValueDetailList(Collections.singletonList(vd));
    richAttr.setInputForm(1);
    String attrJson = JsonUtils.encode(richAttr);
    assertTrue(attrJson.contains("\"attr_id\":1001"));
    assertTrue(attrJson.contains("\"value_detail_list\""));
    assertTrue(attrJson.contains("\"percent\":\"80\""));

    SpuInfo spu = new SpuInfo();
    spu.setHideInWindow(1);
    spu.setVerticalHeadImgs(Collections.singletonList("https://img/v.jpg"));
    spu.setWhiteBgImgs(Collections.singletonList("https://img/w.jpg"));
    SpuInfo.HeadVideo hv = new SpuInfo.HeadVideo();
    hv.setVideoUrl("https://vid/1.mp4");
    spu.setHeadVideos(hv);
    String spuJson = JsonUtils.encode(spu);
    assertTrue(spuJson.contains("\"hide_in_window\":1"));
    assertTrue(spuJson.contains("\"head_videos\":{\"video_url\":\"https://vid/1.mp4\"}"));

    assertThrows(IllegalArgumentException.class, () -> service.getLimitedDiscountService().stopLimitTask(" "));
    assertThrows(IllegalArgumentException.class, () -> service.getLimitedDiscountService().deleteLimitTask(null));
    assertThrows(IllegalArgumentException.class,
      () -> productService.addProductThirdPartySource(new AddProductThirdPartySourceParam()));
    assertNotNull(GsonParser.parse(spuJson));
  }
}
