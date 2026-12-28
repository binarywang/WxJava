import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.util.WxMaConfigHolder;
import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServices;
import com.binarywang.wxjava.store.api.WxStoreService;
import com.github.binarywang.wxpay.bean.request.WxPayUnifiedOrderV3Request;
import com.github.binarywang.wxpay.bean.result.WxPayUnifiedOrderV3Result;
import com.github.binarywang.wxpay.bean.result.enums.TradeTypeEnum;
import com.github.binarywang.wxpay.service.WxPayService;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.util.WxMpConfigStorageHolder;
import me.chanjar.weixin.open.api.WxOpenService;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class BusinessScenariosTest {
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
  public void clearSelectionOnFailure() {
    WxMaMultiServices tenants = mock(WxMaMultiServices.class);
    WxMaService ma = mock(WxMaService.class);
    when(tenants.getWxMaService("north")).thenAnswer(call -> {
      WxMaConfigHolder.set("north");
      return ma;
    });
    when(ma.getUserService()).thenThrow(new IllegalStateException("offline"));
    expectThrows(IllegalStateException.class, () -> MultiTenant.login(tenants, "north", "code"));
    assertEquals(WxMaConfigHolder.get(), "default");
    expectThrows(IllegalArgumentException.class, () -> MultiTenant.login(tenants, "missing", "code"));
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
    MpJsSdk.sign(mp, "https://example.org/view?b=%23&a=2#section");
    verify(mp).createJsapiSignature("https://example.org/view?b=%23&a=2");
  }

  @Test
  public void selectAuthorizer() throws Exception {
    WxOpenService open = mock(WxOpenService.class, RETURNS_DEEP_STUBS);
    OpenMp.menu(open, "authorized");
    verify(open.getWxOpenComponentService().getWxMpServiceByAppid("authorized").getMenuService()).menuGet();
  }

  @Test
  public void readLiveProduct() throws Exception {
    WxStoreService store = mock(WxStoreService.class, RETURNS_DEEP_STUBS);
    StoreProduct.read(store, "0001");
    verify(store.getProductService()).getProduct("0001", 1);
  }
}
