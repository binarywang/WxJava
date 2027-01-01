package me.chanjar.weixin.channel.message;

import static me.chanjar.weixin.channel.constant.MessageEventConstants.AFTER_SALE_UPDATE;
import static me.chanjar.weixin.channel.constant.MessageEventConstants.ORDER_PAY;
import static me.chanjar.weixin.channel.constant.MessageEventConstants.PRODUCT_SPU_AUDIT;
import static me.chanjar.weixin.channel.constant.MessageEventConstants.PRODUCT_SPU_STATUS_UPDATE;
import static me.chanjar.weixin.channel.constant.MessageEventConstants.PRODUCT_SPU_UPDATE;
import static me.chanjar.weixin.channel.constant.MessageEventConstants.PRODUCT_STOCK_NO_ENOUGH;
import static me.chanjar.weixin.channel.constant.MessageEventConstants.VOUCHER_SEND_SUCC;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;

import java.util.concurrent.atomic.AtomicReference;
import me.chanjar.weixin.channel.api.impl.WxChannelServiceHttpClientImpl;
import me.chanjar.weixin.channel.bean.message.after.AfterSaleMessage;
import me.chanjar.weixin.channel.bean.message.order.OrderPayMessage;
import me.chanjar.weixin.channel.bean.message.product.SpuAuditMessage;
import me.chanjar.weixin.channel.bean.message.product.SpuStockMessage;
import me.chanjar.weixin.channel.bean.message.voucher.VoucherInfo;
import me.chanjar.weixin.channel.bean.message.voucher.VoucherMessage;
import me.chanjar.weixin.channel.config.impl.WxChannelDefaultConfigImpl;
import me.chanjar.weixin.channel.util.JsonUtils;
import me.chanjar.weixin.channel.util.XmlUtils;
import org.testng.annotations.Test;

