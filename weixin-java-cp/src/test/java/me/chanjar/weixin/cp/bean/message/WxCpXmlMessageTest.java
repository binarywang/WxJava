package me.chanjar.weixin.cp.bean.message;

import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.cp.constant.WxCpConsts;
import me.chanjar.weixin.cp.util.xml.XStreamTransformer;
import org.testng.annotations.Test;

import static me.chanjar.weixin.cp.constant.WxCpConsts.EventType.TASKCARD_CLICK;
import static me.chanjar.weixin.cp.constant.WxCpConsts.EventType.UPLOAD_MEDIA_JOB_FINISH;
import static org.assertj.core.api.Assertions.assertThat;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;

/**
 * The type Wx cp xml message test.
 */
@Test
public class WxCpXmlMessageTest {

  /**
   * Test from xml.
   */
  public void testFromXml() {

    String xml = "<xml>"
      + "<ToUserName><![CDATA[toUser]]></ToUserName>"
      + "<FromUserName><![CDATA[fromUser]]></FromUserName> "
      + "<CreateTime>1348831860</CreateTime>"
      + "<MsgType><![CDATA[text]]></MsgType>"
      + "<Content><![CDATA[this is a test]]></Content>"
      + "<MsgId>1234567890123456</MsgId>"
      + "<PicUrl><![CDATA[this is a url]]></PicUrl>"
      + "<MediaId><![CDATA[media_id]]></MediaId>"
      + "<Format><![CDATA[Format]]></Format>"
      + "<ThumbMediaId><![CDATA[thumb_media_id]]></ThumbMediaId>"
      + "<Location_X>23.134521</Location_X>"
      + "<Location_Y>113.358803</Location_Y>"
      + "<Scale>20</Scale>"
      + "<Label><![CDATA[位置信息]]></Label>"
      + "<Description><![CDATA[公众平台官网链接]]></Description>"
      + "<Url><![CDATA[url]]></Url>"
      + "<Title><![CDATA[公众平台官网链接]]></Title>"
      + "<Event><![CDATA[subscribe]]></Event>"
      + "<EventKey><![CDATA[qrscene_123123]]></EventKey>"
      + "<Ticket><![CDATA[TICKET]]></Ticket>"
      + "<Latitude>23.137466</Latitude>"
      + "<Longitude>113.352425</Longitude>"
      + "<Precision>119.385040</Precision>"
      + "<ScanCodeInfo>"
      + " <ScanType><![CDATA[qrcode]]></ScanType>"
      + " <ScanResult><![CDATA[1]]></ScanResult>"
      + "</ScanCodeInfo>"
      + "<SendPicsInfo>"
      + " <Count>1</Count>\n"
      + " <PicList>"
      + "  <item>"
      + "   <PicMd5Sum><![CDATA[1b5f7c23b5bf75682a53e7b6d163e185]]></PicMd5Sum>"
      + "  </item>"
      + " </PicList>"
      + "</SendPicsInfo>"
      + "<SendLocationInfo>"
      + "  <Location_X><![CDATA[23]]></Location_X>\n"
      + "  <Location_Y><![CDATA[113]]></Location_Y>\n"
      + "  <Scale><![CDATA[15]]></Scale>\n"
      + "  <Label><![CDATA[ 广州市海珠区客村艺苑路 106号]]></Label>\n"
      + "  <Poiname><![CDATA[wo de poi]]></Poiname>\n"
      + "</SendLocationInfo>"
      + "</xml>";
    WxCpXmlMessage wxMessage = WxCpXmlMessage.fromXml(xml);
    assertEquals(wxMessage.getToUserName(), "toUser");
    assertEquals(wxMessage.getFromUserName(), "fromUser");
    assertEquals(wxMessage.getCreateTime(), Long.valueOf(1348831860));
    assertEquals(wxMessage.getMsgType(), WxConsts.XmlMsgType.TEXT);
    assertEquals(wxMessage.getContent(), "this is a test");
    assertEquals(wxMessage.getMsgId(), "1234567890123456");
    assertEquals(wxMessage.getPicUrl(), "this is a url");
    assertEquals(wxMessage.getMediaId(), "media_id");
    assertEquals(wxMessage.getFormat(), "Format");
    assertEquals(wxMessage.getThumbMediaId(), "thumb_media_id");
    assertEquals(wxMessage.getLocationX().doubleValue(), 23.134521d);
    assertEquals(wxMessage.getLocationY().doubleValue(), 113.358803d);
    assertEquals(wxMessage.getScale().doubleValue(), 20d);
    assertEquals(wxMessage.getLabel(), "位置信息");
    assertEquals(wxMessage.getDescription(), "公众平台官网链接");
    assertEquals(wxMessage.getUrl(), "url");
    assertEquals(wxMessage.getTitle(), "公众平台官网链接");
    assertEquals(wxMessage.getEvent(), "subscribe");
    assertEquals(wxMessage.getEventKey(), "qrscene_123123");
    assertEquals(wxMessage.getTicket(), "TICKET");
    assertEquals(wxMessage.getLatitude().doubleValue(), 23.137466);
    assertEquals(wxMessage.getLongitude().doubleValue(), 113.352425);
    assertEquals(wxMessage.getPrecision().doubleValue(), 119.385040);
    assertEquals(wxMessage.getScanCodeInfo().getScanType(), "qrcode");
    assertEquals(wxMessage.getScanCodeInfo().getScanResult(), "1");
    assertEquals(wxMessage.getSendPicsInfo().getCount(), Long.valueOf(1));
    assertEquals(wxMessage.getSendPicsInfo().getPicList().get(0).getPicMd5Sum(), "1b5f7c23b5bf75682a53e7b6d163e185");
    assertEquals(wxMessage.getSendLocationInfo().getLocationX(), "23");
    assertEquals(wxMessage.getSendLocationInfo().getLocationY(), "113");
    assertEquals(wxMessage.getSendLocationInfo().getScale(), "15");
    assertEquals(wxMessage.getSendLocationInfo().getLabel(), " 广州市海珠区客村艺苑路 106号");
    assertEquals(wxMessage.getSendLocationInfo().getPoiName(), "wo de poi");
  }

