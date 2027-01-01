package me.chanjar.weixin.cp.audit;

import me.chanjar.weixin.cp.bean.message.WxCpTpXmlMessage;
import me.chanjar.weixin.cp.bean.message.WxCpXmlMessage;
import me.chanjar.weixin.cp.constant.WxCpConsts;
import me.chanjar.weixin.cp.constant.WxCpTpConsts;
import me.chanjar.weixin.cp.util.xml.XStreamTransformer;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Phase 5（P5-CP-EVENTS-P2）企业微信全部 42 项事件/回调 XML 解析与脱敏离线回归测试.
 */
public class WxCpPhase5EventsTest {

  @Test
  public void testBatchJobExportAndImportChainAndTpExport() {
    assertThat(WxCpConsts.BatchJobType.EXPORT_USER).isEqualTo("export_user");
    assertThat(WxCpConsts.BatchJobType.EXPORT_SIMPLE_USER).isEqualTo("export_simple_user");
    assertThat(WxCpConsts.BatchJobType.EXPORT_DEPARTMENT).isEqualTo("export_department");
    assertThat(WxCpConsts.BatchJobType.EXPORT_TAG).isEqualTo("export_tag");
    assertThat(WxCpConsts.BatchJobType.EXPORT_TAGUSER).isEqualTo("export_taguser");
    assertThat(WxCpConsts.BatchJobType.IMPORT_CHAIN_CONTACT).isEqualTo("import_chain_contact");
    assertThat(WxCpConsts.BatchJobType.SYNC_USER).isEqualTo("sync_user");

    // 95797 上下游异步任务完成通知
    String chainJobXml = "<xml>"
      + "<ToUserName><![CDATA[SECRET_CORP_CHAIN]]></ToUserName>"
      + "<FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>1425284517</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[batch_job_result]]></Event>"
      + "<BatchJob>"
      + "<JobId><![CDATA[job_chain_1]]></JobId>"
      + "<JobType><![CDATA[import_chain_contact]]></JobType>"
      + "<ErrCode>0</ErrCode>"
      + "<ErrMsg><![CDATA[SECRET_CHAIN_ERR]]></ErrMsg>"
      + "</BatchJob>"
      + "</xml>";
    WxCpXmlMessage chainMsg = WxCpXmlMessage.fromXml(chainJobXml, "1");
    assertThat(chainMsg.getEvent()).isEqualTo(WxCpConsts.EventType.BATCH_JOB_RESULT);
    assertThat(chainMsg.getBatchJob().getJobType()).isEqualTo(WxCpConsts.BatchJobType.IMPORT_CHAIN_CONTACT);
    assertThat(chainMsg.toString()).doesNotContain("SECRET_CORP_CHAIN", "SECRET_CHAIN_ERR");
    assertThat(chainMsg.getBatchJob().toString()).doesNotContain("SECRET_CHAIN_ERR");

    // 94956 / 91135 第三方导出/异步任务完成通知
    String tpExportXml = "<xml>"
      + "<SuiteId><![CDATA[ww543f52cb62809e5a]]></SuiteId>"
      + "<InfoType><![CDATA[batch_job_result]]></InfoType>"
      + "<TimeStamp>1628653600</TimeStamp>"
      + "<BatchJob>"
      + "<JobId><![CDATA[job_tp_export]]></JobId>"
      + "<JobType><![CDATA[export_taguser]]></JobType>"
      + "<ErrCode>0</ErrCode>"
      + "<ErrMsg><![CDATA[SECRET_TP_BATCH_ERR]]></ErrMsg>"
      + "</BatchJob>"
      + "</xml>";
    WxCpTpXmlMessage tpMsg = WxCpTpXmlMessage.fromXml(tpExportXml);
    assertThat(tpMsg.getInfoType()).isEqualTo(WxCpTpConsts.InfoType.BATCH_JOB_RESULT);
    assertThat(tpMsg.getBatchJob().getJobId()).isEqualTo("job_tp_export");
    assertThat(tpMsg.getBatchJob().getJobType()).isEqualTo(WxCpConsts.BatchJobType.EXPORT_TAGUSER);
    assertThat(tpMsg.getBatchJob().toString()).doesNotContain("SECRET_TP_BATCH_ERR");
  }

