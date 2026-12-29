package cn.binarywang.wx.miniapp.bean.xpay;

import cn.binarywang.wx.miniapp.bean.WxMaMessage;
import cn.binarywang.wx.miniapp.constant.WxMaConstants;
import cn.binarywang.wx.miniapp.util.xml.XStreamTransformer;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

/**
 * 验证虚拟支付会员订阅（安卓/鸿蒙与 iOS）回调事件 XML 与 JSON 双向解析及 iOS 退款问询应答。
 */
public class WxMaXPaySubscribeNotifyTest {

  @Test
  public void parsesAndroidSigningResultNotifyFromXmlAndJson() {
    String xml = "<xml>"
      + "<ToUserName><![CDATA[gh_origin]]></ToUserName>"
      + "<FromUserName><![CDATA[oOfficial]]></FromUserName>"
      + "<CreateTime>1700000000</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[xpay_subscribe_signing_result_notify]]></Event>"
      + "<Action><![CDATA[contract_notify]]></Action>"
      + "<UserOpenid><![CDATA[oUser123]]></UserOpenid>"
      + "<OpenorcloseTime>1700000123</OpenorcloseTime>"
      + "<ProductId><![CDATA[vip_month]]></ProductId>"
      + "<OutContractCode><![CDATA[contract_001]]></OutContractCode>"
      + "<ContractWxAppid><![CDATA[wx123456]]></ContractWxAppid>"
      + "</xml>";
    WxMaMessage xmlMsg = WxMaMessage.fromXml(xml);
    assertEquals(xmlMsg.getEvent(), WxMaConstants.XPayNotifyEvent.SUBSCRIBE_SIGNING_RESULT);
    assertEquals(xmlMsg.getAction(), "contract_notify");
    assertEquals(xmlMsg.getUserOpenid(), "oUser123");
    assertEquals(xmlMsg.getOpenorcloseTime().longValue(), 1700000123L);
    assertEquals(xmlMsg.getXpaySubscribeProductId(), "vip_month");
    assertEquals(xmlMsg.getOutContractCode(), "contract_001");
    assertEquals(xmlMsg.getContractWxAppid(), "wx123456");

    String json = "{"
      + "\"ToUserName\":\"gh_origin\","
      + "\"FromUserName\":\"oOfficial\","
      + "\"CreateTime\":1700000000,"
      + "\"MsgType\":\"event\","
      + "\"Event\":\"xpay_subscribe_signing_result_notify\","
      + "\"Action\":\"cancel_contract_notify\","
      + "\"UserOpenid\":\"oUser123\","
      + "\"OpenorcloseTime\":1700000456,"
      + "\"ProductId\":\"vip_month\","
      + "\"OutContractCode\":\"contract_001\","
      + "\"ContractWxAppid\":\"wx123456\""
      + "}";
    WxMaMessage jsonMsg = WxMaMessage.fromJson(json);
    assertEquals(jsonMsg.getEvent(), WxMaConstants.XPayNotifyEvent.SUBSCRIBE_SIGNING_RESULT);
    assertEquals(jsonMsg.getAction(), "cancel_contract_notify");
    assertEquals(jsonMsg.getOpenorcloseTime().longValue(), 1700000456L);
    assertEquals(jsonMsg.getXpaySubscribeProductId(), "vip_month");
    assertEquals(jsonMsg.getOutContractCode(), "contract_001");
    assertEquals(jsonMsg.getContractWxAppid(), "wx123456");
  }

