package example;

import com.binarywang.wxjava.store.api.WxStoreProductService;
import com.binarywang.wxjava.store.api.impl.BaseWxStoreServiceImpl;
import com.binarywang.wxjava.store.api.impl.WxStoreProductServiceImpl;
import me.chanjar.weixin.common.error.WxErrorException;

import static com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants.Spu.SPU_GET_URL;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public final class ShopProductAcceptance {
  private static final String ID = "9223372036854775809";
  private final BaseWxStoreServiceImpl<?, ?> wx = mock(BaseWxStoreServiceImpl.class, RETURNS_DEEP_STUBS);
  private final CatalogItems items;
  private final WxErrorException timeout = new WxErrorException("mock");
  private String response;
  private int calls;

  private ShopProductAcceptance(String app, String id, String sku) throws WxErrorException {
    items = new CatalogItems(app, id, sku);
    when(wx.getConfig().getAppid()).thenReturn(app);
    when(wx.getProductService()).thenReturn(new WxStoreProductServiceImpl(wx));
    when(wx.post(anyString(), anyString())).thenAnswer(call -> {
      calls++;
      assertEquals(items.reads, calls);
      assertEquals((String) call.getArgument(0), SPU_GET_URL);
      // 超出 long 范围的商品 ID 用字符串传输，普通 ID 仍用数字。
      String expectedId = ID.equals(id) ? "\"" + id + "\"" : id;
      assertEquals((String) call.getArgument(1), "{\"product_id\":" + expectedId + ",\"data_type\":3}");
      if (response == null) {
        throw timeout;
      }
      return response;
    });
  }

  private ShopProductAcceptance() throws WxErrorException {
    this("north", ID, "23");
  }

  private static String sku(String id, Integer cents) {
    return "{\"sku_id\":\"" + id + "\",\"out_sku_id\":\"23\",\"market_price\":88,\"sale_price\":" + cents + "}";
  }

  private static String product(String id, String skus) {
    return "{\"product_id\":" + id + ",\"skus\":[" + skus + "]}";
  }

  private static String both(String online, String draft) {
    return "{\"errcode\":0,\"product\":" + online + ",\"edit_product\":" + draft + "}";
  }

  private void deny(String app, String user, String local, int reads) throws WxErrorException {
    when(wx.getConfig().getAppid()).thenReturn(app);
    assertNull(ShopProductAdapter.difference(wx, items, user, local));
    assertEquals(items.reads, reads);
    assertEquals(calls, 0);
  }

  private Integer compare(String json) throws WxErrorException {
    response = json;
    return ShopProductAdapter.difference(wx, items, "admin", "local");
  }

  private void check(String json, Integer expected) throws WxErrorException {
    int before = calls;
    assertEquals(compare(json), expected);
    assertEquals(calls, before + 1);
    assertEquals(items.reads, calls);
  }

  public static void main(String[] args) throws Exception {
    for (String blank : new String[]{null, "", "  "}) {
      new ShopProductAcceptance().deny(blank, "admin", "local", 0);
      new ShopProductAcceptance().deny("north", blank, "local", 0);
      new ShopProductAcceptance().deny("north", "admin", blank, 0);
      new ShopProductAcceptance("north", ID, blank).deny("north", "admin", "local", 1);
    }
    for (String id : new String[]{null, "", "0", "01", "-1", "2.5", " 4", "abc"}) {
      new ShopProductAcceptance("north", id, "23").deny("north", "admin", "local", 1);
    }
    new ShopProductAcceptance().deny("other", "admin", "local", 1);
    new ShopProductAcceptance().deny("north", "other", "local", 1);
    new ShopProductAcceptance().deny("north", "admin", "other", 1);
    ShopProductAcceptance test = new ShopProductAcceptance();
    String target = sku("23", 105);
    String other = sku("123", 77);
    String online = product(ID, "null," + other + "," + target);
    String draft = product(ID, sku("23", 99) + "," + other);
    String valid = both(online, draft);
    test.check(valid, -6);
    test.check(both(draft, online), 6);
    test.check(both(online, online), 0);
    new ShopProductAcceptance("south", "1", "42").check(
        both(product("1", sku("42", 1)), product("1", sku("42", 10000000))), 9999999);
    for (String bad : new String[]{"null", "{}", product("2", target), product(ID, ""), product(ID, other),
        product(ID, target + "," + target), product(ID, sku("23", null)), product(ID, sku("23", 0)),
        product(ID, sku("23", 10000001)), product(ID, sku("23", null) + "," + target)}) {
      test.check(both(bad, draft), null);
      test.check(both(online, bad), null);
    }
    test.check("", null);
    test.check(valid.replace("errcode\":0", "errcode\":1"), null);
    assertSame(expectThrows(WxErrorException.class, () -> test.compare(null)), test.timeout);
    assertEquals(test.calls, test.items.reads);
    ShopProductAcceptance missing = new ShopProductAcceptance();
    WxStoreProductService api = mock(WxStoreProductService.class);
    when(missing.wx.getProductService()).thenReturn(api);
    assertNull(missing.compare(valid));
    verify(api).getProduct(ID, 3);
    missing.items.failure = new IllegalStateException("mock");
    assertSame(expectThrows(IllegalStateException.class, () -> missing.compare(valid)), missing.items.failure);
    verifyNoMoreInteractions(api);
  }
}