  @Test
  public void testMessageFormatAppTypeAndViewMiniprogramAndRedaction() {
    assertThat(WxCpConsts.EventType.VIEW_MINIPROGRAM).isEqualTo("view_miniprogram");

    // 90240 LOCATION + AppType & location_select + AppType & view_miniprogram
    String locEventXml = "<xml>"
      + "<ToUserName><![CDATA[SECRET_CORP]]></ToUserName>"
      + "<FromUserName><![CDATA[SECRET_FROM_USER]]></FromUserName>"
      + "<CreateTime>123456789</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[LOCATION]]></Event>"
      + "<Latitude>23.104</Latitude>"
      + "<Longitude>113.320</Longitude>"
      + "<Precision>65.000</Precision>"
      + "<AgentID>1</AgentID>"
      + "<AppType><![CDATA[wxwork]]></AppType>"
      + "</xml>";
    WxCpXmlMessage locEvent = WxCpXmlMessage.fromXml(locEventXml, "1");
    assertThat(locEvent.getAppType()).isEqualTo("wxwork");
    assertThat(locEvent.toString()).doesNotContain("SECRET_CORP", "SECRET_FROM_USER");

    String locSelectXml = "<xml>"
      + "<ToUserName><![CDATA[SECRET_CORP]]></ToUserName>"
      + "<FromUserName><![CDATA[SECRET_FROM_USER]]></FromUserName>"
      + "<CreateTime>1408091189</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[location_select]]></Event>"
      + "<EventKey><![CDATA[6]]></EventKey>"
      + "<SendLocationInfo><Location_X><![CDATA[23.10]]></Location_X><Location_Y><![CDATA[113.32]]></Location_Y>"
      + "<Scale><![CDATA[15]]></Scale><Label><![CDATA[SECRET_ADDR_LABEL]]></Label><Poiname><![CDATA[SECRET_POI]]></Poiname>"
      + "</SendLocationInfo>"
      + "<AgentID>1</AgentID>"
      + "<AppType><![CDATA[wxwork]]></AppType>"
      + "</xml>";
    WxCpXmlMessage locSelect = WxCpXmlMessage.fromXml(locSelectXml, "1");
    assertThat(locSelect.getAppType()).isEqualTo("wxwork");
    assertThat(locSelect.getSendLocationInfo().getLabel()).isEqualTo("SECRET_ADDR_LABEL");
    assertThat(locSelect.getSendLocationInfo().toString()).doesNotContain("SECRET_ADDR_LABEL", "SECRET_POI", "23.10");
    assertThat(locSelect.toString()).doesNotContain("SECRET_ADDR_LABEL", "SECRET_POI", "SECRET_FROM_USER");

    String miniXml = "<xml>"
      + "<ToUserName><![CDATA[toUser]]></ToUserName>"
      + "<FromUserName><![CDATA[FromUser]]></FromUserName>"
      + "<CreateTime>123456789</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[view_miniprogram]]></Event>"
      + "<EventKey><![CDATA[pages/index]]></EventKey>"
      + "<AgentID>1</AgentID>"
      + "</xml>";
    WxCpXmlMessage miniMsg = WxCpXmlMessage.fromXml(miniXml, "1");
    assertThat(miniMsg.getEvent()).isEqualTo(WxCpConsts.EventType.VIEW_MINIPROGRAM);
    assertThat(miniMsg.getEventKey()).isEqualTo("pages/index");

    // 90375 / 96467 第三方与代开发普通位置/文本消息
    String tpLocMsgXml = "<xml>"
      + "<ToUserName><![CDATA[SECRET_TP_CORP]]></ToUserName>"
      + "<FromUserName><![CDATA[SECRET_TP_USER]]></FromUserName>"
      + "<CreateTime>1351776360</CreateTime>"
      + "<MsgType><![CDATA[location]]></MsgType>"
      + "<Location_X>23.134</Location_X>"
      + "<Location_Y>113.358</Location_Y>"
      + "<Scale>20</Scale>"
      + "<Label><![CDATA[位置信息]]></Label>"
      + "<MsgId>1234567890123456</MsgId>"
      + "<AgentID>1</AgentID>"
      + "<AppType><![CDATA[wxwork]]></AppType>"
      + "</xml>";
    WxCpTpXmlMessage tpLoc = WxCpTpXmlMessage.fromXml(tpLocMsgXml);
    assertThat(tpLoc.getMsgType()).isEqualTo("location");
    assertThat(tpLoc.getAppType()).isEqualTo("wxwork");
    assertThat(tpLoc.toString()).doesNotContain("SECRET_TP_CORP", "SECRET_TP_USER");
  }

