package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.bean.message.after.GuaranteeMessage;
import com.binarywang.wxjava.store.bean.message.common.ApiDiffMessage;
import com.binarywang.wxjava.store.bean.message.kf.CommKfMsgEventMessage;
import com.binarywang.wxjava.store.bean.message.kf.PlatformKfTicketMessage;
import com.binarywang.wxjava.store.bean.message.order.EwaybillPushPathMessage;
import com.binarywang.wxjava.store.bean.message.product.SpuTimingOnSaleMessage;
import com.binarywang.wxjava.store.bean.message.store.HeadImgUpdateMessage;
import com.binarywang.wxjava.store.bean.message.store.StoreStatusChangeMessage;
import com.binarywang.wxjava.store.bean.message.vip.VipGenOrderInfoInitMessage;
import com.binarywang.wxjava.store.bean.message.vip.VipGenOrderInfoInitReply;
import com.binarywang.wxjava.store.bean.message.vip.VipOrderUnuseDiscountMessage;
import com.binarywang.wxjava.store.bean.message.vip.VipOrderUseDiscountMessage;
import com.binarywang.wxjava.store.bean.message.vip.VipOrderUseDiscountReply;
import com.binarywang.wxjava.store.bean.message.vip.VipUserAutoAddMessage;
import com.binarywang.wxjava.store.bean.message.vip.VipUserInfoGetMessage;
import com.binarywang.wxjava.store.bean.message.vip.VipUserInfoGetReply;
import com.binarywang.wxjava.store.config.impl.WxStoreDefaultConfigImpl;
import com.binarywang.wxjava.store.constant.MessageEventConstants;
import com.binarywang.wxjava.store.message.WxStoreMessage;
import com.binarywang.wxjava.store.message.WxStoreMessageRouter;
import com.binarywang.wxjava.store.message.WxStoreMessageRouterRule;
import com.binarywang.wxjava.store.util.JsonUtils;
import com.binarywang.wxjava.store.util.XmlUtils;
import me.chanjar.weixin.common.session.WxSessionManager;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 微信小店 Phase 2 新增消息事件与回调路由单元测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxStoreMessageEventExtensionTest {

  @Test
  public void testApiDiffStoreStatusHeadImgAndTimingOnSaleEvents() throws Exception {
    WxStoreDefaultConfigImpl config = new WxStoreDefaultConfigImpl();
    config.setMsgDataFormat("JSON");
    WxStoreServiceImpl storeService = new WxStoreServiceImpl();
    storeService.setConfig(config);

    WxStoreMessageRouter router = new WxStoreMessageRouter();
    CountDownLatch latch = new CountDownLatch(4);
    AtomicReference<ApiDiffMessage> apiDiffRef = new AtomicReference<>();
    AtomicReference<StoreStatusChangeMessage> statusRef = new AtomicReference<>();
    AtomicReference<HeadImgUpdateMessage> headImgRef = new AtomicReference<>();
    AtomicReference<SpuTimingOnSaleMessage> timingRef = new AtomicReference<>();

    BaseWxStoreMessageServiceImpl msgService = new BaseWxStoreMessageServiceImpl(router) {
      @Override
      public void apiDiff(ApiDiffMessage message, String content, String appId,
                          Map<String, Object> context, WxSessionManager sessionManager) {
        apiDiffRef.set(message);
        latch.countDown();
      }

      @Override
      public void storeStatusChange(StoreStatusChangeMessage message, String content, String appId,
                                    Map<String, Object> context, WxSessionManager sessionManager) {
        statusRef.set(message);
        latch.countDown();
      }

      @Override
      public void updateHeadImg(HeadImgUpdateMessage message, String content, String appId,
                                Map<String, Object> context, WxSessionManager sessionManager) {
        headImgRef.set(message);
        latch.countDown();
      }

      @Override
      public void spuTimingOnSale(SpuTimingOnSaleMessage message, String content, String appId,
                                  Map<String, Object> context, WxSessionManager sessionManager) {
        timingRef.set(message);
        latch.countDown();
      }
    };

    try {
      String apiDiffJson = "{\"ToUserName\":\"gh_6a4cebfd5b9c\",\"FromUserName\":\"oM0yI7WiASw6i5e3ZXKVKFYa9A9c\","
        + "\"CreateTime\":1762492842,\"MsgType\":\"event\",\"Event\":\"api_diff\","
        + "\"changelog_url\":\"https://developers.weixin.qq.com/doc/store/shop/changelog.html\","
        + "\"api_changes\":[{\"chinese_name\":\"电子面单取号\",\"cgi_path\":\"/channels/ec/logistics/ewaybill/biz/order/create\","
        + "\"doc_url\":\"https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-delivery/ewaybill/api_ewaybill_createorder\","
        + "\"change_content\":\"更新接口说明\"}],\"change_time\":\"1762492842\"}";

      String statusJson = "{\"ToUserName\":\"gh_1\",\"FromUserName\":\"oUser1\",\"CreateTime\":1750927919,"
        + "\"MsgType\":\"event\",\"Event\":\"channels_ec_change_status\",\"appid\":\"wx_shop_1\","
        + "\"change_timestamp\":\"1750927919\",\"old_status\":\"open_finished\",\"new_status\":\"closing\"}";

      String headImgJson = "{\"ToUserName\":\"gh_1\",\"FromUserName\":\"oUser2\",\"CreateTime\":1662480000,"
        + "\"MsgType\":\"event\",\"Event\":\"set_shop_headimg\",\"appid\":\"wx_shop_1\","
        + "\"old_head_img_url\":\"https://old.jpg\",\"new_head_img_url\":\"https://new.jpg\"}";

      String timingJson = "{\"ToUserName\":\"gh_1\",\"FromUserName\":\"oTeam\",\"CreateTime\":1662480000,"
        + "\"MsgType\":\"event\",\"Event\":\"product_spu_timing_onsale\","
        + "\"ProductSpuTimingOnSale\":{\"product_id\":\"12345678\",\"oper_type\":4,\"onsale_time\":1662480000}}";

      msgService.route(JsonUtils.decode(apiDiffJson, WxStoreMessage.class), apiDiffJson, "wx_shop_1", storeService);
      msgService.route(JsonUtils.decode(statusJson, WxStoreMessage.class), statusJson, "wx_shop_1", storeService);
      msgService.route(JsonUtils.decode(headImgJson, WxStoreMessage.class), headImgJson, "wx_shop_1", storeService);
      msgService.route(JsonUtils.decode(timingJson, WxStoreMessage.class), timingJson, "wx_shop_1", storeService);

      Assert.assertTrue(latch.await(5, TimeUnit.SECONDS));

      Assert.assertEquals(apiDiffRef.get().getChangelogUrl(), "https://developers.weixin.qq.com/doc/store/shop/changelog.html");
      Assert.assertEquals(apiDiffRef.get().getChangeTime(), Long.valueOf(1762492842L));
      Assert.assertEquals(apiDiffRef.get().getApiChanges().get(0).getCgiPath(), "/channels/ec/logistics/ewaybill/biz/order/create");
      Assert.assertFalse(apiDiffRef.get().toString().contains("oM0yI7WiASw6i5e3ZXKVKFYa9A9c"));

      Assert.assertEquals(statusRef.get().getAppid(), "wx_shop_1");
      Assert.assertEquals(statusRef.get().getChangeTimestamp(), Long.valueOf(1750927919L));
      Assert.assertEquals(statusRef.get().getOldStatus(), "open_finished");
      Assert.assertEquals(statusRef.get().getNewStatus(), "closing");
      Assert.assertFalse(statusRef.get().toString().contains("oUser1"));

      Assert.assertEquals(headImgRef.get().getOldHeadImgUrl(), "https://old.jpg");
      Assert.assertEquals(headImgRef.get().getNewHeadImgUrl(), "https://new.jpg");
      Assert.assertFalse(headImgRef.get().toString().contains("https://new.jpg"));

      Assert.assertEquals(timingRef.get().getProductSpuTimingOnSale().getProductId(), "12345678");
      Assert.assertEquals(timingRef.get().getProductSpuTimingOnSale().getOperType(), Integer.valueOf(4));
      Assert.assertEquals(timingRef.get().getProductSpuTimingOnSale().getOnsaleTime(), Long.valueOf(1662480000L));

      // 验证 XML 反序列化兼容
      String apiDiffXml = "<xml><ToUserName>gh_1</ToUserName><FromUserName>oXml</FromUserName><CreateTime>100</CreateTime>"
        + "<MsgType>event</MsgType><Event>api_diff</Event><changelog_url>https://doc</changelog_url>"
        + "<api_changes><chinese_name>A</chinese_name><cgi_path>/a</cgi_path><doc_url>https://a</doc_url><change_content>C</change_content></api_changes>"
        + "<change_time>100</change_time></xml>";
      ApiDiffMessage parsedXml = XmlUtils.decode(apiDiffXml, ApiDiffMessage.class);
      Assert.assertNotNull(parsedXml);
      Assert.assertEquals(parsedXml.getApiChanges().size(), 1);
      Assert.assertEquals(parsedXml.getApiChanges().get(0).getCgiPath(), "/a");

      String timingXml = "<xml><ToUserName>gh_1</ToUserName><FromUserName>oXml</FromUserName><CreateTime>100</CreateTime>"
        + "<MsgType>event</MsgType><Event>product_spu_timing_onsale</Event>"
        + "<ProductSpuTimingOnSale><product_id>999</product_id><oper_type>2</oper_type><onsale_time>0</onsale_time></ProductSpuTimingOnSale></xml>";
      SpuTimingOnSaleMessage parsedTimingXml = XmlUtils.decode(timingXml, SpuTimingOnSaleMessage.class);
      Assert.assertNotNull(parsedTimingXml);
      Assert.assertEquals(parsedTimingXml.getProductSpuTimingOnSale().getProductId(), "999");
      Assert.assertEquals(parsedTimingXml.getProductSpuTimingOnSale().getOperType(), Integer.valueOf(2));
    } finally {
      router.shutDownExecutorService();
    }
  }

  @Test
  public void testGuaranteeUpdateAndEwaybillPushPathEvents() throws Exception {
    WxStoreDefaultConfigImpl config = new WxStoreDefaultConfigImpl();
    config.setMsgDataFormat("JSON");
    WxStoreServiceImpl storeService = new WxStoreServiceImpl();
    storeService.setConfig(config);

    WxStoreMessageRouter router = new WxStoreMessageRouter();
    CountDownLatch latch = new CountDownLatch(2);
    AtomicReference<GuaranteeMessage> guaranteeRef = new AtomicReference<>();
    AtomicReference<EwaybillPushPathMessage> waybillRef = new AtomicReference<>();

    BaseWxStoreMessageServiceImpl msgService = new BaseWxStoreMessageServiceImpl(router) {
      @Override
      public void guaranteeUpdate(GuaranteeMessage message, String content, String appId,
                                  Map<String, Object> context, WxSessionManager sessionManager) {
        guaranteeRef.set(message);
        latch.countDown();
      }

      @Override
      public void ewaybillPushPath(EwaybillPushPathMessage message, String content, String appId,
                                   Map<String, Object> context, WxSessionManager sessionManager) {
        waybillRef.set(message);
        latch.countDown();
      }
    };

    try {
      String guaranteeJson = "{\"ToUserName\":\"gh_1\",\"FromUserName\":\"oGuaranteeOpenId\",\"CreateTime\":1662480000,"
        + "\"MsgType\":\"event\",\"Event\":\"channels_ec_guarantee_update\","
        + "\"finder_shop_guarantee_status_update\":{\"status\":\"STATUS_PAY_SUCC\",\"guarantee_order_id\":\"G1234567\",\"order_id\":\"O987654\"}}";

      String waybillJson = "{\"ToUserName\":\"gh_1\",\"FromUserName\":\"oWaybillOpenId\",\"CreateTime\":1662480000,"
        + "\"MsgType\":\"event\",\"Event\":\"ewaybill_push_path\","
        + "\"waybill_info\":{\"ewaybill_order_id\":123123123123123,\"waybill_id\":\"SF10001\",\"update_time\":1231231,"
        + "\"status\":5,\"desc\":\"您的快件已签收\"}}";

      msgService.route(JsonUtils.decode(guaranteeJson, WxStoreMessage.class), guaranteeJson, "wx_shop_1", storeService);
      msgService.route(JsonUtils.decode(waybillJson, WxStoreMessage.class), waybillJson, "wx_shop_1", storeService);

      Assert.assertTrue(latch.await(5, TimeUnit.SECONDS));

      Assert.assertEquals(guaranteeRef.get().getFinderShopGuaranteeStatusUpdate().getStatus(), "STATUS_PAY_SUCC");
      Assert.assertEquals(guaranteeRef.get().getFinderShopGuaranteeStatusUpdate().getGuaranteeOrderId(), "G1234567");
      Assert.assertEquals(guaranteeRef.get().getFinderShopGuaranteeStatusUpdate().getOrderId(), "O987654");
      Assert.assertFalse(guaranteeRef.get().toString().contains("oGuaranteeOpenId"));
      Assert.assertFalse(guaranteeRef.get().toString().contains("O987654"));

      Assert.assertEquals(waybillRef.get().getWaybillInfo().getEwaybillOrderId(), Long.valueOf(123123123123123L));
      Assert.assertEquals(waybillRef.get().getWaybillInfo().getWaybillId(), "SF10001");
      Assert.assertEquals(waybillRef.get().getWaybillInfo().getUpdateTime(), Long.valueOf(1231231L));
      Assert.assertEquals(waybillRef.get().getWaybillInfo().getStatus(), Integer.valueOf(5));
      Assert.assertEquals(waybillRef.get().getWaybillInfo().getDesc(), "您的快件已签收");
      Assert.assertFalse(waybillRef.get().toString().contains("SF10001"));

      String waybillXml = "<xml><ToUserName>gh_1</ToUserName><FromUserName>oXml</FromUserName><CreateTime>100</CreateTime>"
        + "<MsgType>event</MsgType><Event>ewaybill_push_path</Event>"
        + "<waybill_info><ewaybill_order_id>999</ewaybill_order_id><waybill_id>YT888</waybill_id>"
        + "<update_time>1700000000</update_time><status>1</status><desc>已揽收</desc></waybill_info></xml>";
      EwaybillPushPathMessage parsedXml = XmlUtils.decode(waybillXml, EwaybillPushPathMessage.class);
      Assert.assertNotNull(parsedXml);
      Assert.assertEquals(parsedXml.getWaybillInfo().getWaybillId(), "YT888");
      Assert.assertEquals(parsedXml.getWaybillInfo().getStatus(), Integer.valueOf(1));
    } finally {
      router.shutDownExecutorService();
    }
  }

  @Test
  public void testMiniProgramVipCallbacksAndSyncReplies() throws Exception {
    WxStoreDefaultConfigImpl config = new WxStoreDefaultConfigImpl();
    config.setMsgDataFormat("JSON");
    WxStoreServiceImpl storeService = new WxStoreServiceImpl();
    storeService.setConfig(config);

    // 1. 验证默认实现的安全同步返回值（不允许未校验放行）
    WxStoreMessageRouter defaultRouter = new WxStoreMessageRouter();
    defaultRouter.setMessageDuplicateChecker(messageId -> false);
    BaseWxStoreMessageServiceImpl defaultService = new BaseWxStoreMessageServiceImpl(defaultRouter) {
    };
    try {
      String infoGetJson = "{\"ToUserName\":\"gh_1\",\"FromUserName\":\"oVipUserCustom\",\"CreateTime\":1662480011,"
        + "\"MsgType\":\"event\",\"Event\":\"channels_ec_vip_user_info_get\","
        + "\"info\":{\"shop_appid\":\"shop_appid_1\"}}";
      Object defaultInfoReply = defaultService.route(JsonUtils.decode(infoGetJson, WxStoreMessage.class),
        infoGetJson, "wx_wxa_1", storeService);
      Assert.assertTrue(defaultInfoReply instanceof VipUserInfoGetReply);
      Assert.assertFalse(((VipUserInfoGetReply) defaultInfoReply).getInfo().getIsVip());

      String useDiscountJson = "{\"ToUserName\":\"gh_1\",\"FromUserName\":\"oVipUserCustom\",\"CreateTime\":1662480013,"
        + "\"MsgType\":\"event\",\"Event\":\"channels_ec_order_use_vip_discount\","
        + "\"order_info\":{\"shop_appid\":\"shop_appid_1\",\"order_session_id\":\"sess_1\",\"scene\":1,"
        + "\"unique_id\":\"uniq_123\",\"price_info\":{\"product_price_before_vip_discount\":10000,"
        + "\"vip_discounted_price\":1000,\"product_price_after_vip_discount\":9000}}}";
      Object defaultUseReply = defaultService.route(JsonUtils.decode(useDiscountJson, WxStoreMessage.class),
        useDiscountJson, "wx_wxa_1", storeService);
      Assert.assertTrue(defaultUseReply instanceof VipOrderUseDiscountReply);
      Assert.assertEquals(((VipOrderUseDiscountReply) defaultUseReply).getResult(), Integer.valueOf(2));
    } finally {
      defaultRouter.shutDownExecutorService();
    }

    // 2. 验证子类覆写同步返回与异步通知事件
    WxStoreMessageRouter router = new WxStoreMessageRouter();
    router.setMessageDuplicateChecker(messageId -> false);
    CountDownLatch latch = new CountDownLatch(2);
    AtomicReference<VipUserAutoAddMessage> autoAddRef = new AtomicReference<>();
    AtomicReference<VipOrderUnuseDiscountMessage> unuseRef = new AtomicReference<>();
    AtomicReference<VipGenOrderInfoInitMessage> initMsgRef = new AtomicReference<>();

    BaseWxStoreMessageServiceImpl customService = new BaseWxStoreMessageServiceImpl(router) {
      @Override
      public VipUserInfoGetReply vipUserInfoGet(VipUserInfoGetMessage message, String content, String appId,
                                                Map<String, Object> context, WxSessionManager sessionManager) {
        VipUserInfoGetReply reply = new VipUserInfoGetReply();
        reply.setErrcode(0);
        reply.setErrmsg("ok");
        VipUserInfoGetReply.ReplyInfo info = new VipUserInfoGetReply.ReplyInfo();
        info.setIsVip(true);
        info.setIdentity("Lv.1");
        info.setOuterUserid("outer_u_001");
        reply.setInfo(info);
        return reply;
      }

      @Override
      public void vipUserAutoAdd(VipUserAutoAddMessage message, String content, String appId,
                                 Map<String, Object> context, WxSessionManager sessionManager) {
        autoAddRef.set(message);
        latch.countDown();
      }

      @Override
      public VipGenOrderInfoInitReply genOrderInfoInit(VipGenOrderInfoInitMessage message, String content, String appId,
                                                       Map<String, Object> context, WxSessionManager sessionManager) {
        initMsgRef.set(message);
        VipGenOrderInfoInitReply reply = new VipGenOrderInfoInitReply();
        reply.setErrcode(0);
        reply.setErrmsg("ok");
        VipGenOrderInfoInitReply.ReplyInfo info = new VipGenOrderInfoInitReply.ReplyInfo();
        info.setVipDiscountedPrice(100L);
        VipGenOrderInfoInitReply.ReplyProductInfo pInfo = new VipGenOrderInfoInitReply.ReplyProductInfo();
        pInfo.setProductId("12345");
        pInfo.setSkuId("23456");
        pInfo.setVipDiscountedPrice(100L);
        info.setProductInfos(java.util.Collections.singletonList(pInfo));
        info.setUnuseShopDiscount(0);
        reply.setInfo(info);
        return reply;
      }

      @Override
      public VipOrderUseDiscountReply orderUseVipDiscount(VipOrderUseDiscountMessage message, String content,
                                                          String appId, Map<String, Object> context,
                                                          WxSessionManager sessionManager) {
        VipOrderUseDiscountReply reply = new VipOrderUseDiscountReply();
        reply.setErrcode(0);
        reply.setErrmsg("ok");
        reply.setResult(1);
        return reply;
      }

      @Override
      public void orderUnuseVipDiscount(VipOrderUnuseDiscountMessage message, String content, String appId,
                                        Map<String, Object> context, WxSessionManager sessionManager) {
        unuseRef.set(message);
        latch.countDown();
      }
    };

    try {
      String infoGetJson = "{\"ToUserName\":\"gh_1\",\"FromUserName\":\"oVipUserCustom\",\"CreateTime\":1662480011,"
        + "\"MsgType\":\"event\",\"Event\":\"channels_ec_vip_user_info_get\","
        + "\"info\":{\"shop_appid\":\"shop_appid_1\"}}";
      VipUserInfoGetReply infoReply = (VipUserInfoGetReply) customService.route(
        JsonUtils.decode(infoGetJson, WxStoreMessage.class), infoGetJson, "wx_wxa_1", storeService);
      Assert.assertTrue(infoReply.getInfo().getIsVip());
      Assert.assertEquals(infoReply.getInfo().getIdentity(), "Lv.1");
      Assert.assertEquals(infoReply.getInfo().getOuterUserid(), "outer_u_001");
      Assert.assertFalse(infoReply.toString().contains("outer_u_001"));
      Assert.assertTrue(infoReply.toJson().contains("\"outer_userid\":\"outer_u_001\""));
      Assert.assertTrue(infoReply.toXml().contains("<outer_userid>outer_u_001</outer_userid>"));

      String initJson = "{\"ToUserName\":\"gh_1\",\"FromUserName\":\"oVipUserCustom\",\"CreateTime\":1662480012,"
        + "\"MsgType\":\"event\",\"Event\":\"channels_ec_gen_order_info_init\","
        + "\"gen_order_info\":{\"shop_appid\":\"shop_appid_1\",\"order_session_id\":\"sess_1\",\"scene\":1,"
        + "\"product_infos\":[{\"product_id\":\"1234567\",\"sku_id\":\"2345678\",\"sku_cnt\":1,\"sale_price\":10000,"
        + "\"shop_discounted_price\":1000,\"order_product_coupon_info_list\":[{\"user_coupon_id\":\"cp_999\","
        + "\"coupon_type\":1,\"discounted_price\":1000}]}],"
        + "\"price_info\":{\"product_price_before_vip_discount\":9000,\"product_price\":10000,\"shop_discounted_price\":1000}}}";
      VipGenOrderInfoInitReply initReply = (VipGenOrderInfoInitReply) customService.route(
        JsonUtils.decode(initJson, WxStoreMessage.class), initJson, "wx_wxa_1", storeService);
      Assert.assertEquals(initReply.getInfo().getVipDiscountedPrice(), Long.valueOf(100L));
      Assert.assertEquals(initReply.getInfo().getProductInfos().get(0).getProductId(), "12345");
      Assert.assertTrue(initReply.toXml().contains("<vip_discounted_price>100</vip_discounted_price>"));
      Assert.assertEquals(initMsgRef.get().getGenOrderInfo().getProductInfos().get(0)
        .getOrderProductCouponInfoList().get(0).getUserCouponId(), "cp_999");
      Assert.assertFalse(initMsgRef.get().toString().contains("cp_999"));
      Assert.assertFalse(initReply.toString().contains("12345"));

      String useDiscountJson = "{\"ToUserName\":\"gh_1\",\"FromUserName\":\"oVipUserCustom\",\"CreateTime\":1662480013,"
        + "\"MsgType\":\"event\",\"Event\":\"channels_ec_order_use_vip_discount\","
        + "\"order_info\":{\"shop_appid\":\"shop_appid_1\",\"order_session_id\":\"sess_1\",\"scene\":1,"
        + "\"unique_id\":\"uniq_123\",\"price_info\":{\"product_price_before_vip_discount\":10000,"
        + "\"vip_discounted_price\":1000,\"product_price_after_vip_discount\":9000}}}";
      VipOrderUseDiscountReply useReply = (VipOrderUseDiscountReply) customService.route(
        JsonUtils.decode(useDiscountJson, WxStoreMessage.class), useDiscountJson, "wx_wxa_1", storeService);
      Assert.assertEquals(useReply.getResult(), Integer.valueOf(1));

      String autoAddJson = "{\"ToUserName\":\"gh_1\",\"FromUserName\":\"oVipUserCustom\",\"CreateTime\":1662480014,"
        + "\"MsgType\":\"event\",\"Event\":\"channels_ec_vip_user_auto_add\","
        + "\"info\":{\"shop_appid\":\"shop_appid_1\",\"outer_userid\":\"outer_u_001\",\"identity\":\"V1\",\"add_time\":1666673734}}";
      String unuseJson = "{\"ToUserName\":\"gh_1\",\"FromUserName\":\"oVipUserCustom\",\"CreateTime\":1662480015,"
        + "\"MsgType\":\"event\",\"Event\":\"channels_ec_order_unuse_vip_discount\","
        + "\"order_info\":{\"shop_appid\":\"shop_appid_1\",\"order_session_id\":\"sess_1\",\"unique_id\":\"uniq_123\"}}";

      customService.route(JsonUtils.decode(autoAddJson, WxStoreMessage.class), autoAddJson, "wx_wxa_1", storeService);
      customService.route(JsonUtils.decode(unuseJson, WxStoreMessage.class), unuseJson, "wx_wxa_1", storeService);
      Assert.assertTrue(latch.await(5, TimeUnit.SECONDS));

      Assert.assertEquals(autoAddRef.get().getInfo().getOuterUserid(), "outer_u_001");
      Assert.assertEquals(autoAddRef.get().getInfo().getAddTime(), Long.valueOf(1666673734L));
      Assert.assertFalse(autoAddRef.get().toString().contains("outer_u_001"));

      Assert.assertEquals(unuseRef.get().getOrderInfo().getUniqueId(), "uniq_123");
      Assert.assertFalse(unuseRef.get().toString().contains("uniq_123"));

      // XML 反序列化验证
      String initXml = "<xml><ToUserName>gh_1</ToUserName><FromUserName>oXml</FromUserName><CreateTime>1</CreateTime>"
        + "<MsgType>event</MsgType><Event>channels_ec_gen_order_info_init</Event>"
        + "<gen_order_info><shop_appid>s1</shop_appid><order_session_id>os1</order_session_id><scene>2</scene>"
        + "<product_infos><product_id>p1</product_id><sku_id>sk1</sku_id><sku_cnt>2</sku_cnt></product_infos>"
        + "</gen_order_info></xml>";
      VipGenOrderInfoInitMessage parsedInitXml = XmlUtils.decode(initXml, VipGenOrderInfoInitMessage.class);
      Assert.assertNotNull(parsedInitXml);
      Assert.assertEquals(parsedInitXml.getGenOrderInfo().getScene(), Integer.valueOf(2));
      Assert.assertEquals(parsedInitXml.getGenOrderInfo().getProductInfos().get(0).getSkuId(), "sk1");

      // 追加同事件同步后置规则，验证 addSyncReplyRule 关闭 next 穿透后不会被覆盖返回值
      WxStoreMessageRouterRule<VipUserInfoGetMessage> trailingSyncRule = new WxStoreMessageRouterRule<>();
      trailingSyncRule.setMessageClass(VipUserInfoGetMessage.class)
        .setEvent(MessageEventConstants.VIP_USER_INFO_GET)
        .setAsync(false);
      trailingSyncRule.getHandlers().add((message, content, appId, context, sessionManager) -> "audit_override");
      customService.addRule(trailingSyncRule);

      Object nonOverriddenReply = customService.route(
        JsonUtils.decode(infoGetJson, WxStoreMessage.class), infoGetJson, "wx_wxa_1", storeService);
      Assert.assertTrue(nonOverriddenReply instanceof VipUserInfoGetReply);
      Assert.assertTrue(((VipUserInfoGetReply) nonOverriddenReply).getInfo().getIsVip());
    } finally {
      router.shutDownExecutorService();
    }
  }

  @Test
  public void testPlatformKfTicketAndCommKfMsgEvents() throws Exception {
    WxStoreDefaultConfigImpl config = new WxStoreDefaultConfigImpl();
    config.setMsgDataFormat("JSON");
    WxStoreServiceImpl storeService = new WxStoreServiceImpl();
    storeService.setConfig(config);

    WxStoreMessageRouter router = new WxStoreMessageRouter();
    router.setMessageDuplicateChecker(messageId -> false);
    CountDownLatch latch = new CountDownLatch(3);
    AtomicReference<PlatformKfTicketMessage> createTicketRef = new AtomicReference<>();
    AtomicReference<PlatformKfTicketMessage> timeoutTicketRef = new AtomicReference<>();
    AtomicReference<CommKfMsgEventMessage> kfMsgRef = new AtomicReference<>();

    BaseWxStoreMessageServiceImpl msgService = new BaseWxStoreMessageServiceImpl(router) {
      @Override
      public void platformKfCreateMchTicket(PlatformKfTicketMessage message, String content, String appId,
                                            Map<String, Object> context, WxSessionManager sessionManager) {
        createTicketRef.set(message);
        latch.countDown();
      }

      @Override
      public void platformKfTicketTimeout(PlatformKfTicketMessage message, String content, String appId,
                                          Map<String, Object> context, WxSessionManager sessionManager) {
        timeoutTicketRef.set(message);
        latch.countDown();
      }

      @Override
      public void commKfSendMsgToKf(CommKfMsgEventMessage message, String content, String appId,
                                    Map<String, Object> context, WxSessionManager sessionManager) {
        kfMsgRef.set(message);
        latch.countDown();
      }
    };

    try {
      String createTicketJson = "{\"ToUserName\":\"gh_1\",\"FromUserName\":\"oKfUser\",\"CreateTime\":1662480000,"
        + "\"MsgType\":\"event\",\"Event\":\"ec_platform_kf_create_mch_ticket\","
        + "\"request_data\":{\"ticket_id\":\"T1001\"}}";

      String timeoutTicketJson = "{\"ToUserName\":\"gh_1\",\"FromUserName\":\"oKfUser\",\"CreateTime\":1662480001,"
        + "\"MsgType\":\"event\",\"Event\":\"ec_platform_kf_ticket_timeout\","
        + "\"request_data\":{\"ticket_id\":\"T1002\"}}";

      String kfMsgJson = "{\"ToUserName\":\"gh_1\",\"FromUserName\":\"oKfCustomer\",\"CreateTime\":1756000000,"
        + "\"MsgType\":\"event\",\"Event\":\"commkf_send_msg_to_kf\","
        + "\"msg_id\":\"10086\",\"msg_type\":{\"reference\":{}},\"msg_event\":{\"EVENT_TYPE_SEND_MSG\":{}},"
        + "\"union_id\":\"u_secret_union_1\",\"text\":{\"content\":\"测试消息123\"},"
        + "\"reference\":{\"content\":\"回复这个问题\",\"ref_msg\":{\"msg_id\":\"10085\",\"msg_type\":1,"
        + "\"content\":\"上一条内容\",\"from_name\":\"昵称A\"}},"
        + "\"evaluate_result\":{\"value\":3,\"reason_list\":[\"响应快\"],\"room_id\":555,\"msg_id\":666,\"evaluate_time\":1756000010},"
        + "\"video\":{\"play_length\":24,\"cos_url\":\"https://cos/v?encrypted_param=secret\",\"ld_img_url\":\"https://cos/img\"},"
        + "\"product_share\":{\"product_id\":\"100001\"},\"order_share\":{\"order_id\":\"37265222601\"},"
        + "\"voice\":{\"translated_msg\":\"语音转文字\",\"play_length\":2287,\"translation_succ\":true}}";

      msgService.route(JsonUtils.decode(createTicketJson, WxStoreMessage.class), createTicketJson, "wx_shop_1", storeService);
      msgService.route(JsonUtils.decode(timeoutTicketJson, WxStoreMessage.class), timeoutTicketJson, "wx_shop_1", storeService);
      msgService.route(JsonUtils.decode(kfMsgJson, WxStoreMessage.class), kfMsgJson, "wx_shop_1", storeService);

      Assert.assertTrue(latch.await(5, TimeUnit.SECONDS));

      Assert.assertEquals(createTicketRef.get().getRequestData().getTicketId(), "T1001");
      Assert.assertFalse(createTicketRef.get().toString().contains("oKfUser"));
      Assert.assertEquals(timeoutTicketRef.get().getRequestData().getTicketId(), "T1002");

      CommKfMsgEventMessage kf = kfMsgRef.get();
      Assert.assertEquals(kf.getKfMsgId(), "10086");
      Assert.assertNotNull(kf.getMsgTypeInfo().getReference());
      Assert.assertNotNull(kf.getMsgEventInfo().getEventTypeSendMsg());
      Assert.assertEquals(kf.getUnionId(), "u_secret_union_1");
      Assert.assertEquals(kf.getText().getContent(), "测试消息123");
      Assert.assertEquals(kf.getReference().getRefMsg().getMsgId(), "10085");
      Assert.assertEquals(kf.getReference().getRefMsg().getFromName(), "昵称A");
      Assert.assertEquals(kf.getEvaluateResult().getValue(), Integer.valueOf(3));
      Assert.assertEquals(kf.getEvaluateResult().getReasonList(), java.util.Collections.singletonList("响应快"));
      Assert.assertEquals(kf.getVideo().getPlayLength(), Long.valueOf(24L));
      Assert.assertEquals(kf.getProductShare().getProductId(), "100001");
      Assert.assertEquals(kf.getOrderShare().getOrderId(), "37265222601");
      Assert.assertEquals(kf.getVoice().getTranslatedMsg(), "语音转文字");
      Assert.assertTrue(kf.getVoice().getTranslationSucc());

      Assert.assertFalse(kf.toString().contains("u_secret_union_1"));
      Assert.assertFalse(kf.toString().contains("oKfCustomer"));
      Assert.assertFalse(kf.toString().contains("测试消息123"));
      Assert.assertFalse(kf.toString().contains("encrypted_param=secret"));
      Assert.assertFalse(kf.toString().contains("37265222601"));

      String kfXml = "<xml><ToUserName>gh_1</ToUserName><FromUserName>oXml</FromUserName><CreateTime>1</CreateTime>"
        + "<MsgType>event</MsgType><Event>commkf_send_msg_to_kf</Event><msg_id>2001</msg_id>"
        + "<union_id>u_xml</union_id><image><cos_url>https://cos/i</cos_url></image>"
        + "<file><cos_url>https://cos/f</cos_url></file>"
        + "<evaluate_result><value>2</value><reason_list>原因1</reason_list><room_id>10</room_id></evaluate_result></xml>";
      CommKfMsgEventMessage parsedKfXml = XmlUtils.decode(kfXml, CommKfMsgEventMessage.class);
      Assert.assertNotNull(parsedKfXml);
      Assert.assertEquals(parsedKfXml.getKfMsgId(), "2001");
      Assert.assertEquals(parsedKfXml.getImage().getCosUrl(), "https://cos/i");
      Assert.assertEquals(parsedKfXml.getFile().getCosUrl(), "https://cos/f");
      Assert.assertEquals(parsedKfXml.getEvaluateResult().getReasonList(), java.util.Collections.singletonList("原因1"));
    } finally {
      router.shutDownExecutorService();
    }
  }
}
