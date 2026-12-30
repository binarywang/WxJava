package me.chanjar.weixin.open.bean.message;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import cn.binarywang.wx.miniapp.bean.WxMaMessage;
import cn.binarywang.wx.miniapp.bean.WxMaPunishDetail;
import me.chanjar.weixin.common.util.crypto.SHA1;
import me.chanjar.weixin.open.api.impl.WxOpenInMemoryConfigStorage;
import me.chanjar.weixin.open.util.WxOpenCryptUtil;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

/**
 * {@link WxOpenXmlMessage} 单元测试
 */
public class WxOpenXmlMessageTest {

  private static final String COMPONENT_APP_ID = "wx0000000000000001";
  private static final String COMPONENT_TOKEN = "test_component_token";
  /** 43 位 EncodingAESKey 占位值，非真实密钥 */
  private static final String COMPONENT_AES_KEY = "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY";

  private static final Pattern ENCRYPT_PATTERN = Pattern.compile("<Encrypt><!\\[CDATA\\[(.*?)]]></Encrypt>");
  private static final Pattern TIMESTAMP_PATTERN = Pattern.compile("<TimeStamp>(.*?)</TimeStamp>");
  private static final Pattern NONCE_PATTERN = Pattern.compile("<Nonce><!\\[CDATA\\[(.*?)]]></Nonce>");

  private static final String VERIFY_TICKET_XML = "<xml>\n"
    + "  <AppId><![CDATA[" + COMPONENT_APP_ID + "]]></AppId>\n"
    + "  <CreateTime>1413192605</CreateTime>\n"
    + "  <InfoType><![CDATA[component_verify_ticket]]></InfoType>\n"
    + "  <ComponentVerifyTicket><![CDATA[ticket@@@abcdefg]]></ComponentVerifyTicket>\n"
    + "</xml>";

  private WxOpenInMemoryConfigStorage config() {
    WxOpenInMemoryConfigStorage config = new WxOpenInMemoryConfigStorage();
    config.setComponentAppId(COMPONENT_APP_ID);
    config.setComponentToken(COMPONENT_TOKEN);
    config.setComponentAesKey(COMPONENT_AES_KEY);
    return config;
  }

  private String group(Pattern pattern, String text) {
    Matcher matcher = pattern.matcher(text);
    assertTrue(matcher.find(), "未匹配到期望的节点：" + pattern.pattern());
    return matcher.group(1);
  }

  @Test
  public void testFromXmlComponentVerifyTicket() {
    WxOpenXmlMessage message = WxOpenXmlMessage.fromXml(VERIFY_TICKET_XML);
    assertNotNull(message);
    assertEquals(message.getAppId(), COMPONENT_APP_ID);
    assertEquals(message.getCreateTime(), Long.valueOf(1413192605L));
    assertEquals(message.getInfoType(), "component_verify_ticket");
    assertEquals(message.getComponentVerifyTicket(), "ticket@@@abcdefg");
  }

  @Test
  public void testFromXmlAuthorized() {
    String xml = "<xml>\n"
      + "  <AppId><![CDATA[" + COMPONENT_APP_ID + "]]></AppId>\n"
      + "  <CreateTime>1413192760</CreateTime>\n"
      + "  <InfoType><![CDATA[authorized]]></InfoType>\n"
      + "  <AuthorizerAppid><![CDATA[wx0000000000000002]]></AuthorizerAppid>\n"
      + "  <AuthorizationCode><![CDATA[auth_code_value]]></AuthorizationCode>\n"
      + "  <AuthorizationCodeExpiredTime>600</AuthorizationCodeExpiredTime>\n"
      + "  <PreAuthCode><![CDATA[pre_auth_code_value]]></PreAuthCode>\n"
      + "</xml>";

    WxOpenXmlMessage message = WxOpenXmlMessage.fromXml(xml);
    assertNotNull(message);
    assertEquals(message.getInfoType(), "authorized");
    assertEquals(message.getAuthorizerAppid(), "wx0000000000000002");
    assertEquals(message.getAuthorizationCode(), "auth_code_value");
    assertEquals(message.getAuthorizationCodeExpiredTime(), Long.valueOf(600L));
    assertEquals(message.getPreAuthCode(), "pre_auth_code_value");
  }

