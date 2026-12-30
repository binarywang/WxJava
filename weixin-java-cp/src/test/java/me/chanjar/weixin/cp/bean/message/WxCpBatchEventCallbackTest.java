package me.chanjar.weixin.cp.bean.message;

import java.util.Arrays;
import java.util.Collections;
import me.chanjar.weixin.cp.constant.WxCpConsts;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

public class WxCpBatchEventCallbackTest {

  @Test
  public void shouldParseChangeChainEvents() {
    String spaceXml = "<xml>"
      + "<ToUserName><![CDATA[corp1]]></ToUserName>"
      + "<FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>1403610513</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[change_chain]]></Event>"
      + "<ChangeType><![CDATA[create_chain]]></ChangeType>"
      + "<ChainId><![CDATA[chain_1]]></ChainId>"
      + "</xml>";
    WxCpXmlMessage spaceMsg = WxCpXmlMessage.fromXml(spaceXml, "app");
    assertEquals(spaceMsg.getEvent(), WxCpConsts.EventType.CHANGE_CHAIN);
    assertEquals(spaceMsg.getChangeType(), WxCpConsts.ChainChangeType.CREATE_CHAIN);
    assertEquals(spaceMsg.getChainId(), "chain_1");

    String groupXml = "<xml>"
      + "<ToUserName><![CDATA[corp1]]></ToUserName>"
      + "<FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>1403610513</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[change_chain]]></Event>"
      + "<ChangeType><![CDATA[create_group]]></ChangeType>"
      + "<ChainId><![CDATA[chain_1]]></ChainId>"
      + "<GroupIds><GroupId>5</GroupId><GroupId>6</GroupId></GroupIds>"
      + "</xml>";
    WxCpXmlMessage groupMsg = WxCpXmlMessage.fromXml(groupXml, "app");
    assertEquals(groupMsg.getChangeType(), WxCpConsts.ChainChangeType.CREATE_GROUP);
    assertEquals(groupMsg.getGroupIds(), Arrays.asList(5L, 6L));

    String corpXml = "<xml>"
      + "<ToUserName><![CDATA[corp1]]></ToUserName>"
      + "<FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>1403610513</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[change_chain]]></Event>"
      + "<ChangeType><![CDATA[corp_join]]></ChangeType>"
      + "<ChainId><![CDATA[chain_1]]></ChainId>"
      + "<CorpIds><CorpId><![CDATA[c1]]></CorpId><CorpId><![CDATA[c2]]></CorpId></CorpIds>"
      + "</xml>";
    WxCpXmlMessage corpMsg = WxCpXmlMessage.fromXml(corpXml, "app");
    assertEquals(corpMsg.getChangeType(), WxCpConsts.ChainChangeType.CORP_JOIN);
    assertEquals(corpMsg.getCorpIds(), Arrays.asList("c1", "c2"));
  }

  @Test
  public void shouldParseSecurityChangeDomainIpEvent() {
    String xml = "<xml>"
      + "<ToUserName><![CDATA[corp1]]></ToUserName>"
      + "<FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>1403610513</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[security]]></Event>"
      + "<ChangeType><![CDATA[change_domain_ip]]></ChangeType>"
      + "</xml>";
    WxCpXmlMessage msg = WxCpXmlMessage.fromXml(xml, "app");
    assertEquals(msg.getEvent(), WxCpConsts.EventType.SECURITY);
    assertEquals(msg.getChangeType(), WxCpConsts.SecurityChangeType.CHANGE_DOMAIN_IP);
  }

  @Test
  public void shouldParseProgramNotifyEvent() {
    String xml = "<xml>"
      + "<ToUserName><![CDATA[corp1]]></ToUserName>"
      + "<FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>1348831860</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[program_notify]]></Event>"
      + "<NotifyId><![CDATA[notify_123]]></NotifyId>"
      + "<NotifyScene>1</NotifyScene>"
      + "</xml>";
    WxCpXmlMessage msg = WxCpXmlMessage.fromXml(xml, "app");
    assertEquals(msg.getEvent(), WxCpConsts.EventType.PROGRAM_NOTIFY);
    assertEquals(msg.getNotifyId(), "notify_123");
    assertEquals(msg.getNotifyScene(), Integer.valueOf(1));
  }