  /**
   * Test send pics info.
   */
  public void testSendPicsInfo() {
    String xml = "<xml>" +
      "<ToUserName><![CDATA[wx45a0972125658be9]]></ToUserName>" +
      "<FromUserName><![CDATA[xiaohe]]></FromUserName>" +
      "<CreateTime>1502012364</CreateTime>" +
      "<MsgType><![CDATA[event]]></MsgType>" +
      "<AgentID>1000004</AgentID>" +
      "<Event><![CDATA[pic_weixin]]></Event>" +
      "<EventKey><![CDATA[faceSimilarity]]></EventKey>" +
      "<SendPicsInfo>" +
      "<PicList><item><PicMd5Sum><![CDATA[aef52ae501537e552725c5d7f99c1741]]></PicMd5Sum></item></PicList>" +
      "<PicList><item><PicMd5Sum><![CDATA[c4564632a4fab91378c39bea6aad6f9e]]></PicMd5Sum></item></PicList>" +
      "<Count>2</Count>" +
      "</SendPicsInfo>" +
      "</xml>";
    WxCpXmlMessage wxMessage = WxCpXmlMessage.fromXml(xml.replace("</PicList><PicList>", ""));
    assertEquals(wxMessage.getToUserName(), "wx45a0972125658be9");
    assertEquals(wxMessage.getFromUserName(), "xiaohe");
    assertEquals(wxMessage.getCreateTime(), Long.valueOf(1502012364L));
    assertEquals(wxMessage.getMsgType(), WxConsts.XmlMsgType.EVENT);
    assertEquals(wxMessage.getAgentId(), "1000004");
    assertEquals(wxMessage.getEvent(), "pic_weixin");
    assertEquals(wxMessage.getEventKey(), "faceSimilarity");
    assertNotNull(wxMessage.getSendPicsInfo());
    assertEquals(wxMessage.getSendPicsInfo().getCount(), Long.valueOf(2L));
    assertEquals(wxMessage.getSendPicsInfo().getPicList().get(0).getPicMd5Sum(), "aef52ae501537e552725c5d7f99c1741");
    assertEquals(wxMessage.getSendPicsInfo().getPicList().get(1).getPicMd5Sum(), "c4564632a4fab91378c39bea6aad6f9e");
  }

  /**
   * Test ext attr.
   */
  public void testExtAttr() {

    String xml = "<xml>" +
      "    <ToUserName><![CDATA[w56c9fe3d50ad1ea2]]></ToUserName>" +
      "    <FromUserName><![CDATA[sys]]></FromUserName>" +
      "    <CreateTime>1557241961</CreateTime>" +
      "    <MsgType><![CDATA[event]]></MsgType>" +
      "    <Event><![CDATA[change_contact]]></Event>" +
      "    <ChangeType><![CDATA[update_user]]></ChangeType>" +
      "    <UserID><![CDATA[zhangsan]]></UserID>" +
      "    <ExtAttr>" +
      "        <Item><Name><![CDATA[爱好]]></Name><Value><![CDATA[111]]></Value><Text><Value><![CDATA[111]]></Value" +
      "></Text></Item>" +
      "        <Item><Name><![CDATA[入职时间]]></Name><Value><![CDATA[11111]]></Value><Text><Value><![CDATA[11111" +
      "]]></Value></Text></Item>" +
      "        <Item><Name><![CDATA[城市]]></Name><Value><![CDATA[11111]]></Value><Text><Value><![CDATA[11111]]></Value" +
      "></Text></Item>" +
      "    </ExtAttr>" +
      "    <Address><![CDATA[11111]]></Address>" +
      "</xml>";
    WxCpXmlMessage wxMessage = WxCpXmlMessage.fromXml(xml);
    assertEquals(wxMessage.getToUserName(), "w56c9fe3d50ad1ea2");
    assertEquals(wxMessage.getFromUserName(), "sys");
    assertEquals(wxMessage.getCreateTime(), Long.valueOf(1557241961));
    assertEquals(wxMessage.getMsgType(), WxConsts.XmlMsgType.EVENT);
    assertEquals(wxMessage.getEvent(), "change_contact");
    assertEquals(wxMessage.getChangeType(), "update_user");
    assertEquals(wxMessage.getUserId(), "zhangsan");
    assertNotNull(wxMessage.getExtAttrs());
    assertNotNull(wxMessage.getExtAttrs().getItems());
    assertEquals(wxMessage.getExtAttrs().getItems().size(), 3);
    assertEquals(wxMessage.getExtAttrs().getItems().get(0).getName(), "爱好");

  }