  @Test
  public void testFromXmlFastRegisterWeApp() {
    String xml = "<xml>\n"
      + "  <AppId><![CDATA[" + COMPONENT_APP_ID + "]]></AppId>\n"
      + "  <CreateTime>1535442403</CreateTime>\n"
      + "  <InfoType><![CDATA[notify_third_fasteregister]]></InfoType>\n"
      + "  <appid>wx0000000000000003</appid>\n"
      + "  <status>0</status>\n"
      + "  <auth_code>auth_code_value</auth_code>\n"
      + "  <msg><![CDATA[OK]]></msg>\n"
      + "  <info>\n"
      + "    <name><![CDATA[тест]]></name>\n"
      + "  </info>\n"
      + "</xml>";

    WxOpenXmlMessage message = WxOpenXmlMessage.fromXml(xml);
    assertNotNull(message);
    assertEquals(message.getSubAppId(), "wx0000000000000003");
    assertEquals(message.getRegistAppId(), "wx0000000000000003");
    assertEquals(message.getStatus(), 0);
    assertEquals(message.getAuthCode(), "auth_code_value");
    assertEquals(message.getMsg(), "OK");
    assertNotNull(message.getInfo());
    assertEquals(message.getInfo().getName(), "тест");
  }

  @Test
  public void testFromXmlInputStream() {
    InputStream is = new ByteArrayInputStream(VERIFY_TICKET_XML.getBytes(StandardCharsets.UTF_8));
    WxOpenXmlMessage message = WxOpenXmlMessage.fromXml(is);
    assertNotNull(message);
    assertEquals(message.getComponentVerifyTicket(), "ticket@@@abcdefg");
  }

  @Test
  public void testFromEncryptedXml() {
    WxOpenInMemoryConfigStorage config = config();
    String encryptedXml = new WxOpenCryptUtil(config).encrypt(VERIFY_TICKET_XML);

    String encrypt = group(ENCRYPT_PATTERN, encryptedXml);
    String timestamp = group(TIMESTAMP_PATTERN, encryptedXml);
    String nonce = group(NONCE_PATTERN, encryptedXml);
    String signature = SHA1.gen(COMPONENT_TOKEN, timestamp, nonce, encrypt);

    WxOpenXmlMessage message = WxOpenXmlMessage.fromEncryptedXml(encryptedXml, config, timestamp, nonce, signature);
    assertNotNull(message);
    assertEquals(message.getComponentVerifyTicket(), "ticket@@@abcdefg");
    assertEquals(message.getContext(), VERIFY_TICKET_XML);

    InputStream is = new ByteArrayInputStream(encryptedXml.getBytes(StandardCharsets.UTF_8));
    WxOpenXmlMessage fromStream = WxOpenXmlMessage.fromEncryptedXml(is, config, timestamp, nonce, signature);
    assertNotNull(fromStream);
    assertEquals(fromStream.getInfoType(), "component_verify_ticket");
  }

  @Test
  public void testFromXmlUnauthorizedAndUpdateAuthorized() {
    String unauthorizedXml = "<xml>\n"
      + "  <AppId><![CDATA[" + COMPONENT_APP_ID + "]]></AppId>\n"
      + "  <CreateTime>1413192760</CreateTime>\n"
      + "  <InfoType><![CDATA[unauthorized]]></InfoType>\n"
      + "  <AuthorizerAppid><![CDATA[wx0000000000000002]]></AuthorizerAppid>\n"
      + "</xml>";
    WxOpenXmlMessage unauthorized = WxOpenXmlMessage.fromXml(unauthorizedXml);
    assertEquals(unauthorized.getInfoType(), "unauthorized");
    assertEquals(unauthorized.getAuthorizerAppid(), "wx0000000000000002");

    String updateAuthorizedXml = "<xml>\n"
      + "  <AppId><![CDATA[" + COMPONENT_APP_ID + "]]></AppId>\n"
      + "  <CreateTime>1413192761</CreateTime>\n"
      + "  <InfoType><![CDATA[updateauthorized]]></InfoType>\n"
      + "  <AuthorizerAppid><![CDATA[wx0000000000000002]]></AuthorizerAppid>\n"
      + "  <AuthorizationCode><![CDATA[new_auth_code]]></AuthorizationCode>\n"
      + "  <AuthorizationCodeExpiredTime>600</AuthorizationCodeExpiredTime>\n"
      + "  <PreAuthCode><![CDATA[new_pre_auth_code]]></PreAuthCode>\n"
      + "</xml>";
    WxOpenXmlMessage updateAuthorized = WxOpenXmlMessage.fromXml(updateAuthorizedXml);
    assertEquals(updateAuthorized.getInfoType(), "updateauthorized");
    assertEquals(updateAuthorized.getAuthorizationCode(), "new_auth_code");
    assertEquals(updateAuthorized.getPreAuthCode(), "new_pre_auth_code");
  }