  @Test
  public void parsesAndroidSubscribePayFailNotifyFromXmlAndJson() {
    String xml = "<xml>"
      + "<ToUserName><![CDATA[gh_origin]]></ToUserName>"
      + "<FromUserName><![CDATA[oOfficial]]></FromUserName>"
      + "<CreateTime>1700000000</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[xpay_subscribe_pay_fail_notify]]></Event>"
      + "<OpenId><![CDATA[oUser123]]></OpenId>"
      + "<OutTradeNo><![CDATA[trade_fail_01]]></OutTradeNo>"
      + "<Env>0</Env>"
      + "<ContractWxAppid><![CDATA[wx123456]]></ContractWxAppid>"
      + "<WeChatPayInfo><MchOrderNo><![CDATA[mch1]]></MchOrderNo>"
      + "<TransactionId><![CDATA[tx1]]></TransactionId><PaidTime>1700000100</PaidTime></WeChatPayInfo>"
      + "<GoodsInfo><ProductId><![CDATA[vip_month]]></ProductId><Quantity>1</Quantity>"
      + "<OrigPrice>3000</OrigPrice><ActualPrice>1990</ActualPrice>"
      + "<Attach><![CDATA[extra]]></Attach><SubscribePeriodDays>30</SubscribePeriodDays></GoodsInfo>"
      + "</xml>";
    WxMaMessage xmlMsg = WxMaMessage.fromXml(xml);
    assertEquals(xmlMsg.getEvent(), WxMaConstants.XPayNotifyEvent.SUBSCRIBE_PAY_FAIL);
    assertEquals(xmlMsg.getOpenId(), "oUser123");
    assertEquals(xmlMsg.getOutTradeNo(), "trade_fail_01");
    assertEquals(xmlMsg.getEnv().intValue(), 0);
    assertEquals(xmlMsg.getContractWxAppid(), "wx123456");
    assertEquals(xmlMsg.getWeChatPayInfo().getTransactionId(), "tx1");
    assertEquals(xmlMsg.getWeChatPayInfo().getPaidTime().longValue(), 1700000100L);
    assertEquals(xmlMsg.getGoodsInfo().getOrigPrice().intValue(), 3000);
    assertEquals(xmlMsg.getGoodsInfo().getActualPrice().intValue(), 1990);
    assertEquals(xmlMsg.getGoodsInfo().getAttach(), "extra");
    assertEquals(xmlMsg.getGoodsInfo().getSubscribePeriodDays().intValue(), 30);

    String json = "{"
      + "\"ToUserName\":\"gh_origin\","
      + "\"FromUserName\":\"oOfficial\","
      + "\"CreateTime\":1700000000,"
      + "\"MsgType\":\"event\","
      + "\"Event\":\"xpay_subscribe_pay_fail_notify\","
      + "\"OpenId\":\"oUser123\","
      + "\"OutTradeNo\":\"trade_fail_01\","
      + "\"Env\":0,"
      + "\"ContractWxAppid\":\"wx123456\","
      + "\"WeChatPayInfo\":{\"MchOrderNo\":\"mch1\",\"TransactionId\":\"tx1\",\"PaidTime\":1700000100},"
      + "\"GoodsInfo\":{\"ProductId\":\"vip_month\",\"Quantity\":1,\"OrigPrice\":3000,"
      + "\"ActualPrice\":1990,\"Attach\":\"extra\",\"SubscribePeriodDays\":30}"
      + "}";
    WxMaMessage msg = WxMaMessage.fromJson(json);
    assertEquals(msg.getEvent(), WxMaConstants.XPayNotifyEvent.SUBSCRIBE_PAY_FAIL);
    assertEquals(msg.getOpenId(), "oUser123");
    assertEquals(msg.getOutTradeNo(), "trade_fail_01");
    assertEquals(msg.getEnv().intValue(), 0);
    assertEquals(msg.getContractWxAppid(), "wx123456");
    assertNotNull(msg.getWeChatPayInfo());
    assertEquals(msg.getWeChatPayInfo().getTransactionId(), "tx1");
    assertEquals(msg.getWeChatPayInfo().getPaidTime().longValue(), 1700000100L);
    assertNotNull(msg.getGoodsInfo());
    assertEquals(msg.getGoodsInfo().getOrigPrice().intValue(), 3000);
    assertEquals(msg.getGoodsInfo().getActualPrice().intValue(), 1990);
    assertEquals(msg.getGoodsInfo().getAttach(), "extra");
    assertEquals(msg.getGoodsInfo().getSubscribePeriodDays().intValue(), 30);
    assertEquals(WxMaConstants.XPayOrderStatus.PAY_FAILED, 13);
  }