  @Test
  public void shouldParseWeDocAndSmartSheetEvents() {
    String docXml = "<xml><ToUserName><![CDATA[c1]]></ToUserName><FromUserName><![CDATA[u1]]></FromUserName>"
      + "<CreateTime>1700000000</CreateTime><MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[doc_change]]></Event><ChangeType><![CDATA[doc_member_change]]></ChangeType>"
      + "<DocId><![CDATA[DOC_1]]></DocId></xml>";
    WxCpXmlMessage docMsg = WxCpXmlMessage.fromXml(docXml, "app");
    assertEquals(docMsg.getEvent(), WxCpConsts.EventType.DOC_CHANGE);
    assertEquals(docMsg.getChangeType(), WxCpConsts.DocChangeType.DOC_MEMBER_CHANGE);
    assertEquals(docMsg.getDocIds(), Collections.singletonList("DOC_1"));

    String multiDocXml = "<xml><ToUserName><![CDATA[c1]]></ToUserName><FromUserName><![CDATA[u1]]></FromUserName>"
      + "<CreateTime>1700000000</CreateTime><MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[doc_change]]></Event><ChangeType><![CDATA[delete_doc]]></ChangeType>"
      + "<DocId><![CDATA[DOC_1]]></DocId><DocId><![CDATA[DOC_2]]></DocId></xml>";
    assertEquals(WxCpXmlMessage.fromXml(multiDocXml, "app").getDocIds(), Arrays.asList("DOC_1", "DOC_2"));

    String formXml = "<xml><ToUserName><![CDATA[c1]]></ToUserName><FromUserName><![CDATA[u1]]></FromUserName>"
      + "<CreateTime>1700000000</CreateTime><MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[doc_change]]></Event><ChangeType><![CDATA[form_complete]]></ChangeType>"
      + "<FormId><![CDATA[FORM_1]]></FormId><FormId><![CDATA[FORM_2]]></FormId></xml>";
    WxCpXmlMessage formMsg = WxCpXmlMessage.fromXml(formXml, "app");
    assertEquals(formMsg.getChangeType(), WxCpConsts.DocChangeType.FORM_COMPLETE);
    assertEquals(formMsg.getFormIds(), Arrays.asList("FORM_1", "FORM_2"));

    String sheetFieldXml = "<xml><ToUserName><![CDATA[c1]]></ToUserName><FromUserName><![CDATA[u1]]></FromUserName>"
      + "<CreateTime>1700000000</CreateTime><MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[smart_sheet_change]]></Event><ChangeType><![CDATA[add_filed]]></ChangeType>"
      + "<DocId><![CDATA[DOC_2]]></DocId><SheetId><![CDATA[SHEET_1]]></SheetId>"
      + "<FieldId><![CDATA[FIELD_1]]></FieldId><FieldId><![CDATA[FIELD_2]]></FieldId></xml>";
    WxCpXmlMessage fieldMsg = WxCpXmlMessage.fromXml(sheetFieldXml, "app");
    assertEquals(fieldMsg.getEvent(), WxCpConsts.EventType.SMART_SHEET_CHANGE);
    assertEquals(fieldMsg.getChangeType(), WxCpConsts.SmartSheetChangeType.ADD_FIELD);
    assertEquals(fieldMsg.getDocIds(), Collections.singletonList("DOC_2"));
    assertEquals(fieldMsg.getSheetId(), "SHEET_1");
    assertEquals(fieldMsg.getFieldIds(), Arrays.asList("FIELD_1", "FIELD_2"));

    String sheetRecordXml = "<xml><ToUserName><![CDATA[c1]]></ToUserName><FromUserName><![CDATA[u1]]></FromUserName>"
      + "<CreateTime>1700000000</CreateTime><MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[smart_sheet_change]]></Event><ChangeType><![CDATA[update_record]]></ChangeType>"
      + "<DocId><![CDATA[DOC_2]]></DocId><SheetId><![CDATA[SHEET_1]]></SheetId>"
      + "<RecordId><![CDATA[REC_1]]></RecordId><RecordId><![CDATA[REC_2]]></RecordId></xml>";
    WxCpXmlMessage recMsg = WxCpXmlMessage.fromXml(sheetRecordXml, "app");
    assertEquals(recMsg.getChangeType(), WxCpConsts.SmartSheetChangeType.UPDATE_RECORD);
    assertEquals(recMsg.getRecordIds(), Arrays.asList("REC_1", "REC_2"));
  }

