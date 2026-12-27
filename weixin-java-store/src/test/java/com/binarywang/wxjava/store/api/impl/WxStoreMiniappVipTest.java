package com.binarywang.wxjava.store.api.impl;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

import com.binarywang.wxjava.store.bean.vip.MiniappVipInfo;
import com.binarywang.wxjava.store.bean.vip.MiniappVipInfoResponse;
import com.binarywang.wxjava.store.bean.vip.MiniappVipListResponse;
import java.util.Collections;
import me.chanjar.weixin.common.error.WxErrorException;
import org.testng.annotations.Test;

public class WxStoreMiniappVipTest extends WxStoreJsonRequestTestSupport {
  private static final String ID = "offline-openid";
  private static final String USER_REQUEST = "{\"wxa_openid\":\"" + ID + "\"}";

  @Override
  protected String accessToken() {
    return "offline-miniapp-token";
  }

  @Test
  public void addsMiniappMemberWithSessionAndCanonicalField() throws WxErrorException {
    MiniappVipInfo info = new MiniappVipInfo();
    info.setIdentity("Lv.1");
    info.setOuterUserId("member-id");

    assertTrue(service.getVipService().addMiniappVip("offline-session", ID, info).isSuccess());
    verifyPost("/wxa/vip/user/info/add", "{\"session_id\":\"offline-session\",\"wxa_openid\":\"" + ID + "\","
      + "\"info\":{\"identity\":\"Lv.1\",\"outer_userid\":\"member-id\"}}");
    assertFalse(info.toString().contains("member-id"));
  }

  @Test
  public void updatesWithoutSessionOrUnspecifiedOptionalField() throws WxErrorException {
    MiniappVipInfo info = new MiniappVipInfo();
    info.setIdentity("Lv.2");

    assertTrue(service.getVipService().updateMiniappVip(ID, info).isSuccess());
    verifyPost("/wxa/vip/user/info/update", "{\"wxa_openid\":\"" + ID + "\",\"info\":{\"identity\":\"Lv.2\"}}");
  }

  @Test
  public void getsMembershipAndRelatedShops() throws WxErrorException {
    response = "{\"errcode\":0,\"info\":{\"identity\":\"Lv.1\",\"outer_userid\":\"member-id\","
      + "\"related_shop_appid\":[\"offline-shop\"]}}";

    MiniappVipInfoResponse.Member info = service.getVipService().getMiniappVip(ID).getInfo();

    verifyPost("/wxa/vip/user/info/get", USER_REQUEST);
    assertEquals(info.getIdentity(), "Lv.1");
    assertEquals(info.getOuterUserId(), "member-id");
    assertEquals(info.getRelatedShopAppIds(), Collections.singletonList("offline-shop"));
  }

  @Test
  public void readsBothDocumentedMembershipIdSpellings() throws WxErrorException {
    response = "{\"errcode\":0,\"list\":[{\"wxa_openid\":\"" + ID + "\",\"out_userid\":\"first-member\","
      + "\"identity\":\"Lv.1\",\"related_shop_appid\":[\"offline-shop\"]},{\"outer_userid\":\"second-member\"}]}";

    MiniappVipListResponse result = service.getVipService().listMiniappVips(0, 10);

    verifyPost("/wxa/vip/user/list/get", "{\"offset\":0,\"limit\":10}");
    assertEquals(result.getList().get(0).getOpenId(), ID);
    assertEquals(result.getList().get(0).getOuterUserId(), "first-member");
    assertEquals(result.getList().get(0).getRelatedShopAppIds(), Collections.singletonList("offline-shop"));
    assertEquals(result.getList().get(1).getOuterUserId(), "second-member");
    assertFalse(result.toString().contains(ID));
  }

  @Test
  public void deletesMemberAndPreservesErrorCodeWithoutMemberData() throws WxErrorException {
    assertTrue(service.getVipService().deleteMiniappVip(ID).isSuccess());
    verifyPost("/wxa/vip/user/info/delete", USER_REQUEST);

    response = "{\"errcode\":40097,\"errmsg\":\"user " + ID + "\"}";
    WxErrorException error = expectThrows(WxErrorException.class, () -> service.getVipService().deleteMiniappVip(ID));
    assertEquals(error.getError().getErrorCode(), 40097);
    assertFalse(error.getMessage().contains(ID));
    assertNull(error.getCause());
  }

  @Test
  public void listsRelatedShopsUsingEmptyObject() throws WxErrorException {
    response = "{\"errcode\":0,\"list\":[{\"shop_appid\":\"offline-shop\"}]}";

    assertEquals(service.getVipService().listMiniappVipShops().getList().get(0).getShopAppId(), "offline-shop");
    verifyPost("/wxa/vip/shop/list/get", "{}");
  }
}