  @Test
  public void parsesAppleSubscribeSigningDeliverAndUnsigningFromXmlAndJson() {
    String signingXml = "<xml>"
      + "<ToUserName><![CDATA[gh_origin]]></ToUserName>"
      + "<FromUserName><![CDATA[oUser123]]></FromUserName>"
      + "<CreateTime>1775226065</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[xpay_apple_subscribe_signing_result_notify]]></Event>"
      + "<OpenId><![CDATA[oUser123]]></OpenId>"
      + "<Attach><![CDATA[uid=12345]]></Attach>"
      + "<AppleSubscriptionInfo>"
      + "<OriginalTransactionId><![CDATA[2000001147426510]]></OriginalTransactionId>"
      + "<ProductId><![CDATA[subscription_vip_monthly]]></ProductId>"
      + "<AutoRenewStatus>1</AutoRenewStatus>"
      + "<RenewalDate>1775226245000</RenewalDate>"
      + "<SignedTime>1775226065000</SignedTime>"
      + "</AppleSubscriptionInfo>"
      + "</xml>";
    WxMaMessage signingMsg = WxMaMessage.fromXml(signingXml);
    assertEquals(signingMsg.getEvent(), WxMaConstants.XPayNotifyEvent.APPLE_SUBSCRIBE_SIGNING_RESULT);
    assertEquals(signingMsg.getOpenId(), "oUser123");
    assertEquals(signingMsg.getAttach(), "uid=12345");
    assertNotNull(signingMsg.getAppleSubscriptionInfo());
    assertEquals(signingMsg.getAppleSubscriptionInfo().getOriginalTransactionId(), "2000001147426510");
    assertEquals(signingMsg.getAppleSubscriptionInfo().getProductId(), "subscription_vip_monthly");
    assertEquals(signingMsg.getAppleSubscriptionInfo().getAutoRenewStatus().intValue(), 1);
    assertEquals(signingMsg.getAppleSubscriptionInfo().getRenewalDate().longValue(), 1775226245000L);
    assertEquals(signingMsg.getAppleSubscriptionInfo().getSignedTime().longValue(), 1775226065000L);

    String signingJson = "{"
      + "\"Event\":\"xpay_apple_subscribe_signing_result_notify\","
      + "\"OpenId\":\"oUser123\","
      + "\"Attach\":\"uid=12345\","
      + "\"AppleSubscriptionInfo\":{"
      + "\"OriginalTransactionId\":\"2000001147426510\","
      + "\"ProductId\":\"subscription_vip_monthly\","
      + "\"AutoRenewStatus\":1,"
      + "\"RenewalDate\":1775226245000,"
      + "\"SignedTime\":1775226065000"
      + "}}";
    WxMaMessage signingJsonMsg = WxMaMessage.fromJson(signingJson);
    assertEquals(signingJsonMsg.getEvent(), WxMaConstants.XPayNotifyEvent.APPLE_SUBSCRIBE_SIGNING_RESULT);
    assertEquals(signingJsonMsg.getAppleSubscriptionInfo().getSignedTime().longValue(), 1775226065000L);

    String deliverXml = "<xml>"
      + "<Event><![CDATA[xpay_goods_deliver_notify]]></Event>"
      + "<OpenId><![CDATA[oUser123]]></OpenId>"
      + "<OutTradeNo><![CDATA[apple_order_1]]></OutTradeNo>"
      + "<AppleSubscriptionInfo>"
      + "<OriginalTransactionId><![CDATA[2000001147426510]]></OriginalTransactionId>"
      + "<AutoRenewStatus>1</AutoRenewStatus>"
      + "<RenewalDate>1775226245000</RenewalDate>"
      + "</AppleSubscriptionInfo>"
      + "</xml>";
    WxMaMessage deliverXmlMsg = WxMaMessage.fromXml(deliverXml);
    assertEquals(deliverXmlMsg.getEvent(), WxMaConstants.XPayNotifyEvent.GOODS_DELIVER);
    assertEquals(deliverXmlMsg.getAppleSubscriptionInfo().getOriginalTransactionId(), "2000001147426510");

    String deliverJson = "{"
      + "\"Event\":\"xpay_goods_deliver_notify\","
      + "\"OpenId\":\"oUser123\","
      + "\"OutTradeNo\":\"apple_order_1\","
      + "\"AppleSubscriptionInfo\":{"
      + "\"OriginalTransactionId\":\"2000001147426510\","
      + "\"AutoRenewStatus\":1,"
      + "\"RenewalDate\":1775226245000"
      + "}}";
    WxMaMessage deliverMsg = WxMaMessage.fromJson(deliverJson);
    assertEquals(deliverMsg.getEvent(), WxMaConstants.XPayNotifyEvent.GOODS_DELIVER);
    assertNotNull(deliverMsg.getAppleSubscriptionInfo());
    assertEquals(deliverMsg.getAppleSubscriptionInfo().getOriginalTransactionId(), "2000001147426510");

    String unsignXml = "<xml>"
      + "<Event><![CDATA[xpay_apple_subscribe_unsigning_result_notify]]></Event>"
      + "<OpenId><![CDATA[oUser123]]></OpenId>"
      + "<Attach><![CDATA[uid=12345]]></Attach>"
      + "<Action><![CDATA[unsubscribe]]></Action>"
      + "<AppleSubscriptionInfo>"
      + "<OriginalTransactionId><![CDATA[2000001147426510]]></OriginalTransactionId>"
      + "<ProductId><![CDATA[subscription_vip_monthly]]></ProductId>"
      + "<AutoRenewStatus>0</AutoRenewStatus>"
      + "<RenewalDate>1775226245000</RenewalDate>"
      + "<UnsignedTime>1775226100000</UnsignedTime>"
      + "</AppleSubscriptionInfo>"
      + "</xml>";
    WxMaMessage unsignXmlMsg = WxMaMessage.fromXml(unsignXml);
    assertEquals(unsignXmlMsg.getEvent(), WxMaConstants.XPayNotifyEvent.APPLE_SUBSCRIBE_UNSIGNING_RESULT);
    assertEquals(unsignXmlMsg.getAction(), "unsubscribe");
    assertEquals(unsignXmlMsg.getAppleSubscriptionInfo().getUnsignedTime().longValue(), 1775226100000L);

    String unsignJson = "{"
      + "\"Event\":\"xpay_apple_subscribe_unsigning_result_notify\","
      + "\"OpenId\":\"oUser123\","
      + "\"Attach\":\"uid=12345\","
      + "\"Action\":\"unsubscribe\","
      + "\"AppleSubscriptionInfo\":{"
      + "\"OriginalTransactionId\":\"2000001147426510\","
      + "\"ProductId\":\"subscription_vip_monthly\","
      + "\"AutoRenewStatus\":0,"
      + "\"RenewalDate\":1775226245000,"
      + "\"UnsignedTime\":1775226100000"
      + "}}";
    WxMaMessage unsignMsg = WxMaMessage.fromJson(unsignJson);
    assertEquals(unsignMsg.getEvent(), WxMaConstants.XPayNotifyEvent.APPLE_SUBSCRIBE_UNSIGNING_RESULT);
    assertEquals(unsignMsg.getAction(), "unsubscribe");
    assertEquals(unsignMsg.getAppleSubscriptionInfo().getAutoRenewStatus().intValue(), 0);
    assertEquals(unsignMsg.getAppleSubscriptionInfo().getUnsignedTime().longValue(), 1775226100000L);
  }

