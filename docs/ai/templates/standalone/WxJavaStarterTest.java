package example.starter;

// <miniapp>
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.api.impl.WxMaServiceHttpClientImpl;
// </miniapp>
// <ma>
import cn.binarywang.wx.miniapp.util.WxMaConfigHolder;
import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServices;
// </ma>
// <store>
import com.binarywang.wxjava.store.api.WxStoreService;
import com.binarywang.wxjava.store.api.impl.WxStoreServiceHttpClientImpl;
// </store>
// <pay>
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.github.binarywang.wxpay.service.WxPayService;
// </pay>
import example.wxjava.*;
// <open>
import me.chanjar.weixin.open.api.WxOpenConfigStorage;
import me.chanjar.weixin.open.api.WxOpenService;
// </open>
// <cp>
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
// </cp>
// <mp>
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.api.impl.WxMpServiceHttpClientImpl;
// </mp>
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.StandardEnvironment;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.testng.Assert.*;

/** Standalone test project only. Keep business mocks out of the application. */
public class WxJavaStarterTest {
  @Configuration
  @EnableAutoConfiguration
  @ComponentScan("example.wxjava")
  public static class OfflineApplication {
    // <miniapp-login>
    @Bean
    public MiniappLoginService.Sessions loginSessions() {
      return mock(MiniappLoginService.Sessions.class);
    }
    // </miniapp-login>
    // <multi-tenant>
    @Bean
    public MultiTenantService.Sessions tenantSessions() {
      return mock(MultiTenantService.Sessions.class);
    }
    // </multi-tenant>
    // <miniapp-phone>
    @Bean
    public MiniappPhoneService.Phones phones() {
      return mock(MiniappPhoneService.Phones.class);
    }
    // </miniapp-phone>
    // <multi-tenant-phone>
    @Bean
    public MultiTenantPhoneService.Bindings tenantPhones() {
      return mock(MultiTenantPhoneService.Bindings.class);
    }
    // </multi-tenant-phone>
    // <miniapp-logistics>
    @Bean
    public MiniappLogisticsService.Parcels parcels() {
      return mock(MiniappLogisticsService.Parcels.class);
    }
    // </miniapp-logistics>
    // <miniapp-content>
    @Bean
    public MiniappContentService.Drafts drafts() {
      return mock(MiniappContentService.Drafts.class);
    }
    // </miniapp-content>
    // <miniapp-code>
    @Bean
    public MiniappCodeService.Store codeStore() {
      return mock(MiniappCodeService.Store.class);
    }
    // </miniapp-code>
    // <miniapp-subscribe>
    @Bean
    public MiniappSubscribeService.Notifications subscriptions() {
      return mock(MiniappSubscribeService.Notifications.class);
    }
    // </miniapp-subscribe>
    // <mp-js-sdk>
    @Bean
    public MpJsSdkService.Hosts pageHosts() {
      return mock(MpJsSdkService.Hosts.class);
    }
    // </mp-js-sdk>
    // <website-login>
    @Bean
    public WebsiteLoginService.Sessions websiteSessions() {
      return mock(WebsiteLoginService.Sessions.class);
    }
    // </website-login>
    // <mp-oauth>
    @Bean
    public MpOauthService.Sessions oauthSessions() {
      return mock(MpOauthService.Sessions.class);
    }
    // </mp-oauth>
    // <mp-menu>
    @Bean
    public MpMenuService.Changes menuChanges() {
      return mock(MpMenuService.Changes.class);
    }
    // </mp-menu>
    // <mp-tags>
    @Bean
    public MpTagsService.Tasks tagTasks() {
      return mock(MpTagsService.Tasks.class);
    }
    // </mp-tags>
    // <mp-template>
    @Bean
    public MpTemplateService.Notifications templateNotifications() {
      return mock(MpTemplateService.Notifications.class);
    }
    // </mp-template>
    // <mp-subscribe>
    @Bean
    public MpSubscribeService.Notifications mpSubscriptionNotifications() {
      return mock(MpSubscribeService.Notifications.class);
    }
    // </mp-subscribe>
    // <mp-message>
    @Bean
    public MpMessageService.Inbox inbox() {
      return mock(MpMessageService.Inbox.class);
    }
    // </mp-message>
    // <store-product>
    @Bean
    public StoreProductService.Catalog storeCatalog() {
      return mock(StoreProductService.Catalog.class);
    }
    // </store-product>
    // <store-after-sale>
    @Bean
    public StoreAfterSaleService.Cases storeAfterSaleCases() {
      return mock(StoreAfterSaleService.Cases.class);
    }
    // </store-after-sale>
    // <store-delivery>
    @Bean
    public StoreDeliveryService.Shipments storeShipments() {
      return mock(StoreDeliveryService.Shipments.class);
    }
    // </store-delivery>
    // <store-order>
    @Bean
    public StoreOrderService.Snapshots storeSnapshots() {
      return mock(StoreOrderService.Snapshots.class);
    }
    // </store-order>
    // <open-miniapp>
    @Bean
    public OpenMiniappService.Grants codeGrants() {
      return mock(OpenMiniappService.Grants.class);
    }
    // </open-miniapp>
    // <open-mp>
    @Bean
    public OpenMpService.Directory menuDirectory() {
      return mock(OpenMpService.Directory.class);
    }
    // </open-mp>
    // <open-authorize>
    @Bean
    public OpenAuthorizeService.Approvals approvals() {
      return mock(OpenAuthorizeService.Approvals.class);
    }
    // </open-authorize>
    // <cp-oauth>
    @Bean
    public CpOauthService.Sessions cpSessions() {
      return mock(CpOauthService.Sessions.class);
    }
    // </cp-oauth>
    // <cp-customers>
    @Bean
    public CpCustomersService.Relations customerRelations() {
      return mock(CpCustomersService.Relations.class);
    }
    // </cp-customers>
    // <cp-directory>
    @Bean
    public CpDirectoryService.Departments departments() {
      return mock(CpDirectoryService.Departments.class);
    }
    // </cp-directory>
    // <cp-robot>
    @Bean
    public CpRobotService.Outbox robotOutbox() {
      return mock(CpRobotService.Outbox.class);
    }
    // </cp-robot>
    // <cp-message>
    @Bean
    public CpMessageService.Deliveries deliveries() {
      return mock(CpMessageService.Deliveries.class);
    }
    // </cp-message>
    // <pay-jsapi>
    @Bean
    public PayJsapiService.Orders orders() {
      return mock(PayJsapiService.Orders.class);
    }
    // </pay-jsapi>
    // <pay-native>
    @Bean
    public PayNativeService.Orders nativeOrders() {
      return mock(PayNativeService.Orders.class);
    }
    // </pay-native>
    // <pay-h5>
    @Bean
    public PayH5Service.Orders h5Orders() {
      return mock(PayH5Service.Orders.class);
    }
    // </pay-h5>
    // <pay-app>
    @Bean
    public PayAppService.Orders appOrders() {
      return mock(PayAppService.Orders.class);
    }
    // </pay-app>
    // <pay-transfer>
    @Bean
    public PayTransferService.Ledger payoutLedger() {
      return mock(PayTransferService.Ledger.class);
    }
    // </pay-transfer>
    // <pay-bill>
    @Bean
    public PayBillService.Imports billImports() {
      return mock(PayBillService.Imports.class);
    }
    // </pay-bill>
    // <pay-order-query>
    @Bean
    public PayOrderQueryService.Orders queryOrders() {
      return mock(PayOrderQueryService.Orders.class);
    }
    // </pay-order-query>
    // <pay-notify>
    @Bean
    public PayNotifyService.Ledger ledger() {
      return mock(PayNotifyService.Ledger.class);
    }
    // </pay-notify>
    // <pay-refund>
    @Bean
    public PayRefundService.Refunds refunds() {
      return mock(PayRefundService.Refunds.class);
    }
    // </pay-refund>
    // <pay-profit-sharing-query>
    @Bean
    public PaySharingQueryService.Records sharingRecords() {
      return mock(PaySharingQueryService.Records.class);
    }
    // </pay-profit-sharing-query>
    // <pay-refund-query>
    @Bean
    public PayRefundQueryService.Records records() {
      return mock(PayRefundQueryService.Records.class);
    }
    // </pay-refund-query>
    // <pay-refund-notify>
    @Bean
    public PayRefundNotifyService.Inbox refundInbox() {
      return mock(PayRefundNotifyService.Inbox.class);
    }
    // </pay-refund-notify>
  }