  @Test
  public void testKfAccountAuthChangeMultiNodesAndMasking() {
    // 97712 多个 AuthAddOpenKfId 与多个 AuthDelOpenKfId 节点解析（修复前会抛 IllegalArgumentException）
    String multiKfXml = "<xml>"
      + "<ToUserName><![CDATA[SECRET_KF_CORP]]></ToUserName>"
      + "<FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>1348831860</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[kf_account_auth_change]]></Event>"
      + "<AuthAddOpenKfId><![CDATA[wk_add_1]]></AuthAddOpenKfId>"
      + "<AuthAddOpenKfId><![CDATA[wk_add_2]]></AuthAddOpenKfId>"
      + "<AuthDelOpenKfId><![CDATA[wk_del_1]]></AuthDelOpenKfId>"
      + "<AuthDelOpenKfId><![CDATA[wk_del_2]]></AuthDelOpenKfId>"
      + "</xml>";

    WxCpXmlMessage msg = WxCpXmlMessage.fromXml(multiKfXml, "1");
    assertThat(msg.getEvent()).isEqualTo(WxCpConsts.EventType.KF_ACCOUNT_AUTH_CHANGE);
    assertThat(msg.getAuthAddOpenKfIds()).containsExactly("wk_add_1", "wk_add_2");
    assertThat(msg.getAuthDelOpenKfIds()).containsExactly("wk_del_1", "wk_del_2");
    assertThat(msg.getAuthAddOpenKfId()).isEqualTo("wk_add_1,wk_add_2");
    assertThat(msg.getAuthDelOpenKfId()).isEqualTo("wk_del_1,wk_del_2");
    assertThat(msg.toString()).doesNotContain("wk_add_1", "wk_del_2", "SECRET_KF_CORP");

    // 单节点通过 XStreamTransformer.fromXml 直接调用也保持向后兼容
    String singleKfXml = "<xml>"
      + "<ToUserName><![CDATA[toUser]]></ToUserName>"
      + "<FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>1348831860</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[kf_account_auth_change]]></Event>"
      + "<AuthAddOpenKfId><![CDATA[wkxxxx1]]></AuthAddOpenKfId>"
      + "<AuthDelOpenKfId><![CDATA[wkxxxx2]]></AuthDelOpenKfId>"
      + "</xml>";
    WxCpXmlMessage singleMsg = XStreamTransformer.fromXml(WxCpXmlMessage.class, singleKfXml);
    assertThat(singleMsg.getAuthAddOpenKfId()).isEqualTo("wkxxxx1");
    assertThat(singleMsg.getAuthDelOpenKfId()).isEqualTo("wkxxxx2");
  }

