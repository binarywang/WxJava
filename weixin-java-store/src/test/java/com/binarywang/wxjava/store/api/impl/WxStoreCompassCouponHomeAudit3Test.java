package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.bean.favorite.FavoriteCountResponse;
import com.binarywang.wxjava.store.bean.home.background.BackgroundApplyResponse;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertThrows;
import static org.testng.Assert.assertTrue;

/**
 * 微信小店罗盘、优惠券、收藏与主页（Audit3 子域 2）回归测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxStoreCompassCouponHomeAudit3Test extends WxStoreJsonRequestTestSupport {

  @Test
  public void testCompassCouponFavoriteAndHomePageSafety() throws Exception {
    assertThrows(IllegalArgumentException.class, () -> service.getCompassShopService().getShopOverall(" "));
    assertThrows(IllegalArgumentException.class, () -> service.getCompassShopService().getFinderProductList("20250101", ""));
    assertThrows(IllegalArgumentException.class, () -> service.getCompassShopService().getShopSaleProfileData("20250101", null));

    assertThrows(IllegalArgumentException.class, () -> service.getCouponService().createCoupon(null));
    assertThrows(IllegalArgumentException.class, () -> service.getCouponService().updateCouponStatus(" ", 2));
    assertThrows(IllegalArgumentException.class, () -> service.getCouponService().updateCouponStatus("c1", null));
    assertThrows(IllegalArgumentException.class, () -> service.getCouponService().getCoupon(" "));
    assertThrows(IllegalArgumentException.class, () -> service.getCouponService().getCouponList(null));

    response = "{\"errcode\":0,\"favorite_count\":128}";
    FavoriteCountResponse favRes = service.getFavoriteService().getFavoriteCount();
    assertTrue(favRes.isSuccess());
    verifyPost("/channels/ec/favorites/count/get", "{}");

    response = "{\"errcode\":0,\"apply_id\":101}";
    BackgroundApplyResponse bgRes = service.getHomePageService().applyBackground("https://mmecimage.cn/p/a\"b");
    assertEquals(bgRes.getApplyId(), Integer.valueOf(101));
    verifyPost("/channels/ec/basics/homepage/background/apply/submit", "{\"img_url\":\"https://mmecimage.cn/p/a\\\"b\"}");

    response = "{\"errcode\":0}";
    assertTrue(service.getHomePageService().cancelBackground(101).isSuccess());
    verifyPost("/channels/ec/basics/homepage/background/apply/cancel", "{\"apply_id\":101}");
    assertTrue(service.getHomePageService().cancelBanner(202).isSuccess());
    verifyPost("/channels/ec/basics/homepage/banner/apply/cancel", "{\"apply_id\":202}");
    assertTrue(service.getHomePageService().removeBackground().isSuccess());
    verifyPost("/channels/ec/basics/homepage/background/remove", "{}");
    assertTrue(service.getHomePageService().removeBanner().isSuccess());
    verifyPost("/channels/ec/basics/homepage/banner/remove", "{}");

    assertThrows(IllegalArgumentException.class, () -> service.getHomePageService().applyBackground(" "));
    assertThrows(IllegalArgumentException.class, () -> service.getHomePageService().cancelBackground(null));
    assertThrows(IllegalArgumentException.class, () -> service.getHomePageService().cancelBanner(null));
    assertThrows(IllegalArgumentException.class, () -> service.getHomePageService().hideWindowProduct(" ", 1));
    assertThrows(IllegalArgumentException.class, () -> service.getHomePageService().topWindowProduct("p1", null));
  }
}