  /**
   * Test task card event.
   */
  public void testTaskCardEvent() {
    String xml = "<xml>" +
      "<ToUserName><![CDATA[toUser]]></ToUserName>" +
      "<FromUserName><![CDATA[FromUser]]></FromUserName>" +
      "<CreateTime>123456789</CreateTime>" +
      "<MsgType><![CDATA[event]]></MsgType>" +
      "<Event><![CDATA[taskcard_click]]></Event>" +
      "<EventKey><![CDATA[key111]]></EventKey>" +
      "<TaskId><![CDATA[taskid111]]></TaskId >" +
      "<AgentID>1</AgentID>" +
      "</xml>";
    WxCpXmlMessage wxMessage = WxCpXmlMessage.fromXml(xml);
    assertEquals(wxMessage.getToUserName(), "toUser");
    assertEquals(wxMessage.getFromUserName(), "FromUser");
    assertEquals(wxMessage.getCreateTime(), Long.valueOf(123456789L));
    assertEquals(wxMessage.getMsgType(), WxConsts.XmlMsgType.EVENT);
    assertEquals(wxMessage.getAgentId(), "1");
    assertEquals(wxMessage.getEvent(), TASKCARD_CLICK);
    assertEquals(wxMessage.getEventKey(), "key111");
    assertEquals(wxMessage.getTaskId(), "taskid111");
  }

  /**
   * Test add external user event.
   */
  public void testAddExternalUserEvent() {
    String xml = "<xml>" +
      "<ToUserName><![CDATA[toUser]]></ToUserName>" +
      "<FromUserName><![CDATA[sys]]></FromUserName>" +
      "<CreateTime>1403610513</CreateTime>" +
      "<MsgType><![CDATA[event]]></MsgType>" +
      "<Event><![CDATA[change_external_contact]]></Event>" +
      "<ChangeType><![CDATA[add_external_contact]]></ChangeType>" +
      "<UserID><![CDATA[zhangsan]]></UserID>" +
      "<ExternalUserID><![CDATA[woAJ2GCAAAXtWyujaWJHDDGi0mACH71w]]></ExternalUserID>" +
      "<State><![CDATA[teststate]]></State>" +
      "<WelcomeCode><![CDATA[WELCOMECODE]]></WelcomeCode>" +
      "</xml >";
    WxCpXmlMessage wxMessage = WxCpXmlMessage.fromXml(xml);
    assertEquals(wxMessage.getToUserName(), "toUser");
    assertEquals(wxMessage.getFromUserName(), "sys");
    assertEquals(wxMessage.getCreateTime(), Long.valueOf(1403610513L));
    assertEquals(wxMessage.getMsgType(), WxConsts.XmlMsgType.EVENT);
    assertEquals(wxMessage.getEvent(), WxCpConsts.EventType.CHANGE_EXTERNAL_CONTACT);
    assertEquals(wxMessage.getChangeType(), WxCpConsts.ExternalContactChangeType.ADD_EXTERNAL_CONTACT);
    assertEquals(wxMessage.getExternalUserId(), "woAJ2GCAAAXtWyujaWJHDDGi0mACH71w");
    assertEquals(wxMessage.getState(), "teststate");
    assertEquals(wxMessage.getWelcomeCode(), "WELCOMECODE");

  }

  /**
   * Test del external user event.
   */
  public void testDelExternalUserEvent() {
    String xml = "<xml>" +
      "<ToUserName><![CDATA[toUser]]></ToUserName>" +
      "<FromUserName><![CDATA[sys]]></FromUserName>" +
      "<CreateTime>1403610513</CreateTime>" +
      "<MsgType><![CDATA[event]]></MsgType>" +
      "<Event><![CDATA[change_external_contact]]></Event>" +
      "<ChangeType><![CDATA[del_external_contact]]></ChangeType>" +
      "<UserID><![CDATA[zhangsan]]></UserID>" +
      "<ExternalUserID><![CDATA[woAJ2GCAAAXtWyujaWJHDDGi0mACH71w]]></ExternalUserID>" +
      "</xml>";
    WxCpXmlMessage wxMessage = WxCpXmlMessage.fromXml(xml);
    assertEquals(wxMessage.getToUserName(), "toUser");
    assertEquals(wxMessage.getFromUserName(), "sys");
    assertEquals(wxMessage.getCreateTime(), Long.valueOf(1403610513L));
    assertEquals(wxMessage.getMsgType(), WxConsts.XmlMsgType.EVENT);
    assertEquals(wxMessage.getEvent(), WxCpConsts.EventType.CHANGE_EXTERNAL_CONTACT);
    assertEquals(wxMessage.getChangeType(), WxCpConsts.ExternalContactChangeType.DEL_EXTERNAL_CONTACT);
    assertEquals(wxMessage.getUserId(), "zhangsan");
    assertEquals(wxMessage.getExternalUserId(), "woAJ2GCAAAXtWyujaWJHDDGi0mACH71w");
  }