  @Test
  public void testCalendarScheduleMeetingRoomLivingAndSchoolCallbacks() {
    // 97728 / 97730 / 97731 / 97732 / 98111 日历与日程回调
    String modCalXml = "<xml><ToUserName><![CDATA[corp]]></ToUserName><FromUserName><![CDATA[SECRET_CAL_UID]]></FromUserName>"
      + "<CreateTime>1348831860</CreateTime><MsgType><![CDATA[event]]></MsgType><Event><![CDATA[modify_calendar]]></Event>"
      + "<CalId><![CDATA[cal_1]]></CalId></xml>";
    WxCpXmlMessage modCal = WxCpXmlMessage.fromXml(modCalXml, "1");
    assertThat(modCal.getEvent()).isEqualTo(WxCpConsts.EventType.MODIFY_CALENDAR);
    assertThat(modCal.getCalId()).isEqualTo("cal_1");
    assertThat(modCal.toString()).doesNotContain("SECRET_CAL_UID");

    String delCalXml = modCalXml.replace("modify_calendar", "delete_calendar");
    assertThat(WxCpXmlMessage.fromXml(delCalXml, "1").getEvent()).isEqualTo(WxCpConsts.EventType.DELETE_CALENDAR);

    String modSchedXml = "<xml><ToUserName><![CDATA[corp]]></ToUserName><FromUserName><![CDATA[SECRET_SCH_UID]]></FromUserName>"
      + "<CreateTime>1348831860</CreateTime><MsgType><![CDATA[event]]></MsgType><Event><![CDATA[modify_schedule]]></Event>"
      + "<CalId><![CDATA[cal_1]]></CalId><ScheduleId><![CDATA[sched_1]]></ScheduleId></xml>";
    WxCpXmlMessage modSched = WxCpXmlMessage.fromXml(modSchedXml, "1");
    assertThat(modSched.getEvent()).isEqualTo(WxCpConsts.EventType.MODIFY_SCHEDULE);
    assertThat(modSched.getScheduleId()).isEqualTo("sched_1");

    assertThat(WxCpXmlMessage.fromXml(modSchedXml.replace("modify_schedule", "delete_schedule"), "1").getEvent())
      .isEqualTo(WxCpConsts.EventType.DELETE_SCHEDULE);
    assertThat(WxCpXmlMessage.fromXml(modSchedXml.replace("modify_schedule", "respond_schedule"), "1").getEvent())
      .isEqualTo(WxCpConsts.EventType.RESPOND_SCHEDULE);

    // 95333 会议室预定与取消回调
    String bookRoomXml = "<xml><ToUserName><![CDATA[corp]]></ToUserName><FromUserName><![CDATA[SECRET_ROOM_UID]]></FromUserName>"
      + "<CreateTime>1348831860</CreateTime><MsgType><![CDATA[event]]></MsgType><Event><![CDATA[book_meeting_room]]></Event>"
      + "<MeetingRoomId>12</MeetingRoomId><BookingId><![CDATA[bk_1]]></BookingId></xml>";
    WxCpXmlMessage bookRoom = WxCpXmlMessage.fromXml(bookRoomXml, "1");
    assertThat(bookRoom.getEvent()).isEqualTo(WxCpConsts.EventType.BOOK_MEETING_ROOM);
    assertThat(bookRoom.getMeetingRoomId()).isEqualTo("12");
    assertThat(bookRoom.getBookingId()).isEqualTo("bk_1");
    assertThat(bookRoom.toString()).doesNotContain("SECRET_ROOM_UID");

    WxCpXmlMessage cancelRoom = WxCpXmlMessage.fromXml(bookRoomXml.replace("book_meeting_room", "cancel_meeting_room"), "1");
    assertThat(cancelRoom.getEvent()).isEqualTo(WxCpConsts.EventType.CANCEL_MEETING_ROOM);

    // 94145 直播回调
    String livingXml = "<xml><ToUserName><![CDATA[corp]]></ToUserName><FromUserName><![CDATA[SECRET_LIV_UID]]></FromUserName>"
      + "<CreateTime>1348831860</CreateTime><MsgType><![CDATA[event]]></MsgType><Event><![CDATA[living_status_change]]></Event>"
      + "<LivingId><![CDATA[living_1]]></LivingId><Status>1</Status><AgentID>1</AgentID></xml>";
    WxCpXmlMessage livingMsg = WxCpXmlMessage.fromXml(livingXml, "1");
    assertThat(livingMsg.getEvent()).isEqualTo(WxCpConsts.EventType.LIVING_STATUS_CHANGE);
    assertThat(livingMsg.getLivingId()).isEqualTo("living_1");
    assertThat(livingMsg.getStatus()).isEqualTo("1");

    // 92052 家校部门变更回调
    String schoolDeptXml = "<xml><ToUserName><![CDATA[corp]]></ToUserName><FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>1403610513</CreateTime><MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[change_school_contact]]></Event><ChangeType><![CDATA[create_department]]></ChangeType>"
      + "<Id><![CDATA[101]]></Id></xml>";
    WxCpXmlMessage schoolDept = WxCpXmlMessage.fromXml(schoolDeptXml, "1");
    assertThat(schoolDept.getEvent()).isEqualTo(WxCpConsts.EventType.CHANGE_SCHOOL_CONTACT);
    assertThat(schoolDept.getChangeType()).isEqualTo(WxCpConsts.SchoolContactChangeType.CREATE_DEPARTMENT);
    assertThat(schoolDept.getId()).isEqualTo("101");
  }

