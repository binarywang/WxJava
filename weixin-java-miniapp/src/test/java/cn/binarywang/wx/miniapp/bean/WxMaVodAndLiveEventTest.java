package cn.binarywang.wx.miniapp.bean;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;

import cn.binarywang.wx.miniapp.constant.WxMaConstants;
import org.testng.annotations.Test;

/** 短剧媒资审核与直播长期订阅推送事件单元测试. */
public class WxMaVodAndLiveEventTest {

  @Test
  public void testSecvodUploadAndAuditEvents() {
    String uploadXml = "<xml>\n"
        + "  <ToUserName>gh_abcdefg</ToUserName>\n"
        + "  <FromUserName>oABCD</FromUserName>\n"
        + "  <CreateTime>1686252550</CreateTime>\n"
        + "  <MsgType>event</MsgType>\n"
        + "  <Event>secvod_upload_event</Event>\n"
        + "  <upload_event>\n"
        + "    <media_id>20001</media_id>\n"
        + "    <source_context>abc12232</source_context>\n"
        + "    <errcode>0</errcode>\n"
        + "    <errmsg>OK</errmsg>\n"
        + "  </upload_event>\n"
        + "</xml>";
    WxMaMessage uploadMsg = WxMaMessage.fromXml(uploadXml);
    assertEquals(uploadMsg.getEvent(), WxMaConstants.EventType.SECVOD_UPLOAD_EVENT);
    assertNotNull(uploadMsg.getUploadEvent());
    assertEquals(uploadMsg.getUploadEvent().getMediaId(), Long.valueOf(20001L));
    assertEquals(uploadMsg.getUploadEvent().getSourceContext(), "abc12232");
    assertEquals(uploadMsg.getUploadEvent().getErrcode(), Integer.valueOf(0));
    assertEquals(uploadMsg.getUploadEvent().getErrmsg(), "OK");
    assertFalse(uploadMsg.getUploadEvent().toString().contains("abc12232"));

    String auditXml = "<xml>\n"
        + "  <ToUserName>gh_abcdefg</ToUserName>\n"
        + "  <FromUserName>oABCD</FromUserName>\n"
        + "  <CreateTime>1686252550</CreateTime>\n"
        + "  <MsgType>event</MsgType>\n"
        + "  <Event>secvod_audit_event</Event>\n"
        + "  <audit_event>\n"
        + "    <drama_id>20001</drama_id>\n"
        + "    <audit_detail>\n"
        + "      <status>3</status>\n"
        + "      <audit_type>0</audit_type>\n"
        + "      <create_time>168625255</create_time>\n"
        + "      <audit_time>168626255</audit_time>\n"
        + "    </audit_detail>\n"
        + "  </audit_event>\n"
        + "</xml>";
    WxMaMessage auditMsg = WxMaMessage.fromXml(auditXml);
    assertEquals(auditMsg.getEvent(), WxMaConstants.EventType.SECVOD_AUDIT_EVENT);
    assertNotNull(auditMsg.getAuditEvent());
    assertEquals(auditMsg.getAuditEvent().getDramaId(), Long.valueOf(20001L));
    assertEquals(auditMsg.getAuditEvent().getAuditDetail().getStatus(), Integer.valueOf(3));
    assertEquals(auditMsg.getAuditEvent().getAuditDetail().getAuditType(), Integer.valueOf(0));
    assertEquals(auditMsg.getAuditEvent().getAuditDetail().getCreateTime(), Long.valueOf(168625255L));
    assertEquals(auditMsg.getAuditEvent().getAuditDetail().getAuditTime(), Long.valueOf(168626255L));
    assertFalse(auditMsg.getAuditEvent().toString().contains("20001"));
  }