  /**
   * Test change contact.
   */
  public void testChangeContact() {
    String xml = "<xml>\n" +
      "    <ToUserName><![CDATA[toUser]]></ToUserName>\n" +
      "    <FromUserName><![CDATA[sys]]></FromUserName> \n" +
      "    <CreateTime>1403610513</CreateTime>\n" +
      "    <MsgType><![CDATA[event]]></MsgType>\n" +
      "    <Event><![CDATA[change_contact]]></Event>\n" +
      "    <ChangeType>update_user</ChangeType>\n" +
      "    <UserID><![CDATA[zhangsan]]></UserID>\n" +
      "    <NewUserID><![CDATA[zhangsan001]]></NewUserID>\n" +
      "    <Name><![CDATA[张三]]></Name>\n" +
      "    <Department><![CDATA[1,2,3]]></Department>\n" +
      "    <IsLeaderInDept><![CDATA[1,0,0]]></IsLeaderInDept>\n" +
      "    <Position><![CDATA[产品经理]]></Position>\n" +
      "    <Mobile>15913215421</Mobile>\n" +
      "    <Gender>1</Gender>\n" +
      "    <Email><![CDATA[zhangsan@gzdev.com]]></Email>\n" +
      "    <Status>1</Status>\n" +
      "    <Avatar><![CDATA[http://wx.qlogo" +
      ".cn/mmopen/ajNVdqHZLLA3WJ6DSZUfiakYe37PKnQhBIeOQBO4czqrnZDS79FH5Wm5m4X69TBicnHFlhiafvDwklOpZeXYQQ2icg/0" +
      "]]></Avatar>\n" +
      "    <Alias><![CDATA[zhangsan]]></Alias>\n" +
      "    <Telephone><![CDATA[020-3456788]]></Telephone>\n" +
      "    <Address><![CDATA[广州市]]></Address>\n" +
      "    <ExtAttr>\n" +
      "        <Item>\n" +
      "        <Name><![CDATA[爱好]]></Name>\n" +
      "        <Type>0</Type>\n" +
      "        <Text>\n" +
      "            <Value><![CDATA[旅游]]></Value>\n" +
      "        </Text>\n" +
      "        </Item>\n" +
      "        <Item>\n" +
      "        <Name><![CDATA[卡号]]></Name>\n" +
      "        <Type>1</Type>\n" +
      "        <Web>\n" +
      "            <Title><![CDATA[企业微信]]></Title>\n" +
      "            <Url><![CDATA[https://work.weixin.qq.com]]></Url>\n" +
      "        </Web>\n" +
      "        </Item>\n" +
      "    </ExtAttr>\n" +
      "</xml>";

    WxCpXmlMessage wxCpXmlMessage = WxCpXmlMessage.fromXml(xml);
    assertThat(wxCpXmlMessage).isNotNull();
    assertThat(wxCpXmlMessage.getDepartments()).isNotEmpty();

    System.out.println(XStreamTransformer.toXml(WxCpXmlMessage.class, wxCpXmlMessage));
  }

  /**
   * Test template card event.
   */
  public void testTemplateCardEvent() {
    String xml = "<xml>\n" +
      "<ToUserName><![CDATA[toUser]]></ToUserName>\n" +
      "<FromUserName><![CDATA[FromUser]]></FromUserName>\n" +
      "<CreateTime>123456789</CreateTime>\n" +
      "<MsgType><![CDATA[event]]></MsgType>\n" +
      "<Event><![CDATA[template_card_event]]></Event>\n" +
      "<EventKey><![CDATA[key111]]></EventKey>\n" +
      "<TaskId><![CDATA[taskid111]]></TaskId>\n" +
      "<CardType><![CDATA[text_notice]]></CardType>\n" +
      "<ResponseCode><![CDATA[ResponseCode]]></ResponseCode>\n" +
      "<AgentID>1</AgentID>\n" +
      "<SelectedItems>\n" +
      "    <SelectedItem>\n" +
      "        <QuestionKey><![CDATA[QuestionKey1]]></QuestionKey>\n" +
      "        <OptionIds>\n" +
      "            <OptionId><![CDATA[OptionId1]]></OptionId>\n" +
      "            <OptionId><![CDATA[OptionId2]]></OptionId>\n" +
      "        </OptionIds>\n" +
      "    </SelectedItem>\n" +
      "    <SelectedItem>\n" +
      "        <QuestionKey><![CDATA[QuestionKey2]]></QuestionKey>\n" +
      "        <OptionIds>\n" +
      "            <OptionId><![CDATA[OptionId3]]></OptionId>\n" +
      "            <OptionId><![CDATA[OptionId4]]></OptionId>\n" +
      "        </OptionIds>\n" +
      "    </SelectedItem>\n" +
      "</SelectedItems>\n" +
      "</xml>";

    WxCpXmlMessage wxCpXmlMessage = WxCpXmlMessage.fromXml(xml);
    assertThat(wxCpXmlMessage).isNotNull();
    assertThat(wxCpXmlMessage.getSelectedItems()).isNotEmpty();
    assertThat(wxCpXmlMessage.getSelectedItems().get(0).getQuestionKey()).isNotEmpty();
    assertThat(wxCpXmlMessage.getSelectedItems().get(0).getOptionIds().get(0)).isNotEmpty();
  }