  @Test
  public void bindExportedYamlAndWireControllers() {
    SpringApplication app = new SpringApplication(OfflineApplication.class);
    app.setWebApplicationType(WebApplicationType.NONE);
    StandardEnvironment env = new StandardEnvironment();
    env.getPropertySources().remove(StandardEnvironment.SYSTEM_PROPERTIES_PROPERTY_SOURCE_NAME);
    env.getPropertySources().remove(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME);
    app.setEnvironment(env);
    try (ConfigurableApplicationContext context = app.run(
        // <miniapp>
        "--WX_MA_APP_ID=mock-miniapp", "--WX_MA_SECRET=mock-only",
        // </miniapp>
        // <ma>
        "--WX_NORTH_APP_ID=app-north", "--WX_NORTH_SECRET=mock-north",
        "--WX_SOUTH_APP_ID=app-south", "--WX_SOUTH_SECRET=mock-south",
        // </ma>
        // <website>
        "--WX_WEBSITE_APP_ID=mock-website", "--WX_WEBSITE_SECRET=mock-only",
        "--WX_WEBSITE_CALLBACK=https://example.org/wechat/website/callback",
        // </website>
        // <mp>
        "--WX_MP_APP_ID=mock-mp", "--WX_MP_SECRET=mock-only",
        // </mp>
        // <mp-message>
        "--WX_MP_TOKEN=mock-callback",
        // </mp-message>
        // <mp-encrypted>
        "--WX_MP_AES_KEY=mock-binding-only",
        // </mp-encrypted>
        // <store>
        "--WX_STORE_APP_ID=mock-store", "--WX_STORE_SECRET=mock-only",
        // </store>
        // <open>
        "--WX_OPEN_APP_ID=mock-open", "--WX_OPEN_SECRET=mock-only",
        "--WX_OPEN_TOKEN=mock-token", "--WX_OPEN_AES_KEY=mock-key",
        // </open>
        // <cp>
        "--WX_CP_CORP_ID=mock-corp", "--WX_CP_CORP_SECRET=mock-only", "--WX_CP_AGENT_ID=123",
        // </cp>
        // <independent-pay-app>
        "--WX_PAY_APP_ID=mock-pay", "--WX_PAY_MCH_ID=mock-merchant", "--WX_PAY_API_V3_KEY=mock-only",
        // </independent-pay-app>
        // <miniapp-jsapi>
        "--WX_PAY_APP_ID=mock-miniapp",
        // </miniapp-jsapi>
        // <mp-jsapi>
        "--WX_PAY_APP_ID=mock-mp",
        // </mp-jsapi>
        // <linked-pay-app>
        "--WX_PAY_MCH_ID=mock-merchant", "--WX_PAY_API_V3_KEY=mock-only",
        // </linked-pay-app>
        // <pay>
        "--WX_PAY_CERT_SERIAL_NO=mock-serial", "--WX_PAY_PRIVATE_KEY_PATH=/offline/mock-private.pem",
        "--WX_PAY_PUBLIC_KEY_ID=mock-public", "--WX_PAY_PUBLIC_KEY_PATH=/offline/mock-public.pem",
        // </pay>
        // <pay-checkout>
        "--WX_PAY_NOTIFY_URL=https://example.invalid/pay/notify",
        // </pay-checkout>
        // <pay-refund>
        "--WX_PAY_REFUND_NOTIFY_URL=https://example.invalid/refund/notify",
        // </pay-refund>
        "--spring.config.location=classpath:/application-wxjava.yaml")) {
      // <miniapp>
      WxMaService ma = context.getBean(WxMaService.class);
      assertTrue(ma instanceof WxMaServiceHttpClientImpl);
      assertEquals(ma.getWxMaConfig().getAppid(), "mock-miniapp");
      assertTrue("mock-only".equals(ma.getWxMaConfig().getSecret()));
      // </miniapp>
      // <ma>
      WxMaMultiServices tenants = context.getBean(WxMaMultiServices.class);
      try {
        for (String tenant : new String[]{"north", "south"}) {
          assertEquals(tenants.getWxMaService(tenant).getWxMaConfig().getAppid(), "app-" + tenant);
          assertTrue(("mock-" + tenant).equals(tenants.getWxMaService(tenant).getWxMaConfig().getSecret()));
        }
        assertNull(tenants.getWxMaService("missing"));
      } finally {
        WxMaConfigHolder.remove();
      }
      // </ma>
      // <mp>
      WxMpService mp = context.getBean(WxMpService.class);
      assertTrue(mp instanceof WxMpServiceHttpClientImpl);
      assertEquals(mp.getWxMpConfigStorage().getAppId(), "mock-mp");
      assertTrue("mock-only".equals(mp.getWxMpConfigStorage().getSecret()));
      // </mp>
      // <mp-message>
      assertTrue("mock-callback".equals(mp.getWxMpConfigStorage().getToken()));
      // </mp-message>
      // <mp-encrypted>
      assertTrue("mock-binding-only".equals(mp.getWxMpConfigStorage().getAesKey()));
      assertTrue(mock(MpMessageService.Inbox.class, org.mockito.Mockito.CALLS_REAL_METHODS).requireEncryption());
      // </mp-encrypted>
      // <store>
      WxStoreService store = context.getBean(WxStoreService.class);
      assertTrue(store instanceof WxStoreServiceHttpClientImpl);
      assertEquals(store.getConfig().getAppid(), "mock-store");
      assertTrue("mock-only".equals(store.getConfig().getSecret()));
      // </store>
      // <open>
      WxOpenConfigStorage open = context.getBean(WxOpenService.class).getWxOpenConfigStorage();
      assertEquals(open.getComponentAppId(), "mock-open");
      assertTrue("mock-only".equals(open.getComponentAppSecret()));
      assertTrue("mock-token".equals(open.getComponentToken()));
      assertTrue("mock-key".equals(open.getComponentAesKey()));
      // </open>
      // <cp>
      WxCpConfigStorage cp = context.getBean(WxCpService.class).getWxCpConfigStorage();
      assertEquals(cp.getCorpId(), "mock-corp");
      assertEquals(cp.getAgentId().longValue(), 123L);
      assertTrue("mock-only".equals(cp.getCorpSecret()));
      // </cp>
      // <pay>
      // Only check the bound configuration. Do not open key files or initialize a payment client.
      WxPayConfig pay = context.getBean(WxPayService.class).getConfig();
      // </pay>
      // <independent-pay-app>
      assertEquals(pay.getAppId(), "mock-pay");
      // </independent-pay-app>
      // <miniapp-jsapi>
      assertTrue(ma.getWxMaConfig().getAppid().equals(pay.getAppId()));
      // </miniapp-jsapi>
      // <mp-jsapi>
      assertTrue(mp.getWxMpConfigStorage().getAppId().equals(pay.getAppId()));
      // </mp-jsapi>
      // <pay>
      assertEquals(pay.getMchId(), "mock-merchant");
      assertTrue("mock-only".equals(pay.getApiV3Key()));
      assertTrue(pay.isFullPublicKeyModel());
      assertEquals(pay.getCertSerialNo(), "mock-serial");
      assertEquals(pay.getPublicKeyId(), "mock-public");
      assertTrue("/offline/mock-private.pem".equals(pay.getPrivateKeyPath()));
      assertTrue("/offline/mock-public.pem".equals(pay.getPublicKeyPath()));
      // </pay>
      // <miniapp-login>
      assertNotNull(context.getBean(MiniappLoginController.class));
      // </miniapp-login>
      // <multi-tenant>
      assertNotNull(context.getBean(MultiTenantController.class));
      // </multi-tenant>
      // <miniapp-phone>
      assertNotNull(context.getBean(MiniappPhoneController.class));
      // </miniapp-phone>
      // <multi-tenant-phone>
      assertNotNull(context.getBean(MultiTenantPhoneController.class));
      // </multi-tenant-phone>
      // <miniapp-logistics>
      assertNotNull(context.getBean(MiniappLogisticsController.class));
      // </miniapp-logistics>
      // <miniapp-content>
      assertNotNull(context.getBean(MiniappContentController.class));
      // </miniapp-content>
      // <miniapp-code>
      assertNotNull(context.getBean(MiniappCodeController.class));
      // </miniapp-code>
      // <miniapp-subscribe>
      assertNotNull(context.getBean(MiniappSubscribeController.class));
      // </miniapp-subscribe>
      // <mp-js-sdk>
      assertNotNull(context.getBean(MpJsSdkController.class));
      // </mp-js-sdk>
      // <website-login>
      assertNotNull(context.getBean(WebsiteLoginController.class));
      assertTrue(context.getBean(WebsiteLoginService.class).start("browser").getRawQuery().contains("appid=mock-website"));
      // </website-login>
      // <mp-oauth>
      assertNotNull(context.getBean(MpOauthController.class));
      // </mp-oauth>
      // <mp-menu>
      assertNotNull(context.getBean(MpMenuController.class));
      // </mp-menu>
      // <mp-tags>
      assertNotNull(context.getBean(MpTagsController.class));
      // </mp-tags>
      // <mp-template>
      assertNotNull(context.getBean(MpTemplateController.class));
      // </mp-template>
      // <mp-subscribe>
      assertNotNull(context.getBean(MpSubscribeController.class));
      // </mp-subscribe>
      // <mp-message>
      assertNotNull(context.getBean(MpMessageController.class));
      // </mp-message>
      // <store-product>
      assertNotNull(context.getBean(StoreProductController.class));
      // </store-product>
      // <store-after-sale>
      assertNotNull(context.getBean(StoreAfterSaleController.class));
      // </store-after-sale>
      // <store-delivery>
      assertNotNull(context.getBean(StoreDeliveryController.class));
      // </store-delivery>
      // <store-order>
      assertNotNull(context.getBean(StoreOrderController.class));
      // </store-order>
      // <open-miniapp>
      assertNotNull(context.getBean(OpenMiniappController.class));
      // </open-miniapp>
      // <open-mp>
      assertNotNull(context.getBean(OpenMpController.class));
      // </open-mp>
      // <open-authorize>
      assertNotNull(context.getBean(OpenAuthorizeController.class));
      // </open-authorize>
      // <cp-oauth>
      assertNotNull(context.getBean(CpOauthController.class));
      // </cp-oauth>
      // <cp-customers>
      assertNotNull(context.getBean(CpCustomersController.class));
      // </cp-customers>
      // <cp-directory>
      assertNotNull(context.getBean(CpDirectoryController.class));
      // </cp-directory>
      // <cp-robot>
      assertNotNull(context.getBean(CpRobotController.class));
      // </cp-robot>
      // <cp-message>
      assertNotNull(context.getBean(CpMessageController.class));
      // </cp-message>
      // <pay-checkout>
      assertEquals(pay.getNotifyUrl(), "https://example.invalid/pay/notify");
      // </pay-checkout>
      // <pay-jsapi>
      assertNotNull(context.getBean(PayJsapiController.class));
      // </pay-jsapi>
      // <pay-native>
      assertNotNull(context.getBean(PayNativeController.class));
      // </pay-native>
      // <pay-h5>
      assertNotNull(context.getBean(PayH5Controller.class));
      // </pay-h5>
      // <pay-app>
      assertNotNull(context.getBean(PayAppController.class));
      // </pay-app>
      // <pay-transfer>
      assertNotNull(context.getBean(PayTransferController.class));
      // </pay-transfer>
      // <pay-bill>
      assertNotNull(context.getBean(PayBillController.class));
      // </pay-bill>
      // <pay-order-query>
      assertNotNull(context.getBean(PayOrderQueryController.class));
      // </pay-order-query>
      // <pay-notify>
      assertNotNull(context.getBean(PayNotifyController.class));
      // </pay-notify>
      // <pay-refund>
      assertEquals(pay.getRefundNotifyUrl(), "https://example.invalid/refund/notify");
      assertNotNull(context.getBean(PayRefundController.class));
      // </pay-refund>
      // <pay-profit-sharing-query>
      assertNotNull(context.getBean(PaySharingQueryController.class));
      // </pay-profit-sharing-query>
      // <pay-refund-query>
      assertNotNull(context.getBean(PayRefundQueryController.class));
      // </pay-refund-query>
      // <pay-refund-notify>
      assertNotNull(context.getBean(PayRefundNotifyController.class));
      // </pay-refund-notify>
    }
  }
}