  @Test
  public void testContactAndExternalAndTpOrderAndAuthExtraInfo() {
    // 90970 / 96303 / 96304 成员敏感信息与标签变更 PII 全脱敏
    String contactXml = "<xml>"
      + "<ToUserName><![CDATA[SECRET_CORP_C]]></ToUserName><FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>1403610513</CreateTime><MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[change_contact]]></Event><ChangeType>create_user</ChangeType>"
      + "<UserID><![CDATA[SECRET_UID_C]]></UserID><NewUserID><![CDATA[SECRET_NEW_UID]]></NewUserID>"
      + "<Name><![CDATA[SECRET_NAME_C]]></Name><Mobile>13800138000</Mobile>"
      + "<Email><![CDATA[secret@example.com]]></Email><BizMail><![CDATA[biz@example.com]]></BizMail>"
      + "<Telephone><![CDATA[020-88887777]]></Telephone><Address><![CDATA[SECRET_HOME_ADDR]]></Address>"
      + "<Avatar><![CDATA[https://avatar.test/0]]></Avatar>"
      + "</xml>";
    WxCpXmlMessage contact = WxCpXmlMessage.fromXml(contactXml, "1");
    assertThat(contact.getUserId()).isEqualTo("SECRET_UID_C");
    assertThat(contact.getMobile()).isEqualTo("13800138000");
    assertThat(contact.toString())
      .doesNotContain("SECRET_UID_C", "SECRET_NEW_UID", "SECRET_NAME_C", "13800138000",
        "secret@example.com", "biz@example.com", "020-88887777", "SECRET_HOME_ADDR", "https://avatar.test/0");

    // 91930 / 91932 / 91933 / 99388 / 99390 收银台改单、退款、版本变更回调
    String changeOrderXml = "<xml><SuiteId><![CDATA[ww_suite]]></SuiteId><PaidCorpId><![CDATA[SECRET_PAID_CORP]]></PaidCorpId>"
      + "<InfoType><![CDATA[change_order]]></InfoType><TimeStamp>1403610513</TimeStamp>"
      + "<OldOrderId><![CDATA[SECRET_OLD_ORD]]></OldOrderId><NewOrderId><![CDATA[SECRET_NEW_ORD]]></NewOrderId></xml>";
    WxCpTpXmlMessage changeOrder = WxCpTpXmlMessage.fromXml(changeOrderXml);
    assertThat(changeOrder.getInfoType()).isEqualTo(WxCpTpConsts.InfoType.CHANGE_ORDER);
    assertThat(changeOrder.getOldOrderId()).isEqualTo("SECRET_OLD_ORD");
    assertThat(changeOrder.getNewOrderId()).isEqualTo("SECRET_NEW_ORD");
    assertThat(changeOrder.toString()).doesNotContain("SECRET_PAID_CORP", "SECRET_OLD_ORD", "SECRET_NEW_ORD");

    String refundXml = "<xml><SuiteId><![CDATA[ww_suite]]></SuiteId><PaidCorpId><![CDATA[SECRET_PAID_CORP]]></PaidCorpId>"
      + "<InfoType><![CDATA[refund]]></InfoType><TimeStamp>1403610513</TimeStamp>"
      + "<OrderId><![CDATA[SECRET_REFUND_ORD]]></OrderId></xml>";
    WxCpTpXmlMessage refund = WxCpTpXmlMessage.fromXml(refundXml);
    assertThat(refund.getInfoType()).isEqualTo(WxCpTpConsts.InfoType.REFUND);
    assertThat(refund.getOrderId()).isEqualTo("SECRET_REFUND_ORD");
    assertThat(refund.toString()).doesNotContain("SECRET_PAID_CORP", "SECRET_REFUND_ORD");

    String changeEditionXml = "<xml><SuiteId><![CDATA[ww_suite]]></SuiteId><PaidCorpId><![CDATA[SECRET_PAID_CORP]]></PaidCorpId>"
      + "<InfoType><![CDATA[change_editon]]></InfoType><TimeStamp>1403610513</TimeStamp></xml>";
    WxCpTpXmlMessage changeEdition = WxCpTpXmlMessage.fromXml(changeEditionXml);
    assertThat(changeEdition.getInfoType()).isEqualTo(WxCpTpConsts.InfoType.CHANGE_EDITION);
    assertThat(changeEdition.toString()).doesNotContain("SECRET_PAID_CORP");

    // 99401 / 99487 / 100964 / 100965 微信客服组件/获客助手/授权通知含 ExtraInfo.AuthOpenKfIdList
    String kfAuthXml = "<xml><SuiteId><![CDATA[ww_kf_suite]]></SuiteId>"
      + "<AuthCode><![CDATA[SECRET_AUTH_CODE]]></AuthCode><InfoType><![CDATA[create_auth]]></InfoType>"
      + "<TimeStamp>1403610513</TimeStamp><State><![CDATA[SECRET_STATE]]></State>"
      + "<ExtraInfo><AuthOpenKfIdList><OpenKfId><![CDATA[SECRET_KF_1]]></OpenKfId>"
      + "<OpenKfId><![CDATA[SECRET_KF_2]]></OpenKfId></AuthOpenKfIdList></ExtraInfo></xml>";
    WxCpTpXmlMessage kfAuth = WxCpTpXmlMessage.fromXml(kfAuthXml);
    assertThat(kfAuth.getInfoType()).isEqualTo(WxCpTpConsts.InfoType.CREATE_AUTH);
    assertThat(kfAuth.getExtraInfo().getAuthOpenKfIdList().getOpenKfIdList())
      .containsExactly("SECRET_KF_1", "SECRET_KF_2");
    assertThat(kfAuth.toString()).doesNotContain("SECRET_AUTH_CODE", "SECRET_STATE", "SECRET_KF_1", "SECRET_KF_2");
    assertThat(kfAuth.getExtraInfo().toString()).doesNotContain("SECRET_KF_1");
    assertThat(kfAuth.getExtraInfo().getAuthOpenKfIdList().toString()).doesNotContain("SECRET_KF_1");

    // 90640 / 90641 / 92655 / 92656 第三方部门与标签变更
    String tpPartyXml = "<xml><SuiteId><![CDATA[ww_suite]]></SuiteId><AuthCorpId><![CDATA[ww_auth]]></AuthCorpId>"
      + "<InfoType><![CDATA[change_contact]]></InfoType><TimeStamp>1403610513</TimeStamp>"
      + "<ChangeType><![CDATA[create_party]]></ChangeType><Id>2</Id><Name><![CDATA[SECRET_DEPT_NAME]]></Name>"
      + "<ParentId><![CDATA[1]]></ParentId><Order>1</Order></xml>";
    WxCpTpXmlMessage tpParty = WxCpTpXmlMessage.fromXml(tpPartyXml);
    assertThat(tpParty.getInfoType()).isEqualTo(WxCpTpConsts.InfoType.CHANGE_CONTACT);
    assertThat(tpParty.getChangeType()).isEqualTo(WxCpConsts.ContactChangeType.CREATE_PARTY);
    assertThat(tpParty.toString()).doesNotContain("SECRET_DEPT_NAME");

    String tpTagXml = "<xml><SuiteId><![CDATA[ww_suite]]></SuiteId><AuthCorpId><![CDATA[ww_auth]]></AuthCorpId>"
      + "<InfoType><![CDATA[change_contact]]></InfoType><TimeStamp>1403610513</TimeStamp>"
      + "<ChangeType><![CDATA[update_tag]]></ChangeType><TagId>1</TagId>"
      + "<AddUserItems><![CDATA[SECRET_ADD_U1,SECRET_ADD_U2]]></AddUserItems>"
      + "<DelUserItems><![CDATA[SECRET_DEL_U1]]></DelUserItems>"
      + "<AddPartyItems><![CDATA[1,2]]></AddPartyItems><DelPartyItems><![CDATA[3,4]]></DelPartyItems></xml>";
    WxCpTpXmlMessage tpTag = WxCpTpXmlMessage.fromXml(tpTagXml);
    assertThat(tpTag.getTagId()).isEqualTo(1);
    assertThat(tpTag.getAddUserItems()).containsExactly("SECRET_ADD_U1", "SECRET_ADD_U2");
    assertThat(tpTag.toString()).doesNotContain("SECRET_ADD_U1", "SECRET_DEL_U1");
  }