  /**
   * Test open approval change.
   */
  public void testOpenApprovalChange() {
    String xml = "<xml>\n" +
      " <ToUserName><![CDATA[wwddddccc7775555aaa]]></ToUserName>\n" +
      "  <FromUserName><![CDATA[sys]]></FromUserName>\n" +
      "  <CreateTime>1527838022</CreateTime>\n" +
      "  <MsgType><![CDATA[event]]></MsgType>\n" +
      "  <Event><![CDATA[open_approval_change]]></Event>\n" +
      "  <AgentID>1</AgentID>\n" +
      "  <ApprovalInfo>\n" +
      "    <ThirdNo><![CDATA[201806010001]]></ThirdNo>\n" +
      "    <OpenSpName><![CDATA[付款]]></OpenSpName>\n" +
      "    <OpenTemplateId><![CDATA[1234567890]]></OpenTemplateId>\n" +
      "    <OpenSpStatus>1</OpenSpStatus>\n" +
      "    <ApplyTime>1527837645</ApplyTime>\n" +
      "    <ApplyUserName><![CDATA[xiaoming]]></ApplyUserName>\n" +
      "    <ApplyUserId><![CDATA[1]]></ApplyUserId>\n" +
      "    <ApplyUserParty><![CDATA[产品部]]></ApplyUserParty>\n" +
      "    <ApplyUserImage><![CDATA[http://www.qq.com/xxx.png]]></ApplyUserImage>\n" +
      "    <ApprovalNodes>\n" +
      "      <ApprovalNode>\n" +
      "        <NodeStatus>1</NodeStatus>\n" +
      "        <NodeAttr>1</NodeAttr>\n" +
      "        <NodeType>1</NodeType>\n" +
      "        <Items>\n" +
      "          <Item>\n" +
      "            <ItemName><![CDATA[xiaohong]]></ItemName>\n" +
      "            <ItemUserId><![CDATA[2]]></ItemUserId>\n" +
      "            <ItemImage><![CDATA[http://www.qq.com/xxx.png]]></ItemImage>\n" +
      "            <ItemStatus>1</ItemStatus>\n" +
      "            <ItemSpeech><![CDATA[]]></ItemSpeech>\n" +
      "            <ItemOpTime>0</ItemOpTime>\n" +
      "          </Item>\n" +
      "        </Items>\n" +
      "      </ApprovalNode>\n" +
      "      <ApprovalNode>\n" +
      "        <NodeStatus>1</NodeStatus>\n" +
      "        <NodeAttr>1</NodeAttr>\n" +
      "        <NodeType>1</NodeType>\n" +
      "        <Items>\n" +
      "          <Item>\n" +
      "            <ItemName><![CDATA[xiaohong]]></ItemName>\n" +
      "            <ItemUserId><![CDATA[2]]></ItemUserId>\n" +
      "            <ItemImage><![CDATA[http://www.qq.com/xxx.png]]></ItemImage>\n" +
      "            <ItemStatus>1</ItemStatus>\n" +
      "            <ItemSpeech><![CDATA[]]></ItemSpeech>\n" +
      "            <ItemOpTime>0</ItemOpTime>\n" +
      "          </Item>\n" +
      "          <Item>\n" +
      "            <ItemName><![CDATA[xiaohong]]></ItemName>\n" +
      "            <ItemUserId><![CDATA[2]]></ItemUserId>\n" +
      "            <ItemImage><![CDATA[http://www.qq.com/xxx.png]]></ItemImage>\n" +
      "            <ItemStatus>1</ItemStatus>\n" +
      "            <ItemSpeech><![CDATA[]]></ItemSpeech>\n" +
      "            <ItemOpTime>0</ItemOpTime>\n" +
      "          </Item>\n" +
      "        </Items>\n" +
      "      </ApprovalNode>\n" +
      "    </ApprovalNodes>\n" +
      "    <NotifyNodes>\n" +
      "      <NotifyNode>\n" +
      "        <ItemName><![CDATA[xiaogang]]></ItemName>\n" +
      "        <ItemUserId><![CDATA[3]]></ItemUserId>\n" +
      "        <ItemImage><![CDATA[http://www.qq.com/xxx.png]]></ItemImage>\n" +
      "      </NotifyNode>\n" +
      "    </NotifyNodes>\n" +
      "    <approverstep>0</approverstep>\n" +
      "  </ApprovalInfo>\n" +
      "</xml>\n";

    WxCpXmlMessage wxCpXmlMessage = WxCpXmlMessage.fromXml(xml);
    assertThat(wxCpXmlMessage).isNotNull();
    assertThat(wxCpXmlMessage.getApprovalInfo().getApprovalNodes()).isNotEmpty();
    assertThat(wxCpXmlMessage.getApprovalInfo().getApprovalNodes().get(0).getItems()).isNotEmpty();
    assertThat(wxCpXmlMessage.getApprovalInfo().getApprovalNodes().get(0).getItems().get(0).getItemName()).isNotEmpty();
    assertThat(wxCpXmlMessage.getApprovalInfo().getNotifyNodes().get(0).getItemName()).isNotEmpty();
  }

  /**
   * Test open approval change.
   */
  public void testUploadMediaJobFinishEvent() {
    String xml = "<xml>\n" +
      "\t<ToUserName><![CDATA[wx28dbb14e3720FAKE]]></ToUserName>\n" +
      "\t<FromUserName><![CDATA[sys]]></FromUserName>\n" +
      "\t<CreateTime>1425284517</CreateTime>\n" +
      "\t<MsgType><![CDATA[event]]></MsgType>\n" +
      "\t<Event><![CDATA[upload_media_job_finish]]></Event>\n" +
      "\t<JobId><![CDATA[jobid_S0MrnndvRG5fadSlLwiBqiDDbM143UqTmKP3152FZk4]]></JobId>\n" +
      "</xml>";

    WxCpXmlMessage wxCpXmlMessage = WxCpXmlMessage.fromXml(xml);
    assertThat(wxCpXmlMessage).isNotNull();
    assertThat(wxCpXmlMessage.getJobId()).isNotEmpty();
    assertThat(wxCpXmlMessage.getJobId()).isEqualTo("jobid_S0MrnndvRG5fadSlLwiBqiDDbM143UqTmKP3152FZk4");
    assertThat(wxCpXmlMessage.getEvent()).isEqualTo(UPLOAD_MEDIA_JOB_FINISH);
  }