/**
 * 视频号本地生活团购回调消息解析与路由单元测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxChannelLocalLifeCallbackTest {

  private WxChannelServiceHttpClientImpl buildOfflineService() {
    WxChannelDefaultConfigImpl config = new WxChannelDefaultConfigImpl();
    config.setAppid("wx_locallife_test");
    config.setMsgDataFormat("JSON");
    WxChannelServiceHttpClientImpl service = new WxChannelServiceHttpClientImpl();
    service.setConfig(config);
    return service;
  }

  private <T extends WxChannelMessage> void registerRule(
    WxChannelMessageRouter router, Class<T> clazz, String event, AtomicReference<T> holder) {
    WxChannelMessageRouterRule<T> rule = new WxChannelMessageRouterRule<>();
    rule.setMessageClass(clazz).setEvent(event).setAsync(false);
    rule.getHandlers().add((message, content, appId, context, sessionManager) -> {
      holder.set(message);
      return "success";
    });
    router.getRules().add(rule);
  }

  @Test
  public void testLocalLifeCallbacksDeserializeAndRoute() {
    WxChannelServiceHttpClientImpl service = buildOfflineService();
    WxChannelMessageRouter router = new WxChannelMessageRouter();

    AtomicReference<SpuAuditMessage> spuAuditRef = new AtomicReference<>();
    AtomicReference<SpuAuditMessage> spuUpdateRef = new AtomicReference<>();
    AtomicReference<SpuAuditMessage> spuListingRef = new AtomicReference<>();
    AtomicReference<SpuStockMessage> stockRef = new AtomicReference<>();
    AtomicReference<OrderPayMessage> orderPayRef = new AtomicReference<>();
    AtomicReference<AfterSaleMessage> afterSaleRef = new AtomicReference<>();

    registerRule(router, SpuAuditMessage.class, PRODUCT_SPU_AUDIT, spuAuditRef);
    registerRule(router, SpuAuditMessage.class, PRODUCT_SPU_UPDATE, spuUpdateRef);
    registerRule(router, SpuAuditMessage.class, PRODUCT_SPU_STATUS_UPDATE, spuListingRef);
    registerRule(router, SpuStockMessage.class, PRODUCT_STOCK_NO_ENOUGH, stockRef);
    registerRule(router, OrderPayMessage.class, ORDER_PAY, orderPayRef);
    registerRule(router, AfterSaleMessage.class, AFTER_SALE_UPDATE, afterSaleRef);

    // 1. 团购优惠审核回调 product_spu_audit
    String auditJson = "{\"ToUserName\":\"gh_1\",\"FromUserName\":\"wx_team\",\"CreateTime\":1700000001,"
      + "\"MsgType\":\"event\",\"Event\":\"product_spu_audit\","
      + "\"ProductSpuAudit\":{\"product_id\":\"1001\",\"status\":1,\"reason\":\"\"}}";
    assertEquals(router.route(JsonUtils.decode(auditJson, WxChannelMessage.class), auditJson, "app", service),
      "success");
    assertNotNull(spuAuditRef.get());
    assertEquals(spuAuditRef.get().getProductId(), "1001");
    assertEquals(spuAuditRef.get().getStatus(), Integer.valueOf(1));

    // 2. 团购优惠更新回调 product_spu_update（文档主体字段名 ProductSpuAudit）
    String updateJson = "{\"ToUserName\":\"gh_1\",\"FromUserName\":\"wx_team\",\"CreateTime\":1700000002,"
      + "\"MsgType\":\"event\",\"Event\":\"product_spu_update\","
      + "\"ProductSpuAudit\":{\"product_id\":\"1002\",\"status\":0}}";
    assertEquals(router.route(JsonUtils.decode(updateJson, WxChannelMessage.class), updateJson, "app", service),
      "success");
    assertNotNull(spuUpdateRef.get());
    assertEquals(spuUpdateRef.get().getProductId(), "1002");
    assertEquals(spuUpdateRef.get().getStatus(), Integer.valueOf(0));

    // 3. 团购优惠上下架回调 product_spu_listing
    String listingJson = "{\"ToUserName\":\"gh_1\",\"FromUserName\":\"wx_team\",\"CreateTime\":1700000003,"
      + "\"MsgType\":\"event\",\"Event\":\"product_spu_listing\","
      + "\"ProductSpuListing\":{\"product_id\":\"1003\",\"status\":11,\"reason\":\"自主下架\"}}";
    assertEquals(router.route(JsonUtils.decode(listingJson, WxChannelMessage.class), listingJson, "app", service),
      "success");
    assertNotNull(spuListingRef.get());
    assertEquals(spuListingRef.get().getProductId(), "1003");
    assertEquals(spuListingRef.get().getStatus(), Integer.valueOf(11));
    assertEquals(spuListingRef.get().getReason(), "自主下架");

    // 4. 库存不足回调 channels_ec_stock_no_enough（含 remaining_code_amount）
    String stockJson = "{\"ToUserName\":\"gh_1\",\"FromUserName\":\"wx_team\",\"CreateTime\":1700000004,"
      + "\"MsgType\":\"event\",\"Event\":\"channels_ec_stock_no_enough\","
      + "\"channels_ec_stock_no_enough\":{\"product_id\":1004,\"sku_id\":2004,"
      + "\"remaining_stock_amount\":10,\"remaining_code_amount\":5}}";
    assertEquals(router.route(JsonUtils.decode(stockJson, WxChannelMessage.class), stockJson, "app", service),
      "success");
    assertNotNull(stockRef.get());
    assertEquals(stockRef.get().getProductId(), "1004");
    assertEquals(stockRef.get().getSkuId(), "2004");
    assertEquals(stockRef.get().getRemainingStockAmount(), Long.valueOf(10L));
    assertEquals(stockRef.get().getRemainingCodeAmount(), Long.valueOf(5L));

    // 5. 订单支付成功通知 channels_ec_order_pay
    String payJson = "{\"ToUserName\":\"gh_1\",\"FromUserName\":\"wx_team\",\"CreateTime\":1700000005,"
      + "\"MsgType\":\"event\",\"Event\":\"channels_ec_order_pay\","
      + "\"order_info\":{\"order_id\":\"ORD_888\",\"pay_time\":1700000005}}";
    assertEquals(router.route(JsonUtils.decode(payJson, WxChannelMessage.class), payJson, "app", service),
      "success");
    assertNotNull(orderPayRef.get());
    assertEquals(orderPayRef.get().getOrderInfo().getOrderId(), "ORD_888");
    assertEquals(orderPayRef.get().getOrderInfo().getPayTime(), Long.valueOf(1700000005L));

    // 6. 售后单更新回调 channels_ec_aftersale_update
    String afterSaleJson = "{\"ToUserName\":\"gh_1\",\"FromUserName\":\"wx_team\",\"CreateTime\":1700000006,"
      + "\"MsgType\":\"event\",\"Event\":\"channels_ec_aftersale_update\","
      + "\"finder_shop_aftersale_status_update\":{\"after_sale_order_id\":\"AS_999\","
      + "\"status\":\"PLATFORM_REFUNDING\",\"order_id\":\"ORD_888\"}}";
    assertEquals(router.route(JsonUtils.decode(afterSaleJson, WxChannelMessage.class), afterSaleJson, "app", service),
      "success");
    assertNotNull(afterSaleRef.get());
    assertEquals(afterSaleRef.get().getInfo().getAfterSaleOrderId(), "AS_999");
    assertEquals(afterSaleRef.get().getInfo().getStatus(), "PLATFORM_REFUNDING");
    assertEquals(afterSaleRef.get().getInfo().getOrderId(), "ORD_888");
  }

  @Test
  @SuppressWarnings("deprecation")
  public void testVoucherSendSuccCallbackDesensitizationAndXmlJson() {
    WxChannelServiceHttpClientImpl service = buildOfflineService();
    WxChannelMessageRouter router = new WxChannelMessageRouter();
    AtomicReference<VoucherMessage> voucherRef = new AtomicReference<>();
    registerRule(router, VoucherMessage.class, VOUCHER_SEND_SUCC, voucherRef);

    // JSON 格式发放团购优惠成功回调
    String voucherJson = "{\"ToUserName\":\"gh_1\",\"FromUserName\":\"wx_team\",\"CreateTime\":1700000007,"
      + "\"MsgType\":\"event\",\"Event\":\"channels_ec_voucher_send_succ\","
      + "\"voucher_list\":[{\"code\":\"SECRET_VOUCHER_CODE\",\"code_type\":1,\"status\":2,"
      + "\"send_time\":1700000001,\"update_time\":1700000002,\"start_time\":1700000000,\"end_time\":1700999999,"
      + "\"consume_store_name\":\"北京朝阳门店\",\"voucher_type\":1,\"voucher_buy_amount\":9900,"
      + "\"voucher_actual_amount\":12000,\"telphone_no\":\"13800138000\",\"product_id\":\"p_01\","
      + "\"sku_id\":\"s_01\",\"order_id\":\"SECRET_ORD_VOUCHER\",\"openid\":\"SECRET_OPENID_VOUCHER\"}]}";
    assertEquals(router.route(JsonUtils.decode(voucherJson, WxChannelMessage.class), voucherJson, "app", service),
      "success");
    VoucherMessage msg = voucherRef.get();
    assertNotNull(msg);
    assertNotNull(msg.getVoucherInfo());
    assertEquals(msg.getVoucherInfo().size(), 1);
    VoucherInfo info = msg.getVoucherInfo().get(0);
    assertEquals(info.getCode(), "SECRET_VOUCHER_CODE");
    assertEquals(info.getTelPhoneNo(), "13800138000");
    assertEquals(info.getOrderId(), "SECRET_ORD_VOUCHER");
    assertEquals(info.getOpenId(), "SECRET_OPENID_VOUCHER");
    assertEquals(info.getVoucherBuyAmount(), Integer.valueOf(9900));
    assertEquals(info.getConsumeStoreName(), "北京朝阳门店");

    // 脱敏校验：toString() 不泄露券码/手机号/订单号/openid
    assertFalse(msg.toString().contains("SECRET_VOUCHER_CODE"));
    assertFalse(msg.toString().contains("13800138000"));
    assertFalse(msg.toString().contains("SECRET_ORD_VOUCHER"));
    assertFalse(msg.toString().contains("SECRET_OPENID_VOUCHER"));
    assertFalse(info.toString().contains("SECRET_VOUCHER_CODE"));
    assertFalse(info.toString().contains("13800138000"));
    assertFalse(info.toString().contains("SECRET_ORD_VOUCHER"));
    assertFalse(info.toString().contains("SECRET_OPENID_VOUCHER"));

    // XML 格式多券节点解析兼容校验
    String voucherXml = "<xml><ToUserName><![CDATA[gh_1]]></ToUserName><FromUserName><![CDATA[wx_team]]></FromUserName>"
      + "<CreateTime>1700000008</CreateTime><MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[channels_ec_voucher_send_succ]]></Event>"
      + "<voucher_list><code>CODE_XML_1</code><order_id>ORD_XML_1</order_id></voucher_list>"
      + "<voucher_list><code>CODE_XML_2</code><order_id>ORD_XML_2</order_id></voucher_list></xml>";
    VoucherMessage xmlMsg = XmlUtils.decode(voucherXml, VoucherMessage.class);
    assertNotNull(xmlMsg);
    assertNotNull(xmlMsg.getVoucherInfo());
    assertEquals(xmlMsg.getVoucherInfo().size(), 2);
    assertEquals(xmlMsg.getVoucherInfo().get(0).getCode(), "CODE_XML_1");
    assertEquals(xmlMsg.getVoucherInfo().get(1).getOrderId(), "ORD_XML_2");
  }
}
