package cn.binarywang.wx.miniapp.bean;

import cn.binarywang.wx.miniapp.config.impl.WxMaDefaultConfigImpl;
import cn.binarywang.wx.miniapp.constant.WxMaConstants;
import cn.binarywang.wx.miniapp.message.WxMaMessageRouter;
import cn.binarywang.wx.miniapp.util.crypt.WxMaCryptUtils;
import me.chanjar.weixin.common.util.crypto.SHA1;
import org.testng.annotations.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

/**
 * 付费管理订单用量告警与有效期告警推送事件单元测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxMaChargeEventTest {

  @Test
  public void testQuotaNotifyXmlJsonEncryptedAndRouter() {
    String pureJson = "{\"event_type\":3,\"appid\":\"wxChargeApp001\","
      + "\"spu_id\":100001,\"spu_name\":\"语音识别资源包\","
      + "\"total_quota\":10000,\"total_used_quota\":9500}";
    WxMaMessage pureJsonMsg = WxMaMessage.fromJson(pureJson);
    assertEquals(pureJsonMsg.getEventType(), Integer.valueOf(WxMaConstants.ChargeEventType.QUOTA_NOTIFY));
    assertEquals(pureJsonMsg.getAppid(), "wxChargeApp001");
    assertEquals(pureJsonMsg.getSpuId(), Long.valueOf(100001L));
    assertEquals(pureJsonMsg.getSpuName(), "语音识别资源包");
    assertEquals(pureJsonMsg.getTotalQuota(), Long.valueOf(10000L));
    assertEquals(pureJsonMsg.getTotalUsedQuota(), Long.valueOf(9500L));

    String eventXml = "<xml>\n"
      + "  <ToUserName><![CDATA[gh_charge_app]]></ToUserName>\n"
      + "  <FromUserName><![CDATA[oChargeOpenId]]></FromUserName>\n"
      + "  <CreateTime>1710001000</CreateTime>\n"
      + "  <MsgType><![CDATA[event]]></MsgType>\n"
      + "  <Event><![CDATA[charge_mp_service_quota_notify]]></Event>\n"
      + "  <event_type>3</event_type>\n"
      + "  <appid><![CDATA[wxChargeApp001]]></appid>\n"
      + "  <spu_id>100002</spu_id>\n"
      + "  <spu_name><![CDATA[短信资源包]]></spu_name>\n"
      + "  <total_quota>5000</total_quota>\n"
      + "  <total_used_quota>4500</total_used_quota>\n"
      + "</xml>";
    WxMaMessage xmlMsg = WxMaMessage.fromXml(eventXml);
    assertEquals(xmlMsg.getEvent(), WxMaConstants.EventType.CHARGE_MP_SERVICE_QUOTA_NOTIFY);
    assertEquals(xmlMsg.getEventType(), Integer.valueOf(3));
    assertEquals(xmlMsg.getAppid(), "wxChargeApp001");
    assertEquals(xmlMsg.getSpuId(), Long.valueOf(100002L));
    assertEquals(xmlMsg.getSpuName(), "短信资源包");
    assertEquals(xmlMsg.getTotalQuota(), Long.valueOf(5000L));
    assertEquals(xmlMsg.getTotalUsedQuota(), Long.valueOf(4500L));
    assertFalse(xmlMsg.toString().contains("oChargeOpenId"));

    // 加密 XML 推送校验
    WxMaDefaultConfigImpl config = new WxMaDefaultConfigImpl();
    config.setAppid("wxChargeApp001");
    config.setToken("charge_token");
    config.setAesKey("abcdefghijklmnopqrstuvwxyz0123456789ABCDEFG");
    String encrypt = new WxMaCryptUtils(config).encrypt("1234567890abcdef", eventXml);
    String timestamp = "1710001000";
    String nonce = "nonce001";
    String signature = SHA1.gen(config.getToken(), timestamp, nonce, encrypt);
    String encryptedXml = "<xml><Encrypt><![CDATA[" + encrypt + "]]></Encrypt></xml>";
    WxMaMessage decryptedMsg = WxMaMessage.fromEncryptedXml(encryptedXml, config, timestamp, nonce, signature);
    assertEquals(decryptedMsg.getSpuId(), Long.valueOf(100002L));
    assertEquals(decryptedMsg.getTotalUsedQuota(), Long.valueOf(4500L));

    // Router 按 Event 与按 event_type matcher 两种路由命中校验
    WxMaMessageRouter router = new WxMaMessageRouter(null);
    AtomicReference<String> routed = new AtomicReference<>();
    router.rule().async(false).msgType("event").event(WxMaConstants.EventType.CHARGE_MP_SERVICE_QUOTA_NOTIFY)
      .handler((msg, ctx, svc, mgr) -> {
        routed.set("event:" + msg.getSpuId() + ":" + msg.getTotalUsedQuota());
        return null;
      }).end()
      .rule().async(false)
      .matcher(m -> Integer.valueOf(WxMaConstants.ChargeEventType.QUOTA_NOTIFY).equals(m.getEventType()))
      .handler((msg, ctx, svc, mgr) -> {
        routed.set("type:" + msg.getSpuId());
        return null;
      }).end();

    router.route(xmlMsg);
    assertEquals(routed.get(), "event:100002:4500");
    router.route(pureJsonMsg);
    assertEquals(routed.get(), "type:100001");
  }

  @Test
  public void testValidityNotifyXmlJsonAndRouter() {
    String pureJson = "{\"event_type\":4,\"appid\":\"wxChargeApp002\","
      + "\"spu_id\":200001,\"spu_name\":\"OCR识别包\","
      + "\"validity_end_time\":\"2026-12-31 23:59:59\"}";
    WxMaMessage pureJsonMsg = WxMaMessage.fromJson(pureJson);
    assertEquals(pureJsonMsg.getEventType(), Integer.valueOf(WxMaConstants.ChargeEventType.VALIDITY_NOTIFY));
    assertEquals(pureJsonMsg.getAppid(), "wxChargeApp002");
    assertEquals(pureJsonMsg.getSpuId(), Long.valueOf(200001L));
    assertEquals(pureJsonMsg.getSpuName(), "OCR识别包");
    assertEquals(pureJsonMsg.getValidityEndTime(), "2026-12-31 23:59:59");

    String eventXml = "<xml>\n"
      + "  <ToUserName><![CDATA[gh_charge_app]]></ToUserName>\n"
      + "  <FromUserName><![CDATA[oValidityOpenId]]></FromUserName>\n"
      + "  <CreateTime>1710002000</CreateTime>\n"
      + "  <MsgType><![CDATA[event]]></MsgType>\n"
      + "  <Event><![CDATA[charge_mp_service_validity_notify]]></Event>\n"
      + "  <event_type>4</event_type>\n"
      + "  <appid><![CDATA[wxChargeApp002]]></appid>\n"
      + "  <spu_id>200002</spu_id>\n"
      + "  <spu_name><![CDATA[内容安全包]]></spu_name>\n"
      + "  <validity_end_time><![CDATA[2026-06-30 23:59:59]]></validity_end_time>\n"
      + "</xml>";
    WxMaMessage xmlMsg = WxMaMessage.fromXml(eventXml);
    assertEquals(xmlMsg.getEvent(), WxMaConstants.EventType.CHARGE_MP_SERVICE_VALIDITY_NOTIFY);
    assertEquals(xmlMsg.getEventType(), Integer.valueOf(4));
    assertEquals(xmlMsg.getSpuId(), Long.valueOf(200002L));
    assertEquals(xmlMsg.getSpuName(), "内容安全包");
    assertEquals(xmlMsg.getValidityEndTime(), "2026-06-30 23:59:59");
    assertFalse(xmlMsg.toString().contains("oValidityOpenId"));

    WxMaMessageRouter router = new WxMaMessageRouter(null);
    AtomicReference<String> routed = new AtomicReference<>();
    router.rule().async(false).msgType("event").event(WxMaConstants.EventType.CHARGE_MP_SERVICE_VALIDITY_NOTIFY)
      .handler((msg, ctx, svc, mgr) -> {
        routed.set("event:" + msg.getValidityEndTime());
        return null;
      }).end()
      .rule().async(false)
      .matcher(m -> Integer.valueOf(WxMaConstants.ChargeEventType.VALIDITY_NOTIFY).equals(m.getEventType()))
      .handler((msg, ctx, svc, mgr) -> {
        routed.set("type:" + msg.getSpuId());
        return null;
      }).end();

    router.route(xmlMsg);
    assertEquals(routed.get(), "event:2026-06-30 23:59:59");
    router.route(pureJsonMsg);
    assertEquals(routed.get(), "type:200001");
  }
}