  /**
   * Test both numeric and string msgId formats to ensure backward compatibility
   */
  public void testMsgIdStringAndNumericFormats() {
    // Test with numeric msgId (old format)
    String xmlWithNumeric = "<xml>"
      + "<ToUserName><![CDATA[toUser]]></ToUserName>"
      + "<FromUserName><![CDATA[fromUser]]></FromUserName>"
      + "<CreateTime>1348831860</CreateTime>"
      + "<MsgType><![CDATA[text]]></MsgType>"
      + "<Content><![CDATA[this is a test]]></Content>"
      + "<MsgId>1234567890123456</MsgId>"
      + "</xml>";
    WxCpXmlMessage wxMessageNumeric = WxCpXmlMessage.fromXml(xmlWithNumeric);
    assertEquals(wxMessageNumeric.getMsgId(), "1234567890123456");

    // Test with string msgId (new format - the actual issue case)
    String xmlWithString = "<xml>"
      + "<ToUserName><![CDATA[toUser]]></ToUserName>"
      + "<FromUserName><![CDATA[fromUser]]></FromUserName>"
      + "<CreateTime>1348831860</CreateTime>"
      + "<MsgType><![CDATA[text]]></MsgType>"
      + "<Content><![CDATA[this is a test]]></Content>"
      + "<MsgId>CAIQg/PKxgYY2sC9tpuAgAMg9/zKaw==</MsgId>"
      + "</xml>";
    WxCpXmlMessage wxMessageString = WxCpXmlMessage.fromXml(xmlWithString);
    assertEquals(wxMessageString.getMsgId(), "CAIQg/PKxgYY2sC9tpuAgAMg9/zKaw==");
  }

  /**
   * Test intelligent robot message parsing
   * 测试智能机器人消息解析
   */
  public void testIntelligentRobotMessage() {
    String xml = "<xml>"
      + "<ToUserName><![CDATA[toUser]]></ToUserName>"
      + "<FromUserName><![CDATA[fromUser]]></FromUserName>"
      + "<CreateTime>1348831860</CreateTime>"
      + "<MsgType><![CDATA[text]]></MsgType>"
      + "<Content><![CDATA[你好，智能机器人]]></Content>"
      + "<MsgId>msg123456</MsgId>"
      + "<RobotId><![CDATA[robot_id_123]]></RobotId>"
      + "<SessionId><![CDATA[session_id_456]]></SessionId>"
      + "</xml>";
    WxCpXmlMessage wxMessage = WxCpXmlMessage.fromXml(xml);
    assertEquals(wxMessage.getToUserName(), "toUser");
    assertEquals(wxMessage.getFromUserName(), "fromUser");
    assertEquals(wxMessage.getCreateTime(), Long.valueOf(1348831860));
    assertEquals(wxMessage.getMsgType(), WxConsts.XmlMsgType.TEXT);
    assertEquals(wxMessage.getContent(), "你好，智能机器人");
    assertEquals(wxMessage.getMsgId(), "msg123456");
    assertEquals(wxMessage.getRobotId(), "robot_id_123");
    assertEquals(wxMessage.getSessionId(), "session_id_456");
  }