  @Test
  public void testLiveLongTermSubscriptionEvents() {
    String followXml = "<xml>\n"
        + "  <ToUserName><![CDATA[toUser]]></ToUserName>\n"
        + "  <FromUserName><![CDATA[fromUser]]></FromUserName>\n"
        + "  <CreateTime>1546924844</CreateTime>\n"
        + "  <MsgType><![CDATA[event]]></MsgType>\n"
        + "  <Event><![CDATA[wxalive_follow_notify]]></Event>\n"
        + "  <FollowNotify>\n"
        + "    <room_id>1</room_id>\n"
        + "    <user_openid><![CDATA[o-sub-secret]]></user_openid>\n"
        + "    <time>1546924844</time>\n"
        + "    <live_status>101</live_status>\n"
        + "    <action><![CDATA[add_follow]]></action>\n"
        + "  </FollowNotify>\n"
        + "</xml>";
    WxMaMessage followXmlMsg = WxMaMessage.fromXml(followXml);
    assertEquals(followXmlMsg.getEvent(), WxMaConstants.EventType.WXALIVE_FOLLOW_NOTIFY);
    assertNotNull(followXmlMsg.getFollowNotify());
    assertEquals(followXmlMsg.getFollowNotify().getRoomId(), Long.valueOf(1L));
    assertEquals(followXmlMsg.getFollowNotify().getUserOpenid(), "o-sub-secret");
    assertEquals(followXmlMsg.getFollowNotify().getTime(), Long.valueOf(1546924844L));
    assertEquals(followXmlMsg.getFollowNotify().getLiveStatus(), Integer.valueOf(101));
    assertEquals(followXmlMsg.getFollowNotify().getAction(), "add_follow");
    assertFalse(followXmlMsg.getFollowNotify().toString().contains("o-sub-secret"));

    String followFlatJson = "{\"ToUserName\":\"toUser\",\"FromUserName\":\"fromUser\","
        + "\"CreateTime\":1546924844,\"MsgType\":\"event\",\"Event\":\"wxalive_follow_notify\","
        + "\"room_id\":2,\"user_openid\":\"o-sub-2\",\"time\":1546924845,"
        + "\"live_status\":102,\"action\":\"del_follow\"}";
    WxMaMessage followJsonMsg = WxMaMessage.fromJson(followFlatJson);
    assertEquals(followJsonMsg.getRoomId(), Long.valueOf(2L));
    assertEquals(followJsonMsg.getUserOpenidLower(), "o-sub-2");
    assertEquals(followJsonMsg.getFollowTime(), Long.valueOf(1546924845L));
    assertEquals(followJsonMsg.getLiveStatus(), Integer.valueOf(102));
    assertEquals(followJsonMsg.getFollowAction(), "del_follow");

    String pushXml = "<xml>\n"
        + "  <ToUserName><![CDATA[toUser]]></ToUserName>\n"
        + "  <FromUserName><![CDATA[fromUser]]></FromUserName>\n"
        + "  <CreateTime>1606273828</CreateTime>\n"
        + "  <MsgType><![CDATA[event]]></MsgType>\n"
        + "  <Event><![CDATA[wxalive_push_message_notify]]></Event>\n"
        + "  <PushMessageApiNotify>\n"
        + "    <message_id><![CDATA[1622047360795164672]]></message_id>\n"
        + "    <room_id>10</room_id>\n"
        + "    <total_count>100</total_count>\n"
        + "    <success_count>95</success_count>\n"
        + "    <openid_error_count>1</openid_error_count>\n"
        + "    <relation_error_count>2</relation_error_count>\n"
        + "    <user_recv_limit_count>1</user_recv_limit_count>\n"
        + "    <internal_error_count>1</internal_error_count>\n"
        + "  </PushMessageApiNotify>\n"
        + "</xml>";
    WxMaMessage pushXmlMsg = WxMaMessage.fromXml(pushXml);
    assertEquals(pushXmlMsg.getEvent(), WxMaConstants.EventType.WXALIVE_PUSH_MESSAGE_NOTIFY);
    assertNotNull(pushXmlMsg.getPushMessageApiNotify());
    assertEquals(pushXmlMsg.getPushMessageApiNotify().getMessageId(), "1622047360795164672");
    assertEquals(pushXmlMsg.getPushMessageApiNotify().getRoomId(), Long.valueOf(10L));
    assertEquals(pushXmlMsg.getPushMessageApiNotify().getTotalCount(), Long.valueOf(100L));
    assertEquals(pushXmlMsg.getPushMessageApiNotify().getSuccessCount(), Long.valueOf(95L));
    assertEquals(pushXmlMsg.getPushMessageApiNotify().getOpenidErrorCount(), Long.valueOf(1L));
    assertEquals(pushXmlMsg.getPushMessageApiNotify().getRelationErrorCount(), Long.valueOf(2L));
    assertEquals(pushXmlMsg.getPushMessageApiNotify().getUserRecvLimitCount(), Long.valueOf(1L));
    assertEquals(pushXmlMsg.getPushMessageApiNotify().getInternalErrorCount(), Long.valueOf(1L));
    assertFalse(pushXmlMsg.getPushMessageApiNotify().toString().contains("1622047360795164672"));

    String pushFlatJson = "{\"ToUserName\":\"toUser\",\"FromUserName\":\"fromUser\","
        + "\"CreateTime\":1606273828,\"MsgType\":\"event\",\"Event\":\"wxalive_push_message_notify\","
        + "\"message_id\":\"m-2\",\"room_id\":20,\"total_count\":50,\"success_count\":48,"
        + "\"openid_error_count\":0,\"relation_error_count\":1,\"user_recv_limit_count\":1,"
        + "\"internal_error_count\":0}";
    WxMaMessage pushJsonMsg = WxMaMessage.fromJson(pushFlatJson);
    assertEquals(pushJsonMsg.getLiveMessageId(), "m-2");
    assertEquals(pushJsonMsg.getRoomId(), Long.valueOf(20L));
    assertEquals(pushJsonMsg.getTotalCount(), Long.valueOf(50L));
    assertEquals(pushJsonMsg.getSuccessCount(), Long.valueOf(48L));
    assertEquals(pushJsonMsg.getRelationErrorCount(), Long.valueOf(1L));
  }
}
