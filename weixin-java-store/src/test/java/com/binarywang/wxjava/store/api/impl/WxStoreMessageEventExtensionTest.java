package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.bean.message.after.GuaranteeMessage;
import com.binarywang.wxjava.store.bean.message.common.ApiDiffMessage;
import com.binarywang.wxjava.store.bean.message.order.EwaybillPushPathMessage;
import com.binarywang.wxjava.store.bean.message.product.SpuTimingOnSaleMessage;
import com.binarywang.wxjava.store.bean.message.store.HeadImgUpdateMessage;
import com.binarywang.wxjava.store.bean.message.store.StoreStatusChangeMessage;
import com.binarywang.wxjava.store.config.impl.WxStoreDefaultConfigImpl;
import com.binarywang.wxjava.store.message.WxStoreMessage;
import com.binarywang.wxjava.store.message.WxStoreMessageRouter;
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
}