  /**
   * Test external chat change event
   * 测试企业微信群聊变更事件解析 - 群成员变更场景
   */
  public void testExternalChatChangeEvent() {
    // 测试群成员加入事件
    String xmlAddMember = "<xml>"
      + "<ToUserName><![CDATA[toUser]]></ToUserName>"
      + "<FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>1403610513</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[change_external_chat]]></Event>"
      + "<ChangeType><![CDATA[update]]></ChangeType>"
      + "<ChatId><![CDATA[wrOgQhDgAAMYQiS5ol9G7gK9JVAAAA]]></ChatId>"
      + "<UpdateDetail><![CDATA[add_member]]></UpdateDetail>"
      + "<JoinScene>1</JoinScene>"
      + "<MemChangeCnt>2</MemChangeCnt>"
      + "<MemChangeList><![CDATA[wmEJiCwAAA9KG2qlSq6rKwASSgAAAA,wmEJiCwAAA9KG2qlSq6rKwBBBBBBB]]></MemChangeList>"
      + "</xml>";
    WxCpXmlMessage wxMessage = WxCpXmlMessage.fromXml(xmlAddMember);
    assertEquals(wxMessage.getToUserName(), "toUser");
    assertEquals(wxMessage.getFromUserName(), "sys");
    assertEquals(wxMessage.getCreateTime(), Long.valueOf(1403610513L));
    assertEquals(wxMessage.getMsgType(), WxConsts.XmlMsgType.EVENT);
    assertEquals(wxMessage.getEvent(), WxCpConsts.EventType.CHANGE_EXTERNAL_CHAT);
    assertEquals(wxMessage.getChangeType(), "update");
    assertEquals(wxMessage.getChatId(), "wrOgQhDgAAMYQiS5ol9G7gK9JVAAAA");
    assertEquals(wxMessage.getUpdateDetail(), "add_member");
    assertEquals(wxMessage.getJoinScene(), "1");
    assertEquals(wxMessage.getMemChangeCnt(), "2");
    assertEquals(wxMessage.getMemChangeList(), "wmEJiCwAAA9KG2qlSq6rKwASSgAAAA,wmEJiCwAAA9KG2qlSq6rKwBBBBBBB");

    // 测试群成员退出事件
    String xmlDelMember = "<xml>"
      + "<ToUserName><![CDATA[toUser]]></ToUserName>"
      + "<FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>1403610513</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[change_external_chat]]></Event>"
      + "<ChangeType><![CDATA[update]]></ChangeType>"
      + "<ChatId><![CDATA[wrOgQhDgAAMYQiS5ol9G7gK9JVAAAA]]></ChatId>"
      + "<UpdateDetail><![CDATA[del_member]]></UpdateDetail>"
      + "<QuitScene>1</QuitScene>"
      + "<MemChangeCnt>1</MemChangeCnt>"
      + "<MemChangeList><![CDATA[wmEJiCwAAA9KG2qlSq6rKwASSgAAAA]]></MemChangeList>"
      + "</xml>";
    WxCpXmlMessage wxMessage2 = WxCpXmlMessage.fromXml(xmlDelMember);
    assertEquals(wxMessage2.getEvent(), WxCpConsts.EventType.CHANGE_EXTERNAL_CHAT);
    assertEquals(wxMessage2.getChangeType(), "update");
    assertEquals(wxMessage2.getChatId(), "wrOgQhDgAAMYQiS5ol9G7gK9JVAAAA");
    assertEquals(wxMessage2.getUpdateDetail(), "del_member");
    assertEquals(wxMessage2.getQuitScene(), "1");
    assertEquals(wxMessage2.getMemChangeCnt(), "1");
    assertEquals(wxMessage2.getMemChangeList(), "wmEJiCwAAA9KG2qlSq6rKwASSgAAAA");

    // 测试空MemChangeList场景（某些情况下可能没有成员变更列表）
    String xmlNoMemChangeList = "<xml>"
      + "<ToUserName><![CDATA[toUser]]></ToUserName>"
      + "<FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>1403610513</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[change_external_chat]]></Event>"
      + "<ChangeType><![CDATA[update]]></ChangeType>"
      + "<ChatId><![CDATA[wrOgQhDgAAMYQiS5ol9G7gK9JVAAAA]]></ChatId>"
      + "<UpdateDetail><![CDATA[change_name]]></UpdateDetail>"
      + "</xml>";
    WxCpXmlMessage wxMessage3 = WxCpXmlMessage.fromXml(xmlNoMemChangeList);
    assertEquals(wxMessage3.getEvent(), WxCpConsts.EventType.CHANGE_EXTERNAL_CHAT);
    assertEquals(wxMessage3.getChangeType(), "update");
    assertEquals(wxMessage3.getUpdateDetail(), "change_name");
    // 当XML中没有MemChangeList元素时，字段应该为null而不是空字符串
    assertThat(wxMessage3.getMemChangeList()).isNull();

    // 测试企业微信4.8.0新格式：MemChangeList使用<Item>子元素（加群场景）
    String xmlNewFormatAddMember = "<xml>"
      + "<ToUserName><![CDATA[c2e112dad808119117371bbcd6]]></ToUserName>"
      + "<FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>9811170016713</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[change_external_chat]]></Event>"
      + "<ChatId><![CDATA[wrxUBwDQAAa44T11Ziaed811rhUr8-3Igmug]]></ChatId>"
      + "<ChangeType><![CDATA[update]]></ChangeType>"
      + "<UpdateDetail><![CDATA[add_member]]></UpdateDetail>"
      + "<JoinScene>3</JoinScene>"
      + "<MemChangeCnt>1</MemChangeCnt>"
      + "<MemChangeList><Item><![CDATA[wmxUBwDQAAO-Hn5_wFJz4wvo5TxLFibw]]></Item></MemChangeList>"
      + "<LastMemVer><![CDATA[5807afd2ab75771d5e8ac623f534ac0b]]></LastMemVer>"
      + "<CurMemVer><![CDATA[ea36e8b6062b803cda0ee45e9418d637]]></CurMemVer>"
      + "</xml>";
    WxCpXmlMessage wxMessage4 = WxCpXmlMessage.fromXml(xmlNewFormatAddMember);
    assertEquals(wxMessage4.getEvent(), WxCpConsts.EventType.CHANGE_EXTERNAL_CHAT);
    assertEquals(wxMessage4.getChangeType(), "update");
    assertEquals(wxMessage4.getUpdateDetail(), "add_member");
    assertEquals(wxMessage4.getJoinScene(), "3");
    assertEquals(wxMessage4.getMemChangeCnt(), "1");
    // 新格式：<Item>子元素中的成员ID应被正确解析
    assertEquals(wxMessage4.getMemChangeList(), "wmxUBwDQAAO-Hn5_wFJz4wvo5TxLFibw");

    // 测试企业微信4.8.0新格式：多个<Item>子元素（多成员变更）
    String xmlNewFormatMultiMember = "<xml>"
      + "<ToUserName><![CDATA[toUser]]></ToUserName>"
      + "<FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>1403610513</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[change_external_chat]]></Event>"
      + "<ChangeType><![CDATA[update]]></ChangeType>"
      + "<ChatId><![CDATA[wrOgQhDgAAMYQiS5ol9G7gK9JVAAAA]]></ChatId>"
      + "<UpdateDetail><![CDATA[del_member]]></UpdateDetail>"
      + "<QuitScene>1</QuitScene>"
      + "<MemChangeCnt>2</MemChangeCnt>"
      + "<MemChangeList>"
      + "<Item><![CDATA[wmEJiCwAAA9KG2qlSq6rKwASSgAAAA]]></Item>"
      + "<Item><![CDATA[wmEJiCwAAA9KG2qlSq6rKwBBBBBBB]]></Item>"
      + "</MemChangeList>"
      + "</xml>";
    WxCpXmlMessage wxMessage5 = WxCpXmlMessage.fromXml(xmlNewFormatMultiMember);
    assertEquals(wxMessage5.getUpdateDetail(), "del_member");
    assertEquals(wxMessage5.getMemChangeCnt(), "2");
    // 多个<Item>元素应被解析为逗号分隔字符串
    assertEquals(wxMessage5.getMemChangeList(), "wmEJiCwAAA9KG2qlSq6rKwASSgAAAA,wmEJiCwAAA9KG2qlSq6rKwBBBBBBB");
  }