  @Test
  public void shouldParseVipAccountApprovalEvents() {
    String submitXml = "<xml><ToUserName><![CDATA[c1]]></ToUserName><FromUserName><![CDATA[u1]]></FromUserName>"
      + "<CreateTime>1715681559</CreateTime><MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[submit_vip_account_approval]]></Event>"
      + "<ApplyReason><![CDATA[需要更多微盘空间]]></ApplyReason>"
      + "<BusinessType>3</BusinessType><ApplyId><![CDATA[APP_1]]></ApplyId><AgentID>1</AgentID></xml>";
    WxCpXmlMessage submitMsg = WxCpXmlMessage.fromXml(submitXml);
    assertEquals(submitMsg.getEvent(), WxCpConsts.EventType.SUBMIT_VIP_ACCOUNT_APPROVAL);
    assertEquals(submitMsg.getApplyReason(), "需要更多微盘空间");
    assertEquals(submitMsg.getBusinessType(), Integer.valueOf(3));
    assertEquals(submitMsg.getApplyId(), "APP_1");
    assertEquals(submitMsg.getAgentId(), "1");
    assertFalse(submitMsg.toString().contains("需要更多微盘空间"));
    assertFalse(submitMsg.toString().contains("applyReason"));
    assertFalse(submitMsg.toString().contains("ApplyReason"));

    String finishXml = "<xml><ToUserName><![CDATA[c1]]></ToUserName><FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>1715681559</CreateTime><MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[finish_vip_account_approval]]></Event>"
      + "<FinishType>2</FinishType><ApplyId><![CDATA[APP_1]]></ApplyId><AgentID>1</AgentID></xml>";
    WxCpXmlMessage finishMsg = WxCpXmlMessage.fromXml(finishXml);
    assertEquals(finishMsg.getEvent(), WxCpConsts.EventType.FINISH_VIP_ACCOUNT_APPROVAL);
    assertEquals(finishMsg.getFinishType(), Integer.valueOf(2));
    assertEquals(finishMsg.getApplyId(), "APP_1");
    assertEquals(finishMsg.getAgentId(), "1");
  }

  @Test
  public void shouldParseWedriveEvents() {
    String capXml = "<xml><ToUserName><![CDATA[c1]]></ToUserName><FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>1348831860</CreateTime><MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[wedrive_insufficient_capacity]]></Event></xml>";
    assertEquals(WxCpXmlMessage.fromXml(capXml, "app").getEvent(),
      WxCpConsts.EventType.WEDRIVE_INSUFFICIENT_CAPACITY);

    String spaceXml = "<xml><ToUserName><![CDATA[c1]]></ToUserName><FromUserName><![CDATA[u1]]></FromUserName>"
      + "<CreateTime>1348831860</CreateTime><MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[wedrive_space_change]]></Event>"
      + "<ChangeType><![CDATA[space_member_change]]></ChangeType>"
      + "<SpaceId><![CDATA[sp1]]></SpaceId><SpaceId><![CDATA[sp2]]></SpaceId></xml>";
    WxCpXmlMessage spaceMsg = WxCpXmlMessage.fromXml(spaceXml, "app");
    assertEquals(spaceMsg.getEvent(), WxCpConsts.EventType.WEDRIVE_SPACE_CHANGE);
    assertEquals(spaceMsg.getChangeType(), WxCpConsts.WedriveSpaceChangeType.SPACE_MEMBER_CHANGE);
    assertEquals(spaceMsg.getSpaceIds(), Arrays.asList("sp1", "sp2"));

    String fileXml = "<xml><ToUserName><![CDATA[c1]]></ToUserName><FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>1348831860</CreateTime><MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[wedrive_file_change]]></Event>"
      + "<ChangeType><![CDATA[create_file]]></ChangeType>"
      + "<FileId><![CDATA[f1]]></FileId><FileId><![CDATA[f2]]></FileId></xml>";
    WxCpXmlMessage fileMsg = WxCpXmlMessage.fromXml(fileXml, "app");
    assertEquals(fileMsg.getEvent(), WxCpConsts.EventType.WEDRIVE_FILE_CHANGE);
    assertEquals(fileMsg.getChangeType(), WxCpConsts.WedriveFileChangeType.CREATE_FILE);
    assertEquals(fileMsg.getFileIds(), Arrays.asList("f1", "f2"));
  }
}
