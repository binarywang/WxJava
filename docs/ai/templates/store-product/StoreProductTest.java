package example.wxjava;

import com.binarywang.wxjava.store.api.WxStoreService;
import com.binarywang.wxjava.store.bean.product.SkuInfo;
import com.binarywang.wxjava.store.bean.product.SpuGetResponse;
import com.binarywang.wxjava.store.bean.product.SpuInfo;
import example.wxjava.StoreProductService.Catalog;
import example.wxjava.StoreProductService.Item;
import me.chanjar.weixin.common.error.WxErrorException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testng.annotations.Test;

import java.util.Arrays;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class StoreProductTest {
  private static final String URL = "/wechat/store/items/local/price-difference";
  private static final String ID = "9223372036854775809";
  private static final Item ITEM = new Item("admin", "north", "local", ID, "23", 1);

  private static MockMvc mvc(WxStoreService store, Catalog catalog) {
    when(store.getConfig().getAppid()).thenReturn("north");
    when(catalog.find("admin", "north", "local")).thenReturn(ITEM);
    when(catalog.isCurrent(ITEM)).thenReturn(true);
    return MockMvcBuilders.standaloneSetup(new StoreProductController(new StoreProductService(store, catalog))).build();
  }

  private static SkuInfo sku(String id, Integer cents) {
    SkuInfo sku = new SkuInfo();
    sku.setSkuId(id);
    sku.setOutSkuId("23");
    sku.setMarketPrice(500);
    sku.setSalePrice(cents);
    return sku;
  }

  private static SpuInfo product(String id, SkuInfo... skus) {
    SpuInfo value = new SpuInfo();
    value.setProductId(id);
    value.setSkus(Arrays.asList(skus));
    return value;
  }

  private static SpuGetResponse pair(SpuInfo online, SpuInfo draft) {
    SpuGetResponse response = new SpuGetResponse();
    response.setProduct(online);
    response.setEditProduct(draft);
    return response;
  }

  @Test
  public void comparesSamePlatformSkuAcrossReorderedSnapshotsInCents() throws Exception {
    WxStoreService store = mock(WxStoreService.class, RETURNS_DEEP_STUBS);
    Catalog catalog = mock(Catalog.class);
    MockMvc mvc = mvc(store, catalog);
    SpuInfo online = product(ID, sku("22", 7), sku("23", 105));
    SpuInfo draft = product(ID, sku("23", 99), sku("22", 10));
    when(store.getProductService().getProduct(ID, 3)).thenReturn(pair(online, draft), pair(draft, online), pair(draft, draft));
    for (String delta : new String[]{"-6", "6", "0"}) {
      mvc.perform(get(URL).principal(() -> "admin").param("productId", "42").param("skuId", "22").param("dataType", "1"))
          .andExpect(status().isOk()).andExpect(content().string(delta)).andExpect(header().string("Cache-Control", "no-store"));
    }
    verify(store.getProductService(), times(3)).getProduct(ITEM.productId, 3);
    verify(catalog, times(3)).isCurrent(ITEM);
  }

  @Test
  public void rejectsOtherStoresAndMalformedProductNumbersBeforeCalling() throws Exception {
    WxStoreService store = mock(WxStoreService.class, RETURNS_DEEP_STUBS);
    Catalog catalog = mock(Catalog.class);
    MockMvc mvc = mvc(store, catalog);
    mvc.perform(get(URL)).andExpect(status().isUnauthorized());
    mvc.perform(get(URL).principal(() -> "other")).andExpect(status().isForbidden());
    for (Item wrong : new Item[]{new Item("admin", "south", "local", ID, "23", 1),
        new Item("other", "north", "local", ID, "23", 1), new Item("admin", "north", "other", ID, "23", 1)}) {
      when(catalog.find("admin", "north", "local")).thenReturn(wrong);
      mvc.perform(get(URL).principal(() -> "admin")).andExpect(status().isForbidden());
    }
    for (String id : new String[]{null, "0", "012", "-1", "1.0", "1,2"}) {
      when(catalog.find("admin", "north", "local")).thenReturn(new Item("admin", "north", "local", id, "23", 1));
      mvc.perform(get(URL).principal(() -> "admin")).andExpect(status().isConflict());
    }
    verify(store.getProductService(), never()).getProduct(any(), any());
  }

  @Test
  public void neverSubstitutesMissingAmbiguousOrInvalidPrices() throws Exception {
    WxStoreService store = mock(WxStoreService.class, RETURNS_DEEP_STUBS);
    Catalog catalog = mock(Catalog.class);
    MockMvc mvc = mvc(store, catalog);
    SpuInfo valid = product(ID, sku("23", 1));
    for (SpuInfo bad : new SpuInfo[]{null, new SpuInfo(), product("42", sku("23", 10)), product(ID, sku("22", 10)),
        product(ID, sku("23", 5), sku("23", 6)), product(ID, sku("23", null)), product(ID, sku("23", 0)),
        product(ID, sku("23", 10000001))}) {
      when(store.getProductService().getProduct(ID, 3)).thenReturn(pair(valid, bad), pair(bad, valid));
      for (int i = 0; i < 2; i++) {
        mvc.perform(get(URL).principal(() -> "admin")).andExpect(status().isConflict()).andExpect(content().string(""));
      }
    }
  }

  @Test
  public void withholdsRevokedAndFailedResponses() throws Exception {
    WxStoreService store = mock(WxStoreService.class, RETURNS_DEEP_STUBS);
    Catalog catalog = mock(Catalog.class);
    MockMvc mvc = mvc(store, catalog);
    SpuInfo valid = product(ID, sku("23", 10000000));
    SpuGetResponse failed = pair(valid, valid);
    failed.setErrCode(1);
    failed.setErrMsg("private");
    when(store.getProductService().getProduct(ID, 3)).thenReturn(pair(valid, valid), failed)
        .thenReturn(null).thenThrow(new WxErrorException("private"));
    when(catalog.isCurrent(ITEM)).thenReturn(false);
    mvc.perform(get(URL).principal(() -> "admin")).andExpect(status().isForbidden()).andExpect(content().string(""));
    for (int i = 0; i < 3; i++) {
      mvc.perform(get(URL).principal(() -> "admin")).andExpect(status().isBadGateway()).andExpect(content().string(""));
    }
  }
}