  /**
   * 测试代开发导出任务完成通知与成员变更通知（含 Alias、DirectLeader、ExtAttr Type/Text/Web）解析及脱敏.
   */
  public void testBatchJobAndContactChangeExtAttr() {
    String batchJobXml = "<xml>"
      + "<ToUserName><![CDATA[wx28dbb14e3720FAKE]]></ToUserName>"
      + "<FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>1425284517</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[batch_job_result]]></Event>"
      + "<BatchJob>"
      + "<JobId><![CDATA[jobid_export_001]]></JobId>"
      + "<JobType><![CDATA[export_user]]></JobType>"
      + "<ErrCode>0</ErrCode>"
      + "<ErrMsg><![CDATA[SECRET_BATCH_ERR_MSG]]></ErrMsg>"
      + "</BatchJob>"
      + "</xml>";
    WxCpXmlMessage batchMsg = WxCpXmlMessage.fromXml(batchJobXml);
    assertEquals(batchMsg.getEvent(), WxCpConsts.EventType.BATCH_JOB_RESULT);
    assertThat(batchMsg.getBatchJob()).isNotNull();
    assertEquals(batchMsg.getBatchJob().getJobId(), "jobid_export_001");
    assertEquals(batchMsg.getBatchJob().getJobType(), "export_user");
    assertEquals(batchMsg.getBatchJob().getErrCode(), Integer.valueOf(0));
    assertEquals(batchMsg.getBatchJob().getErrMsg(), "SECRET_BATCH_ERR_MSG");
    assertThat(batchMsg.getBatchJob().toString()).doesNotContain("SECRET_BATCH_ERR_MSG");

    String contactXml = "<xml>"
      + "<ToUserName><![CDATA[toUser]]></ToUserName>"
      + "<FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>1403610513</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[change_contact]]></Event>"
      + "<ChangeType>create_user</ChangeType>"
      + "<UserID><![CDATA[zhangsan]]></UserID>"
      + "<DirectLeader><![CDATA[lisi,wangwu]]></DirectLeader>"
      + "<Alias><![CDATA[SECRET_ALIAS_VAL]]></Alias>"
      + "<ExtAttr>"
      + "<Item><Name><![CDATA[爱好]]></Name><Type>0</Type><Text><Value><![CDATA[SECRET_TEXT_VAL]]></Value></Text></Item>"
      + "<Item><Name><![CDATA[卡号]]></Name><Type>1</Type><Web><Title><![CDATA[企业微信]]></Title><Url><![CDATA[https://work.weixin.qq.com]]></Url></Web></Item>"
      + "</ExtAttr>"
      + "</xml>";
    WxCpXmlMessage contactMsg = WxCpXmlMessage.fromXml(contactXml);
    assertEquals(contactMsg.getAlias(), "SECRET_ALIAS_VAL");
    assertEquals(contactMsg.getDirectLeader(), "lisi,wangwu");
    assertEquals(contactMsg.getExtAttrs().getItems().size(), 2);
    assertEquals(contactMsg.getExtAttrs().getItems().get(0).getType(), Integer.valueOf(0));
    assertEquals(contactMsg.getExtAttrs().getItems().get(0).getText().getValue(), "SECRET_TEXT_VAL");
    assertEquals(contactMsg.getExtAttrs().getItems().get(1).getType(), Integer.valueOf(1));
    assertEquals(contactMsg.getExtAttrs().getItems().get(1).getWeb().getTitle(), "企业微信");
    assertEquals(contactMsg.getExtAttrs().getItems().get(1).getWeb().getUrl(), "https://work.weixin.qq.com");
    assertThat(contactMsg.toString()).doesNotContain("SECRET_ALIAS_VAL", "SECRET_TEXT_VAL", "lisi,wangwu");
    assertThat(contactMsg.getExtAttrs().getItems().get(0).toString()).doesNotContain("SECRET_TEXT_VAL");
  }

  /**
   * 测试应用低活跃与长期未使用停用预警及恢复回调事件解析.
   */
  public void testAgentActivityLifecycleEvents() {
    String lowActiveAlertXml = "<xml>"
      + "<ToUserName><![CDATA[toUser]]></ToUserName>"
      + "<FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>123456789</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[low_active_alert]]></Event>"
      + "<AgentID>1</AgentID>"
      + "<EffectTime>1764518400</EffectTime>"
      + "</xml>";
    WxCpXmlMessage lowAlert = WxCpXmlMessage.fromXml(lowActiveAlertXml);
    assertEquals(lowAlert.getEvent(), WxCpConsts.EventType.LOW_ACTIVE_ALERT);
    assertEquals(lowAlert.getAgentId(), "1");
    assertEquals(lowAlert.getEffectTime(), Long.valueOf(1764518400L));

    String inactiveAlertXml = "<xml>"
      + "<ToUserName><![CDATA[toUser]]></ToUserName>"
      + "<FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>123456789</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[inactive_alert]]></Event>"
      + "<AgentID>2</AgentID>"
      + "<EffectTime>1764519999</EffectTime>"
      + "</xml>";
    WxCpXmlMessage inactiveAlert = WxCpXmlMessage.fromXml(inactiveAlertXml);
    assertEquals(inactiveAlert.getEvent(), WxCpConsts.EventType.INACTIVE_ALERT);
    assertEquals(inactiveAlert.getEffectTime(), Long.valueOf(1764519999L));

    assertEquals(WxCpConsts.EventType.LOW_ACTIVE, "low_active");
    assertEquals(WxCpConsts.EventType.ACTIVE_RESTORED, "active_restored");
  }
}