  @Test
  public void testAuthorizationChangeEventsXmlAndJsonAndSanitization() {
    String xml = "<xml>\n"
      + "  <ToUserName><![CDATA[gh_870882ca4b1]]></ToUserName>\n"
      + "  <FromUserName><![CDATA[owAqB1v0ahK_Xlc7GshIDdf2yf7E]]></FromUserName>\n"
      + "  <CreateTime>1626857200</CreateTime>\n"
      + "  <MsgType><![CDATA[event]]></MsgType>\n"
      + "  <Event><![CDATA[user_authorization_revoke]]></Event>\n"
      + "  <OpenID><![CDATA[secret-open-id]]></OpenID>\n"
      + "  <UnionID><![CDATA[secret-union-id]]></UnionID>\n"
      + "  <AppID><![CDATA[wx13974bf780d3dc89]]></AppID>\n"
      + "  <RevokeInfo><![CDATA[301]]></RevokeInfo>\n"
      + "</xml>";
    WxOpenXmlMessage xmlMsg = WxOpenXmlMessage.fromXml(xml);
    assertEquals(xmlMsg.getToUser(), "gh_870882ca4b1");
    assertEquals(xmlMsg.getFromUser(), "owAqB1v0ahK_Xlc7GshIDdf2yf7E");
    assertEquals(xmlMsg.getCreateTime(), Long.valueOf(1626857200L));
    assertEquals(xmlMsg.getMsgType(), "event");
    assertEquals(xmlMsg.getEvent(), WxOpenXmlMessage.EVENT_USER_AUTHORIZATION_REVOKE);
    assertEquals(xmlMsg.getOpenId(), "secret-open-id");
    assertEquals(xmlMsg.getUnionId(), "secret-union-id");
    assertEquals(xmlMsg.getEventAppId(), "wx13974bf780d3dc89");
    assertEquals(xmlMsg.getRevokeInfo(), "301");
    assertFalse(xmlMsg.toString().contains("secret-open-id"));
    assertFalse(xmlMsg.toString().contains("secret-union-id"));

    String json = "{"
      + "\"ToUserName\":\"gh_870882ca4b1\","
      + "\"FromUserName\":\"oaKk346BaWE-eIn4oSRWbaM9vR7s\","
      + "\"CreateTime\":1627359464,"
      + "\"MsgType\":\"event\","
      + "\"Event\":\"user_authorization_cancellation\","
      + "\"OpenID\":\"secret-json-openid\","
      + "\"UnionID\":\"secret-json-unionid\","
      + "\"AppID\":\"wx13974bf780d3dc89\","
      + "\"RevokeInfo\":\"301\""
      + "}";
    WxOpenXmlMessage jsonMsg = WxOpenXmlMessage.fromJson(json);
    assertEquals(jsonMsg.getEvent(), WxOpenXmlMessage.EVENT_USER_AUTHORIZATION_CANCELLATION);
    assertEquals(jsonMsg.getOpenId(), "secret-json-openid");
    assertEquals(jsonMsg.getUnionId(), "secret-json-unionid");
    assertEquals(jsonMsg.getEventAppId(), "wx13974bf780d3dc89");
    assertEquals(jsonMsg.getRevokeInfo(), "301");
    assertFalse(jsonMsg.toString().contains("secret-json-openid"));
    assertFalse(jsonMsg.toString().contains("secret-json-unionid"));

    assertEquals(WxOpenXmlMessage.EVENT_USER_INFO_MODIFIED, "user_info_modified");
    assertEquals(WxOpenXmlMessage.EVENT_USER_AUTHORIZATION_REVOKE, "user_authorization_revoke");
    assertEquals(WxOpenXmlMessage.EVENT_USER_AUTHORIZATION_CANCELLATION, "user_authorization_cancellation");

    WxOpenInMemoryConfigStorage config = config();
    String encryptedXml = new WxOpenCryptUtil(config).encrypt(xml);
    String encrypt = group(ENCRYPT_PATTERN, encryptedXml);
    String timestamp = group(TIMESTAMP_PATTERN, encryptedXml);
    String nonce = group(NONCE_PATTERN, encryptedXml);
    String signature = SHA1.gen(COMPONENT_TOKEN, timestamp, nonce, encrypt);

    Logger xmlLogger = (Logger) LoggerFactory.getLogger(WxOpenXmlMessage.class);
    Level prevLevel = xmlLogger.getLevel();
    ListAppender<ILoggingEvent> appender = new ListAppender<>();
    appender.start();
    xmlLogger.setLevel(Level.DEBUG);
    xmlLogger.addAppender(appender);
    try {
      WxOpenXmlMessage decrypted = WxOpenXmlMessage.fromEncryptedXml(encryptedXml, config, timestamp, nonce, signature);
      assertEquals(decrypted.getOpenId(), "secret-open-id");
      assertFalse(appender.list.isEmpty());
      for (ILoggingEvent event : appender.list) {
        assertFalse(event.getFormattedMessage().contains("secret-open-id"));
        assertFalse(event.getFormattedMessage().contains("secret-union-id"));
      }
    } finally {
      xmlLogger.detachAppender(appender);
      xmlLogger.setLevel(prevLevel);
    }
  }

