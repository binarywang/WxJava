import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.WxMaUserService;
import cn.binarywang.wx.miniapp.api.impl.WxMaServiceImpl;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import cn.binarywang.wx.miniapp.config.impl.WxMaDefaultConfigImpl;
import cn.binarywang.wx.miniapp.util.WxMaConfigHolder;
import com.binarywang.spring.starter.wxjava.miniapp.configuration.services.WxMaInMemoryConfiguration;
import com.binarywang.spring.starter.wxjava.miniapp.properties.WxMaMultiProperties;
import com.binarywang.spring.starter.wxjava.miniapp.properties.WxMaSingleProperties;
import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServices;
import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServicesImpl;
import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServicesSharedImpl;
import com.binarywang.wxjava.store.api.WxStoreService;
import com.binarywang.wxjava.store.bean.product.SkuInfo;
import com.binarywang.wxjava.store.bean.product.SpuGetResponse;
import com.binarywang.wxjava.store.bean.product.SpuInfo;
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderV3Result;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.service.WxPayService;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpMenuService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.impl.WxMpServiceImpl;
import me.chanjar.weixin.mp.api.impl.WxMpSubscribeMsgServiceImpl;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu;
import me.chanjar.weixin.mp.config.WxMpConfigStorage;
import me.chanjar.weixin.mp.config.impl.WxMpDefaultConfigImpl;
import me.chanjar.weixin.mp.util.WxMpConfigStorageHolder;
import me.chanjar.weixin.open.api.WxOpenService;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static me.chanjar.weixin.mp.enums.WxMpApiUrl.SubscribeMsg.SEND_SUBSCRIBE_MESSAGE_URL;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class BusinessScenariosTest {
  @Test
  public void mpSubscriptionSerializesTemplateAndReturnsMessageId() throws Exception {
    WxMpService mp = mock(WxMpService.class);
    when(mp.getSubscribeMsgService()).thenReturn(new WxMpSubscribeMsgServiceImpl(mp));
    when(mp.post(eq(SEND_SUBSCRIBE_MESSAGE_URL), anyString()))
        .thenReturn("{\"errcode\":0,\"msgid\":1234567890123456789}", "{\"errcode\":40003,\"errmsg\":\"mock\"}");
    Map<String, String> fields = Collections.singletonMap("thing1", "已备货");
    assertEquals(MpSubscribe.send(mp, "recipient", "approved", fields), "1234567890123456789");
    ArgumentCaptor<String> request = ArgumentCaptor.forClass(String.class);
    verify(mp).post(eq(SEND_SUBSCRIBE_MESSAGE_URL), request.capture());
    JsonObject body = new Gson().fromJson(request.getValue(), JsonObject.class);
    assertEquals(body.get("touser").getAsString(), "recipient");
    assertEquals(body.get("template_id").getAsString(), "approved");
    JsonObject data = body.getAsJsonObject("data");
    assertEquals(data.size(), 1);
    assertEquals(data.getAsJsonObject("thing1").get("value").getAsString(), "已备货");
    WxErrorException error = expectThrows(WxErrorException.class,
        () -> MpSubscribe.send(mp, "recipient", "approved", fields));
    assertEquals(error.getError().getErrorCode(), 40003);
  }

  @Test
  public void channelSpecificResults() throws Exception {
    WxPayService pay = mock(WxPayService.class);
    WxPayUnifiedOrderV3Request nativeOrder = new WxPayUnifiedOrderV3Request();
    WxPayUnifiedOrderV3Request h5 = new WxPayUnifiedOrderV3Request();
    WxPayUnifiedOrderV3Request app = new WxPayUnifiedOrderV3Request();
    WxPayUnifiedOrderV3Result result = new WxPayUnifiedOrderV3Result();
    result.setCodeUrl("qr");
    result.setH5Url("redirect");
    when(pay.createOrderV3(TradeTypeEnum.NATIVE, nativeOrder))
        .thenReturn(result.getPayInfo(TradeTypeEnum.NATIVE, null, null, null));
    when(pay.createOrderV3(TradeTypeEnum.H5, h5))
        .thenReturn(result.getPayInfo(TradeTypeEnum.H5, null, null, null));
    WxPayUnifiedOrderV3Result.AppResult params = mock(WxPayUnifiedOrderV3Result.AppResult.class);
    when(pay.createOrderV3(TradeTypeEnum.APP, app)).thenReturn(params);
    assertEquals(PayNative.create(pay, nativeOrder), "qr");
    assertEquals(PayH5.create(pay, h5, "192.0.2.1", "Wap"), "redirect");
    assertEquals(h5.getSceneInfo().getPayerClientIp(), "192.0.2.1");
    assertEquals(h5.getSceneInfo().getH5Info().getType(), "Wap");
    assertSame(PayApp.create(pay, app), params);
  }

  @Test
  public void multiStarterRequiresDistinctAppIds() {
    WxMaMultiProperties properties = new WxMaMultiProperties();
    for (String tenant : new String[]{"north", "south"}) {
      WxMaSingleProperties app = new WxMaSingleProperties();
      app.setAppId("same-app");
      properties.getApps().put(tenant, app);
    }
    WxMaInMemoryConfiguration starter = new WxMaInMemoryConfiguration(properties);
    RuntimeException failure = expectThrows(RuntimeException.class, starter::wxMaMultiServices);
    assertTrue(failure.getMessage().contains("appId"));
  }

  @Test
  public void rejectBlankTenantAndCodeBeforeSelection() {
    WxMaMultiServices tenants = mock(WxMaMultiServices.class);
    for (String blank : new String[]{null, "", " ", "\t", "\u3000"}) {
      WxMaConfigHolder.set("previous");
      expectThrows(IllegalArgumentException.class, () -> MultiTenant.login(tenants, blank, "code"));
      assertEquals(WxMaConfigHolder.get(), "default");
      WxMaConfigHolder.set("previous");
      expectThrows(IllegalArgumentException.class, () -> MultiTenant.login(tenants, "north", blank));
      assertEquals(WxMaConfigHolder.get(), "default");
    }
    verifyNoInteractions(tenants);
  }

  @Test
  public void rejectMissingTenantIdentity() throws Exception {
    WxMaMultiServicesImpl tenants = new WxMaMultiServicesImpl();
    WxMaService ma = mock(WxMaService.class);
    tenants.addWxMaService("north", ma);
    expectThrows(IllegalStateException.class, () -> MultiTenant.login(tenants, "north", "code"));
    WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
    config.setAppid(" ");
    when(ma.getWxMaConfig()).thenReturn(config);
    expectThrows(IllegalStateException.class, () -> MultiTenant.login(tenants, "north", "code"));
    verify(ma, never()).getUserService();
    config.setAppid("app-north");
    WxMaUserService users = mock(WxMaUserService.class);
    when(ma.getUserService()).thenReturn(users);
    expectThrows(IllegalArgumentException.class, () -> MultiTenant.login(tenants, "north", "null-result"));
    WxMaJscode2SessionResult session = new WxMaJscode2SessionResult();
    when(users.getSessionInfo("code")).thenReturn(session);
    for (String blank : new String[]{null, "", " ", "\u3000"}) {
      session.setOpenid(blank);
      expectThrows(IllegalArgumentException.class, () -> MultiTenant.login(tenants, "north", "code"));
    }
    session.setOpenid("member");
    assertEquals(MultiTenant.login(tenants, "north", "code").openId, "member");
    assertEquals(WxMaConfigHolder.get(), "default");
  }

  @Test
  public void sharedTenantsKeepAppIdentityAcrossRequests() throws Exception {
    WxMaServiceImpl ma = spy(new WxMaServiceImpl());
    doNothing().when(ma).initHttp();
    Map<String, WxMaConfig> configs = new HashMap<>();
    for (String tenant : new String[]{"north", "south"}) {
      WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
      config.setAppid("app-" + tenant);
      configs.put(tenant, config);
    }
    ma.setMultiConfigs(configs, "south");
    WxMaMultiServices tenants = new WxMaMultiServicesSharedImpl(ma);
    WxMaUserService users = mock(WxMaUserService.class);
    doReturn(users).when(ma).getUserService();
    WxMaJscode2SessionResult session = new WxMaJscode2SessionResult();
    session.setOpenid("same-openid");
    when(users.getSessionInfo("a")).thenReturn(session);
    when(users.getSessionInfo("b")).thenReturn(session);
    when(users.getSessionInfo("bad")).thenThrow(new WxErrorException("offline"));
    MultiTenant.Identity north = MultiTenant.login(tenants, "north", "a");
    assertEquals(north.tenant, "north");
    assertEquals(north.appId, "app-north");
    assertEquals(north.openId, "same-openid");
    assertEquals(WxMaConfigHolder.get(), "default");
    expectThrows(IllegalArgumentException.class, () -> MultiTenant.login(tenants, "missing", "unknown"));
    verify(users, never()).getSessionInfo("unknown");
    expectThrows(WxErrorException.class, () -> MultiTenant.login(tenants, "north", "bad"));
    assertEquals(WxMaConfigHolder.get(), "default");
    MultiTenant.Identity south = MultiTenant.login(tenants, "south", "b");
    assertEquals(south.tenant, "south");
    assertEquals(south.appId, "app-south");
    assertEquals(south.openId, north.openId);
    assertEquals(WxMaConfigHolder.get(), "default");
  }

  @Test
  public void failedSwitchMustNotReadThePreviousMenu() throws Exception {
    WxMpServiceImpl mp = spy(new WxMpServiceImpl());
    doNothing().when(mp).initHttp();
    WxMpMenuService menus = mock(WxMpMenuService.class);
    doReturn(menus).when(mp).getMenuService();
    Map<String, WxMpConfigStorage> accounts = new HashMap<>();
    accounts.put("north", new WxMpDefaultConfigImpl());
    accounts.put("south", new WxMpDefaultConfigImpl());
    WxMpMenu north = new WxMpMenu();
    WxMpMenu south = new WxMpMenu();
    WxErrorException failure = new WxErrorException("offline");
    when(menus.menuGet()).thenAnswer(call -> {
      assertSame(mp.getWxMpConfigStorage(), accounts.get("north"));
      return north;
    }).thenThrow(failure).thenAnswer(call -> {
      assertSame(mp.getWxMpConfigStorage(), accounts.get("south"));
      return south;
    });
    try {
      mp.setMultiConfigStorages(accounts, "north");
      assertFalse(mp.switchover("missing"));
      assertSame(mp.getWxMpConfigStorage(), accounts.get("north"));
      expectThrows(IllegalArgumentException.class, () -> MultiAccount.read(mp, "missing"));
      verifyNoInteractions(menus);
      assertEquals(WxMpConfigStorageHolder.get(), "default");
      assertSame(MultiAccount.read(mp, "north"), north);
      assertEquals(WxMpConfigStorageHolder.get(), "default");
      assertSame(expectThrows(WxErrorException.class, () -> MultiAccount.read(mp, "north")), failure);
      assertEquals(WxMpConfigStorageHolder.get(), "default");
      assertSame(MultiAccount.read(mp, "south"), south);
      assertEquals(WxMpConfigStorageHolder.get(), "default");
      verify(menus, times(3)).menuGet();
    } finally {
      WxMpConfigStorageHolder.remove();
    }
  }

  @Test
  public void clearSelectionOnFailure() {
    WxMpService mp = mock(WxMpService.class);
    WxMpConfigStorageHolder.set("previous");
    expectThrows(IllegalArgumentException.class, () -> MultiAccount.read(mp, "missing"));
    verify(mp, never()).getMenuService();
    assertEquals(WxMpConfigStorageHolder.get(), "default");
  }

  @Test
  public void rejectBlankAccountsBeforeSelection() {
    WxMpService mp = mock(WxMpService.class);
    for (String account : new String[]{null, "", " ", "\t", "\u3000"}) {
      WxMpConfigStorageHolder.set("previous");
      expectThrows(IllegalArgumentException.class, () -> MultiAccount.read(mp, account));
      assertEquals(WxMpConfigStorageHolder.get(), "default");
    }
    verifyNoInteractions(mp);
  }

  @Test
  public void preserveEncodedQuery() throws Exception {
    WxMpService mp = mock(WxMpService.class);
    when(mp.getWxMpConfigStorage()).thenReturn(mock(me.chanjar.weixin.mp.config.WxMpConfigStorage.class));
    when(mp.getWxMpConfigStorage().getAppId()).thenReturn("north");
    Map<String, String> hosts = Collections.singletonMap("north", "example.org");
    assertNull(MpJsSdk.sign(mp, hosts, "https://example.org:8080"));
    assertNull(MpJsSdk.sign(mp, hosts, "https://shop.example.org"));
    verify(mp, never()).createJsapiSignature(anyString());
    MpJsSdk.sign(mp, hosts, "https://example.org/view?b=%23&a=2#section");
    verify(mp).createJsapiSignature("https://example.org/view?b=%23&a=2");
  }

  @Test
  public void selectAuthorizer() throws Exception {
    WxOpenService open = mock(WxOpenService.class, RETURNS_DEEP_STUBS);
    when(open.getWxOpenConfigStorage().getComponentAppId()).thenReturn("platform");
    OpenMp.Directory directory = mock(OpenMp.Directory.class);
    OpenMp.Binding first = new OpenMp.Binding("authorized", 1);
    when(directory.findAllowed("platform", "tenant")).thenReturn(first, first, first,
        new OpenMp.Binding("authorized", 2), null);
    OpenMp.menu(open, directory, "tenant");
    expectThrows(SecurityException.class, () -> OpenMp.menu(open, directory, "tenant"));
    expectThrows(SecurityException.class, () -> OpenMp.menu(open, directory, "tenant"));
    verify(open.getWxOpenComponentService().getWxMpServiceByAppid("authorized").getMenuService(), times(2)).menuGet();
  }

  @Test
  public void compareProductPrices() throws Exception {
    WxStoreService store = mock(WxStoreService.class, RETURNS_DEEP_STUBS);
    assertNull(StoreProduct.difference(store, "0001", "23"));
    verify(store, never()).getProductService();
    SpuGetResponse response = new SpuGetResponse();
    response.setEditProduct(product(99));
    when(store.getProductService().getProduct("1", 3)).thenReturn(response);
    assertNull(StoreProduct.difference(store, "1", "23"));
    response.setProduct(product(105));
    assertEquals(StoreProduct.difference(store, "1", "23"), Integer.valueOf(-6));
    assertNull(StoreProduct.difference(store, "1", "24"));
  }

  private static SpuInfo product(int cents) {
    SkuInfo sku = new SkuInfo();
    sku.setSkuId("23");
    sku.setSalePrice(cents);
    SpuInfo product = new SpuInfo();
    product.setProductId("1");
    product.setSkus(Collections.singletonList(sku));
    return product;
  }
}