  @Test
  public void parsesIosRefundQueryOrderIdAndBuildsJsonAndXmlResponse() {
    String xml = "<xml>"
      + "<Event><![CDATA[xpay_subscribe_ios_refund_query_notify]]></Event>"
      + "<pay_order_id><![CDATA[wx_order_999]]></pay_order_id>"
      + "<provide_status><![CDATA[1]]></provide_status>"
      + "</xml>";
    WxMaMessage msg = WxMaMessage.fromXml(xml);
    assertEquals(msg.getEvent(), WxMaConstants.XPayNotifyEvent.IOS_REFUND_QUERY);
    assertEquals(msg.getPayOrderId(), "wx_order_999");
    assertEquals(msg.getProvideStatus(), "1");

    WxMaXPayIosRefundQueryResponse response = WxMaXPayIosRefundQueryResponse.builder()
      .resultCode(WxMaXPayIosRefundQueryResponse.RESULT_INTERCEPT)
      .resultInfo("已发货且已使用权益")
      .evidence("usage-log-202612")
      .build();
    assertEquals(response.toJson(),
      "{\"result_code\":1,\"result_info\":\"已发货且已使用权益\",\"evidence\":\"usage-log-202612\"}");
    String responseXml = XStreamTransformer.toXml(WxMaXPayIosRefundQueryResponse.class, response);
    assertTrue(responseXml.contains("<result_code>1</result_code>"));
    assertTrue(responseXml.contains("<evidence><![CDATA[usage-log-202612]]></evidence>"));
  }
}