  @Test
  public void testWxaPunishEventJsonXmlEncryptedAndSanitization() {
    String punishJson = "{"
      + "\"ToUserName\":\"gh_1d6c1222test\","
      + "\"FromUserName\":\"oyeHc4i5LqBbWLVTfnhf-3TZ4BNk\","
      + "\"CreateTime\":1699803867,"
      + "\"MsgType\":\"event\","
      + "\"Event\":\"wxa_punish_event\","
      + "\"punish_id\":\"649557\","
      + "\"appid\":\"wx54a8eaa26606test\","
      + "\"punish_time\":1699803865,"
      + "\"illegal_reason\":\"secret-illegal-reason\","
      + "\"illegal_content\":[\"secret-illegal-evidence\"],"
      + "\"detail\":\"{\\\"warned_type\\\":2,\\\"rectify_deadline\\\":1699796571,"
      + "\\\"warned_function_names\\\":[\\\"分享朋友圈\\\",\\\"客服消息接口\\\"],\\\"warned_ban_days\\\":[1,1]}\","
      + "\"rule_url\":\"https://developers.weixin.qq.com/miniprogram/product/index.html#_5-1-滥用分享行为\","
      + "\"rule_name\":\"《微信小程序平台运营规范》5.行为规范-5.1滥用分享行为\","
      + "\"adjust_guide_url\":\"https://mp.weixin.qq.com/s/73rLZmwPeQ87Q89DYQcfkw\","
      + "\"event_type\":1"
      + "}";
    WxOpenXmlMessage msg = WxOpenXmlMessage.fromJson(punishJson);
    assertEquals(msg.getEvent(), WxOpenXmlMessage.EVENT_WXA_PUNISH_EVENT);
    assertEquals(msg.getSubAppId(), "wx54a8eaa26606test");
    assertEquals(msg.getPunishId(), "649557");
    assertEquals(msg.getPunishTime(), Long.valueOf(1699803865L));
    assertEquals(msg.getEventType(), Integer.valueOf(1));
    assertEquals(msg.getIllegalReason(), "secret-illegal-reason");
    assertEquals(msg.getIllegalContent(), Collections.singletonList("secret-illegal-evidence"));
    assertEquals(msg.getRuleName(), "《微信小程序平台运营规范》5.行为规范-5.1滥用分享行为");
    assertNotNull(msg.getPunishDetail());
    assertEquals(msg.getPunishDetail().getWarnedType(), Integer.valueOf(2));
    assertEquals(msg.getPunishDetail().getWarnedFunctionNames(), Arrays.asList("分享朋友圈", "客服消息接口"));
    assertEquals(msg.getPunishDetail().getWarnedBanDays(), Arrays.asList(1, 1));
    assertFalse(msg.toString().contains("secret-illegal-reason"));
    assertFalse(msg.toString().contains("secret-illegal-evidence"));

    // 兼容单字符串 illegal_content 与 event_type=4 单整数 banned_days
    String banAccountJson = "{"
      + "\"Event\":\"wxa_punish_event\","
      + "\"punish_id\":\"9328325\","
      + "\"appid\":\"wx54a8eaa26606test\","
      + "\"illegal_content\":\"single-evidence\","
      + "\"detail\":\"{\\\"banned_days\\\":3}\","
      + "\"event_type\":4"
      + "}";
    WxOpenXmlMessage banAccountMsg = WxOpenXmlMessage.fromJson(banAccountJson);
    assertEquals(banAccountMsg.getIllegalContent(), Collections.singletonList("single-evidence"));
    assertNotNull(banAccountMsg.getPunishDetail());
    assertEquals(banAccountMsg.getPunishDetail().getBannedDays(), Collections.singletonList(3));

    // XML 密文与 fromEncryptedXml / fromEncryptedMaXml 路径验证
    String punishXml = "<xml>\n"
      + "  <ToUserName><![CDATA[gh_1d6c1222test]]></ToUserName>\n"
      + "  <FromUserName><![CDATA[oyeHc4n0I6U3A4Fq7tfOAqmAJy8E]]></FromUserName>\n"
      + "  <CreateTime>1699802583</CreateTime>\n"
      + "  <MsgType><![CDATA[event]]></MsgType>\n"
      + "  <Event><![CDATA[wxa_punish_event]]></Event>\n"
      + "  <punish_id><![CDATA[94185814]]></punish_id>\n"
      + "  <appid><![CDATA[wx54a8eaa266009d6a]]></appid>\n"
      + "  <punish_time>1699802425</punish_time>\n"
      + "  <illegal_reason><![CDATA[secret-xml-reason]]></illegal_reason>\n"
      + "  <illegal_content><![CDATA[secret-xml-evidence]]></illegal_content>\n"
      + "  <detail><![CDATA[{\"path\":\"pages/fengjin/fengjin\"}]]></detail>\n"
      + "  <rule_name><![CDATA[规则]]></rule_name>\n"
      + "  <rule_url><![CDATA[https://example.com/rule]]></rule_url>\n"
      + "  <adjust_guide_url><![CDATA[https://example.com/guide]]></adjust_guide_url>\n"
      + "  <event_type>10</event_type>\n"
      + "</xml>";
    WxOpenInMemoryConfigStorage config = config();
    String encryptedXml = new WxOpenCryptUtil(config).encrypt(punishXml);
    String encrypt = group(ENCRYPT_PATTERN, encryptedXml);
    String timestamp = group(TIMESTAMP_PATTERN, encryptedXml);
    String nonce = group(NONCE_PATTERN, encryptedXml);
    String signature = SHA1.gen(COMPONENT_TOKEN, timestamp, nonce, encrypt);

    Logger xmlLogger = (Logger) LoggerFactory.getLogger(WxOpenXmlMessage.class);
    Level prevLevel = xmlLogger.getLevel();
    ListAppender<ILoggingEvent> appender = new ListAppender<>();
    appender.start();
    xmlLogger.setLevel(Level.DEBUG);
    xmlLogger.addAppender(appender);
    try {
      WxOpenXmlMessage xmlMsg = WxOpenXmlMessage.fromEncryptedXml(encryptedXml, config, timestamp, nonce, signature);
      assertEquals(xmlMsg.getPunishId(), "94185814");
      assertEquals(xmlMsg.getSubAppId(), "wx54a8eaa266009d6a");
      assertEquals(xmlMsg.getEventType(), Integer.valueOf(10));
      assertEquals(xmlMsg.getIllegalReason(), "secret-xml-reason");
      assertEquals(xmlMsg.getIllegalContent(), Collections.singletonList("secret-xml-evidence"));
      WxMaPunishDetail detail = xmlMsg.getPunishDetail();
      assertNotNull(detail);
      assertEquals(detail.getPath(), "pages/fengjin/fengjin");
      assertFalse(appender.list.isEmpty());
      for (ILoggingEvent event : appender.list) {
        assertFalse(event.getFormattedMessage().contains("secret-xml-reason"));
        assertFalse(event.getFormattedMessage().contains("secret-xml-evidence"));
      }
    } finally {
      xmlLogger.detachAppender(appender);
      xmlLogger.setLevel(prevLevel);
    }

    // 通过 fromEncryptedMaXml 直接转为 WxMaMessage（兼容 JSON 与 XML 明文）
    String encryptedJson = new WxOpenCryptUtil(config).encrypt(punishJson);
    WxMaMessage maFromJson = WxOpenXmlMessage.fromEncryptedMaXml(
      encryptedJson, config,
      group(TIMESTAMP_PATTERN, encryptedJson),
      group(NONCE_PATTERN, encryptedJson),
      SHA1.gen(COMPONENT_TOKEN, group(TIMESTAMP_PATTERN, encryptedJson),
        group(NONCE_PATTERN, encryptedJson), group(ENCRYPT_PATTERN, encryptedJson)));
    assertEquals(maFromJson.getEvent(), "wxa_punish_event");
    assertEquals(maFromJson.getPunishId(), "649557");
    assertNotNull(maFromJson.getPunishDetail());
    assertEquals(maFromJson.getPunishDetail().getWarnedType(), Integer.valueOf(2));

    WxMaMessage maFromXml = WxOpenXmlMessage.fromEncryptedMaXml(encryptedXml, config, timestamp, nonce, signature);
    assertEquals(maFromXml.getEvent(), "wxa_punish_event");
    assertEquals(maFromXml.getPunishId(), "94185814");
    assertNotNull(maFromXml.getPunishDetail());
    assertEquals(maFromXml.getPunishDetail().getPath(), "pages/fengjin/fengjin");
  }
}