  @Test
  public void testNestedSubFieldsAndOpenKfIdOuterToStringRedaction() {
    String meetingNestedXml = "<xml>"
      + "<ToUserName><![CDATA[SECRET_MEET_CORP]]></ToUserName>"
      + "<FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>1700000000</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[meeting_change]]></Event>"
      + "<MeetingId><![CDATA[meet_1]]></MeetingId>"
      + "<MraAddress><Protocol>1</Protocol><DialString><![CDATA[SECRET_SIP_DIAL]]></DialString></MraAddress>"
      + "<WarmUpInfo><WarmUpPicture>pic1</WarmUpPicture><UploadStatus>0</UploadStatus>"
      + "<ErrorMsg><![CDATA[SECRET_WARMUP_ERR]]></ErrorMsg></WarmUpInfo>"
      + "<UploadInfo><MediumUrl>url1</MediumUrl><MediumType>1</MediumType><UploadStatus>0</UploadStatus>"
      + "<ErrorMsg><![CDATA[SECRET_UPLOAD_ERR_1]]></ErrorMsg></UploadInfo>"
      + "<UploadInfo><MediumUrl>url2</MediumUrl><MediumType>2</MediumType><UploadStatus>0</UploadStatus>"
      + "<ErrorMsg><![CDATA[SECRET_UPLOAD_ERR_2]]></ErrorMsg></UploadInfo>"
      + "<BatchJob><JobId>job_1</JobId><JobType>export_user</JobType><ErrCode>1</ErrCode>"
      + "<ErrMsg><![CDATA[SECRET_JOB_ERR]]></ErrMsg></BatchJob>"
      + "</xml>";
    WxCpXmlMessage nestedMsg = WxCpXmlMessage.fromXml(meetingNestedXml, "1");
    assertThat(nestedMsg.getMraAddress().getDialString()).isEqualTo("SECRET_SIP_DIAL");
    assertThat(nestedMsg.getWarmUpInfo().getErrorMsg()).isEqualTo("SECRET_WARMUP_ERR");
    assertThat(nestedMsg.getUploadInfo()).hasSize(2);
    assertThat(nestedMsg.getUploadInfo().get(0).getErrorMsg()).isEqualTo("SECRET_UPLOAD_ERR_1");
    assertThat(nestedMsg.getBatchJob().getErrMsg()).isEqualTo("SECRET_JOB_ERR");

    String outerStr = nestedMsg.toString();
    assertThat(outerStr)
      .doesNotContain("SECRET_MEET_CORP", "SECRET_SIP_DIAL", "SECRET_WARMUP_ERR",
        "SECRET_UPLOAD_ERR_1", "SECRET_UPLOAD_ERR_2", "SECRET_JOB_ERR")
      .contains("meet_1", "job_1", "pic1", "url1");

    // 确认未修改原对象字段与 allFieldsMap
    assertThat(nestedMsg.getMraAddress().getDialString()).isEqualTo("SECRET_SIP_DIAL");
    assertThat(nestedMsg.getAllFieldsMap().get("BatchJob")).isNotNull();

    // P2: OpenKfId 外层 toString() 与 allFieldsMap 同步脱敏
    String kfMsgXml = "<xml>"
      + "<ToUserName><![CDATA[SECRET_KF_TO]]></ToUserName>"
      + "<CreateTime>1348831860</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[kf_msg_or_event]]></Event>"
      + "<Token><![CDATA[SECRET_KF_TOKEN]]></Token>"
      + "<OpenKfId><![CDATA[SECRET_OPEN_KF_ID]]></OpenKfId>"
      + "</xml>";
    WxCpXmlMessage kfMsg = WxCpXmlMessage.fromXml(kfMsgXml, "1");
    assertThat(kfMsg.getOpenKfId()).isEqualTo("SECRET_OPEN_KF_ID");
    assertThat(kfMsg.toString()).doesNotContain("SECRET_KF_TO", "SECRET_KF_TOKEN", "SECRET_OPEN_KF_ID");
  }
}
