package me.chanjar.weixin.mp.bean.message;

import me.chanjar.weixin.common.api.WxConsts;
import me.chanjar.weixin.mp.constant.WxMpEventConstants;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

@Test
public class WxMpXmlMessageTest {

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
      + " <Count>1</Count>"
      + " <PicList>"
      + "  <item>"
      + "   <PicMd5Sum><![CDATA[1b5f7c23b5bf75682a53e7b6d163e185]]></PicMd5Sum>"
      + "  </item>"
      + " </PicList>"
      + "</SendPicsInfo>"
      + "<SendLocationInfo>"
      + "  <Location_X><![CDATA[23]]></Location_X>"
      + "  <Location_Y><![CDATA[113]]></Location_Y>"
      + "  <Scale><![CDATA[15]]></Scale>"
      + "  <Label><![CDATA[ 广州市海珠区客村艺苑路 106号]]></Label>"
      + "  <Poiname><![CDATA[wo de poi]]></Poiname>"
      + "</SendLocationInfo>"
      + "<KeyStandard><![CDATA[ean13]]></KeyStandard>"
      + "<KeyStr><![CDATA[6901481811083]]></KeyStr>"
      + "<Country><![CDATA[中国]]></Country>"
      + "<Province><![CDATA[广东]]></Province>"
      + "<City><![CDATA[揭阳]]></City>"
      + "<Sex>1</Sex>"
      + "<Scene>2</Scene>"
      + "<ExtInfo><![CDATA[123]]></ExtInfo>"
      + "<RegionCode><![CDATA[440105]]></RegionCode>"
      + "<ReasonMsg><![CDATA[]]></ReasonMsg>"
      + "</xml>";
    WxMpXmlMessage wxMessage = WxMpXmlMessage.fromXml(xml);
    assertEquals(wxMessage.getToUser(), "toUser");
    assertEquals(wxMessage.getFromUser(), "fromUser");
    assertEquals(wxMessage.getCreateTime(), Long.valueOf(1348831860L));
    assertEquals(wxMessage.getMsgType(), WxConsts.XmlMsgType.TEXT);
    assertEquals(wxMessage.getContent(), "this is a test");
    assertEquals(wxMessage.getMsgId(), Long.valueOf(1234567890123456L));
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
    assertEquals(wxMessage.getSendPicsInfo().getCount(), Long.valueOf(1L));
    assertEquals(wxMessage.getSendPicsInfo().getPicList().get(0).getPicMd5Sum(), "1b5f7c23b5bf75682a53e7b6d163e185");
    assertEquals(wxMessage.getSendLocationInfo().getLocationX(), "23");
    assertEquals(wxMessage.getSendLocationInfo().getLocationY(), "113");
    assertEquals(wxMessage.getSendLocationInfo().getScale(), "15");
    assertEquals(wxMessage.getSendLocationInfo().getLabel(), " 广州市海珠区客村艺苑路 106号");
    assertEquals(wxMessage.getSendLocationInfo().getPoiName(), "wo de poi");
    assertEquals(wxMessage.getKeyStandard(), "ean13");
    assertEquals(wxMessage.getKeyStr(), "6901481811083");
    assertEquals(wxMessage.getCountry(), "中国");
    assertEquals(wxMessage.getProvince(), "广东");
    assertEquals(wxMessage.getCity(), "揭阳");
    assertEquals(wxMessage.getSex(), "1");
    assertEquals(wxMessage.getScene(), "2");
    assertEquals(wxMessage.getExtInfo(), "123");
    assertEquals(wxMessage.getRegionCode(), "440105");
    assertEquals(wxMessage.getReasonMsg(), "");
  }

  public void testFromXml2() {

    String xml = "<xml>"
      + "<ToUserName><![CDATA[toUser]]></ToUserName>"
      + "<FromUserName><![CDATA[fromUser]]></FromUserName> "
      + "<CreateTime>1348831860</CreateTime>"
      + "<MsgType><![CDATA[text]]></MsgType>"
      + "<Content><![CDATA[this is a test]]></Content>"
      + "<MsgID>1234567890123456</MsgID>"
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
    WxMpXmlMessage wxMessage = WxMpXmlMessage.fromXml(xml);
    assertEquals(wxMessage.getToUser(), "toUser");
    assertEquals(wxMessage.getFromUser(), "fromUser");
    assertEquals(wxMessage.getCreateTime(), Long.valueOf(1348831860L));
    assertEquals(wxMessage.getMsgType(), WxConsts.XmlMsgType.TEXT);
    assertEquals(wxMessage.getContent(), "this is a test");
    assertEquals(wxMessage.getMsgId(), Long.valueOf(1234567890123456L));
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
    assertEquals(wxMessage.getSendPicsInfo().getCount(), Long.valueOf(1L));
    assertEquals(wxMessage.getSendPicsInfo().getPicList().get(0).getPicMd5Sum(), "1b5f7c23b5bf75682a53e7b6d163e185");
    assertEquals(wxMessage.getSendLocationInfo().getLocationX(), "23");
    assertEquals(wxMessage.getSendLocationInfo().getLocationY(), "113");
    assertEquals(wxMessage.getSendLocationInfo().getScale(), "15");
    assertEquals(wxMessage.getSendLocationInfo().getLabel(), " 广州市海珠区客村艺苑路 106号");
    assertEquals(wxMessage.getSendLocationInfo().getPoiName(), "wo de poi");
  }

  public void testFromXml_MASSSENDJOBFINISH() {
    //xml样例来自 https://mp.weixin.qq.com/wiki?t=resource/res_main&id=mp1481187827_i0l21
    String xml = "<xml>\n" +
      "<ToUserName><![CDATA[gh_4d00ed8d6399]]></ToUserName>\n" +
      "<FromUserName><![CDATA[oV5CrjpxgaGXNHIQigzNlgLTnwic]]></FromUserName>\n" +
      "<CreateTime>1481013459</CreateTime>\n" +
      "<MsgType><![CDATA[event]]></MsgType>\n" +
      "<Event><![CDATA[MASSSENDJOBFINISH]]></Event>\n" +
      "<MsgID>1000001625</MsgID>\n" +
      "<Status><![CDATA[err(30003)]]></Status>\n" +
      "<TotalCount>0</TotalCount>\n" +
      "<FilterCount>0</FilterCount>\n" +
      "<SentCount>0</SentCount>\n" +
      "<ErrorCount>0</ErrorCount>\n" +
      "<CopyrightCheckResult>\n" +
      "<Count>2</Count>\n" +
      "<ResultList>\n" +
      "<item>\n" +
      "<ArticleIdx>1</ArticleIdx>\n" +
      "<UserDeclareState>0</UserDeclareState>\n" +
      "<AuditState>2</AuditState>\n" +
      "<OriginalArticleUrl><![CDATA[Url_1]]></OriginalArticleUrl>\n" +
      "<OriginalArticleType>1</OriginalArticleType>\n" +
      "<CanReprint>1</CanReprint>\n" +
      "<NeedReplaceContent>1</NeedReplaceContent>\n" +
      "<NeedShowReprintSource>1</NeedShowReprintSource>\n" +
      "</item>\n" +
      "<item>\n" +
      "<ArticleIdx>2</ArticleIdx>\n" +
      "<UserDeclareState>0</UserDeclareState>\n" +
      "<AuditState>2</AuditState>\n" +
      "<OriginalArticleUrl><![CDATA[Url_2]]></OriginalArticleUrl>\n" +
      "<OriginalArticleType>1</OriginalArticleType>\n" +
      "<CanReprint>1</CanReprint>\n" +
      "<NeedReplaceContent>1</NeedReplaceContent>\n" +
      "<NeedShowReprintSource>1</NeedShowReprintSource>\n" +
      "</item>\n" +
      "</ResultList>\n" +
      "<CheckState>2</CheckState>\n" +
      "</CopyrightCheckResult>\n" +
      "</xml>";
    WxMpXmlMessage wxMessage = WxMpXmlMessage.fromXml(xml);
    assertEquals(wxMessage.getToUser(), "gh_4d00ed8d6399");
    assertEquals(wxMessage.getFromUser(), "oV5CrjpxgaGXNHIQigzNlgLTnwic");
    assertEquals(wxMessage.getCreateTime(), Long.valueOf(1481013459));
    assertEquals(wxMessage.getMsgType(), WxConsts.XmlMsgType.EVENT);
    assertEquals(wxMessage.getEvent(), "MASSSENDJOBFINISH");
    assertEquals(wxMessage.getMsgId(), Long.valueOf(1000001625L));
    assertEquals(wxMessage.getStatus(), "err(30003)");
    assertEquals(wxMessage.getTotalCount(), Integer.valueOf(0));
    assertEquals(wxMessage.getFilterCount(), Integer.valueOf(0));
    assertEquals(wxMessage.getSentCount(), Integer.valueOf(0));
    assertEquals(wxMessage.getErrorCount(), Integer.valueOf(0));

    final Map<String, Object> allFields = wxMessage.getAllFieldsMap();
    assertThat(allFields).isNotNull();
    final Map<String, Object> copyrightCheckResult = (Map<String, Object>) allFields.get("CopyrightCheckResult");
    List<Map<String, Object>> resultList = (List<Map<String, Object>>) ((Map<String, Object>) copyrightCheckResult
      .get("ResultList")).get("item");
    assertThat(copyrightCheckResult).isNotNull();

    assertThat(copyrightCheckResult.get("Count")).isEqualTo("2");
    assertThat(copyrightCheckResult.get("CheckState")).isEqualTo("2");

    assertThat(resultList.get(0).get("ArticleIdx")).isEqualTo("1");
    assertThat(resultList.get(0).get("UserDeclareState")).isEqualTo("0");
    assertThat(resultList.get(0).get("AuditState")).isEqualTo("2");
    assertThat(resultList.get(0).get("OriginalArticleUrl")).isEqualTo("Url_1");
    assertThat(resultList.get(0).get("OriginalArticleType")).isEqualTo("1");
    assertThat(resultList.get(0).get("CanReprint")).isEqualTo("1");
    assertThat(resultList.get(0).get("NeedReplaceContent")).isEqualTo("1");
    assertThat(resultList.get(0).get("NeedShowReprintSource")).isEqualTo("1");

    assertThat(resultList.get(1).get("ArticleIdx")).isEqualTo("2");
    assertThat(resultList.get(1).get("UserDeclareState")).isEqualTo("0");
    assertThat(resultList.get(1).get("AuditState")).isEqualTo("2");
    assertThat(resultList.get(1).get("OriginalArticleUrl")).isEqualTo("Url_2");
    assertThat(resultList.get(1).get("OriginalArticleType")).isEqualTo("1");
    assertThat(resultList.get(1).get("CanReprint")).isEqualTo("1");
    assertThat(resultList.get(1).get("NeedReplaceContent")).isEqualTo("1");
    assertThat(resultList.get(1).get("NeedShowReprintSource")).isEqualTo("1");

    // 强类型 CopyrightCheckResult 断言
    CopyrightCheckResult checkResult = wxMessage.getCopyrightCheckResult();
    assertThat(checkResult).isNotNull();
    assertEquals(checkResult.getCount(), Long.valueOf(2L));
    assertEquals(checkResult.getCheckState(), Integer.valueOf(2));
    assertThat(checkResult.getResultList()).hasSize(2);
    assertEquals(checkResult.getResultList().get(0).getArticleIdx(), Integer.valueOf(1));
    assertEquals(checkResult.getResultList().get(0).getUserDeclareState(), Integer.valueOf(0));
    assertEquals(checkResult.getResultList().get(0).getAuditState(), Integer.valueOf(2));
    assertEquals(checkResult.getResultList().get(0).getOriginalArticleUrl(), "Url_1");
    assertEquals(checkResult.getResultList().get(0).getOriginalArticleType(), Integer.valueOf(1));
    assertEquals(checkResult.getResultList().get(0).getCanReprint(), Integer.valueOf(1));
    assertEquals(checkResult.getResultList().get(0).getNeedReplaceContent(), Integer.valueOf(1));
    assertEquals(checkResult.getResultList().get(0).getNeedShowReprintSource(), Integer.valueOf(1));
    assertEquals(checkResult.getResultList().get(1).getArticleIdx(), Integer.valueOf(2));
    assertEquals(checkResult.getResultList().get(1).getOriginalArticleUrl(), "Url_2");

    String emptyResultXml = "<xml><ToUserName><![CDATA[gh_3]]></ToUserName>"
      + "<FromUserName><![CDATA[oEmpty]]></FromUserName><CreateTime>1408090607</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType><Event><![CDATA[MASSSENDJOBFINISH]]></Event>"
      + "<MsgID>2001</MsgID><Status><![CDATA[send success]]></Status>"
      + "<TotalCount>10</TotalCount><FilterCount>10</FilterCount><SentCount>10</SentCount><ErrorCount>0</ErrorCount>"
      + "<CopyrightCheckResult><Count>0</Count><ResultList/><CheckState>1</CheckState></CopyrightCheckResult>"
      + "</xml>";
    WxMpXmlMessage emptyMsg = WxMpXmlMessage.fromXml(emptyResultXml);
    assertThat(emptyMsg.getCopyrightCheckResult()).isNotNull();
    assertEquals(emptyMsg.getCopyrightCheckResult().getCount(), Long.valueOf(0L));
    assertEquals(emptyMsg.getCopyrightCheckResult().getCheckState(), Integer.valueOf(1));
    assertThat(emptyMsg.getCopyrightCheckResult().getResultList()).isNullOrEmpty();
  }

  public void testCustomMenuPushEventsFromXml() {
    String clickXml = "<xml><ToUserName><![CDATA[toUser]]></ToUserName>"
      + "<FromUserName><![CDATA[FromUser]]></FromUserName><CreateTime>123456789</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType><Event><![CDATA[CLICK]]></Event>"
      + "<EventKey><![CDATA[EVENTKEY]]></EventKey></xml>";
    WxMpXmlMessage clickMsg = WxMpXmlMessage.fromXml(clickXml);
    assertEquals(clickMsg.getEvent(), WxConsts.EventType.CLICK);
    assertEquals(clickMsg.getEventKey(), "EVENTKEY");

    String viewXml = "<xml><ToUserName><![CDATA[toUser]]></ToUserName>"
      + "<FromUserName><![CDATA[FromUser]]></FromUserName><CreateTime>123456789</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType><Event><![CDATA[VIEW]]></Event>"
      + "<EventKey><![CDATA[www.qq.com]]></EventKey><MenuId>1001</MenuId></xml>";
    WxMpXmlMessage viewMsg = WxMpXmlMessage.fromXml(viewXml);
    assertEquals(viewMsg.getEvent(), WxConsts.EventType.VIEW);
    assertEquals(viewMsg.getEventKey(), "www.qq.com");
    assertEquals(viewMsg.getMenuId(), Long.valueOf(1001L));

    String viewMiniXml = "<xml><ToUserName><![CDATA[toUser]]></ToUserName>"
      + "<FromUserName><![CDATA[FromUser]]></FromUserName><CreateTime>123456789</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType><Event><![CDATA[view_miniprogram]]></Event>"
      + "<EventKey><![CDATA[pages/index/index]]></EventKey><MenuId>1002</MenuId></xml>";
    WxMpXmlMessage viewMiniMsg = WxMpXmlMessage.fromXml(viewMiniXml);
    assertEquals(viewMiniMsg.getEvent(), WxConsts.EventType.VIEW_MINIPROGRAM);
    assertEquals(viewMiniMsg.getEventKey(), "pages/index/index");
    assertEquals(viewMiniMsg.getMenuId(), Long.valueOf(1002L));

    String scancodeXml = "<xml><ToUserName><![CDATA[gh_e136c6e50636]]></ToUserName>"
      + "<FromUserName><![CDATA[oMgHVjngRipVsoxg6TuX3vz6glDg]]></FromUserName>"
      + "<CreateTime>1408090606</CreateTime><MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[scancode_waitmsg]]></Event><EventKey><![CDATA[6]]></EventKey>"
      + "<ScanCodeInfo><ScanType><![CDATA[qrcode]]></ScanType>"
      + "<ScanResult><![CDATA[2]]></ScanResult></ScanCodeInfo></xml>";
    WxMpXmlMessage scancodeMsg = WxMpXmlMessage.fromXml(scancodeXml);
    assertEquals(scancodeMsg.getEvent(), WxConsts.EventType.SCANCODE_WAITMSG);
    assertEquals(scancodeMsg.getScanCodeInfo().getScanType(), "qrcode");
    assertEquals(scancodeMsg.getScanCodeInfo().getScanResult(), "2");

    String picWeixinXml = "<xml><ToUserName><![CDATA[gh_e136c6e50636]]></ToUserName>"
      + "<FromUserName><![CDATA[oMgHVjngRipVsoxg6TuX3vz6glDg]]></FromUserName>"
      + "<CreateTime>1408090816</CreateTime><MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[pic_weixin]]></Event><EventKey><![CDATA[6]]></EventKey>"
      + "<SendPicsInfo><Count>1</Count><PicList><item>"
      + "<PicMd5Sum><![CDATA[5a75aaca956d97be686719218f275c6b]]></PicMd5Sum>"
      + "</item></PicList></SendPicsInfo></xml>";
    WxMpXmlMessage picMsg = WxMpXmlMessage.fromXml(picWeixinXml);
    assertEquals(picMsg.getEvent(), WxConsts.EventType.PIC_WEIXIN);
    assertEquals(picMsg.getSendPicsInfo().getCount(), Long.valueOf(1L));
    assertEquals(picMsg.getSendPicsInfo().getPicList().get(0).getPicMd5Sum(), "5a75aaca956d97be686719218f275c6b");

    String locationXml = "<xml><ToUserName><![CDATA[gh_e136c6e50636]]></ToUserName>"
      + "<FromUserName><![CDATA[oMgHVjngRipVsoxg6TuX3vz6glDg]]></FromUserName>"
      + "<CreateTime>1408091189</CreateTime><MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[location_select]]></Event><EventKey><![CDATA[6]]></EventKey>"
      + "<SendLocationInfo><Location_X><![CDATA[23]]></Location_X>"
      + "<Location_Y><![CDATA[113]]></Location_Y><Scale><![CDATA[15]]></Scale>"
      + "<Label><![CDATA[广州市海珠区客村艺苑路106号]]></Label>"
      + "<Poiname><![CDATA[]]></Poiname></SendLocationInfo></xml>";
    WxMpXmlMessage locMsg = WxMpXmlMessage.fromXml(locationXml);
    assertEquals(locMsg.getEvent(), WxConsts.EventType.LOCATION_SELECT);
    assertEquals(locMsg.getSendLocationInfo().getLocationX(), "23");
    assertEquals(locMsg.getSendLocationInfo().getScale(), "15");
  }

  public void testSubMsgPopupFromXml() {

    String xml = "<xml>"
      + "<ToUserName><![CDATA[gh_123456789abc]]></ToUserName>"
      + "<FromUserName><![CDATA[otFpruAK8D-E6EfStSYonYSBZ8_4]]></FromUserName>"
      + "<CreateTime>1610969440</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[subscribe_msg_popup_event]]></Event>"
      + "<SubscribeMsgPopupEvent>"
      + "<List>"
      + "<TemplateId><![CDATA[VRR0UEO9VJOLs0MHlU0OilqX6MVFDwH3_3gz3Oc0NIc]]></TemplateId>"
      + "<SubscribeStatusString><![CDATA[accept]]></SubscribeStatusString>"
      + "<PopupScene>2</PopupScene>"
      + "</List>"
      + "<List>"
      + "<TemplateId><![CDATA[9nLIlbOQZC5Y89AZteFEux3WCXRRRG5Wfzkpssu4bLI]]></TemplateId>"
      + "<SubscribeStatusString><![CDATA[reject]]></SubscribeStatusString>"
      + "<PopupScene>2</PopupScene>"
      + "</List>"
      + "</SubscribeMsgPopupEvent>"
      + "</xml>";

    WxMpXmlMessage wxMessage = WxMpXmlMessage.fromXml(xml);
    WxMpSubscribeMsgEvent.PopupEvent popupEvent = wxMessage.getSubscribeMsgPopupEvent().getList().get(0);
    assertEquals(popupEvent.getTemplateId(), "VRR0UEO9VJOLs0MHlU0OilqX6MVFDwH3_3gz3Oc0NIc");
    assertEquals(popupEvent.getSubscribeStatusString(), "accept");
    assertEquals(popupEvent.getPopupScene(), "2");
    WxMpSubscribeMsgEvent.PopupEvent popupEvent2 = wxMessage.getSubscribeMsgPopupEvent().getList().get(1);
    assertEquals(popupEvent2.getTemplateId(), "9nLIlbOQZC5Y89AZteFEux3WCXRRRG5Wfzkpssu4bLI");
    assertEquals(popupEvent2.getSubscribeStatusString(), "reject");
    assertEquals(popupEvent2.getPopupScene(), "2");
  }

  public void testSubMsgChangeFromXml() {

    String xml = "<xml>"
      + "<ToUserName><![CDATA[gh_123456789abc]]></ToUserName>"
      + "<FromUserName><![CDATA[otFpruAK8D-E6EfStSYonYSBZ8_4]]></FromUserName>"
      + "<CreateTime>1610969440</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[subscribe_msg_change_event]]></Event>"
      + "<SubscribeMsgChangeEvent>"
      + "<List>"
      + "<TemplateId><![CDATA[VRR0UEO9VJOLs0MHlU0OilqX6MVFDwH3_3gz3Oc0NIc]]></TemplateId>"
      + "<SubscribeStatusString><![CDATA[reject]]></SubscribeStatusString>"
      + "</List>"
      + "</SubscribeMsgChangeEvent>"
      + "</xml>";

    WxMpXmlMessage wxMessage = WxMpXmlMessage.fromXml(xml);
    WxMpSubscribeMsgEvent.ChangeEvent changeEvent = wxMessage.getSubscribeMsgChangeEvent().getList().get(0);
    assertEquals(changeEvent.getTemplateId(), "VRR0UEO9VJOLs0MHlU0OilqX6MVFDwH3_3gz3Oc0NIc");
    assertEquals(changeEvent.getSubscribeStatusString(), "reject");
  }

  public void testSubMsgSentFromXml() {

    String xml = "<xml>"
      + "<ToUserName><![CDATA[gh_123456789abc]]></ToUserName>"
      + "<FromUserName><![CDATA[otFpruAK8D-E6EfStSYonYSBZ8_4]]></FromUserName>"
      + "<CreateTime>1610969440</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[subscribe_msg_sent_event]]></Event>"
      + "<SubscribeMsgSentEvent>"
      + "<List>"
      + "<TemplateId><![CDATA[VRR0UEO9VJOLs0MHlU0OilqX6MVFDwH3_3gz3Oc0NIc]]></TemplateId>"
      + "<MsgID>1700827132819554304</MsgID>"
      + "<ErrorCode>0</ErrorCode>"
      + "<ErrorStatus><![CDATA[success]]></ErrorStatus>"
      + "</List>"
      + "</SubscribeMsgSentEvent>"
      + "</xml>";

    WxMpXmlMessage wxMessage = WxMpXmlMessage.fromXml(xml);
    WxMpSubscribeMsgEvent.SentEvent sentEvent = wxMessage.getSubscribeMsgSentEvent().getList().get(0);
    assertEquals(sentEvent.getTemplateId(), "VRR0UEO9VJOLs0MHlU0OilqX6MVFDwH3_3gz3Oc0NIc");
    assertEquals(sentEvent.getMsgId(), "1700827132819554304");
    assertEquals(sentEvent.getErrorCode(), "0");
    assertEquals(sentEvent.getErrorStatus(), "success");
  }

  public void testReceivingBasicEventsFromXml() {
    String unsubscribeXml = "<xml><ToUserName><![CDATA[gh_mp]]></ToUserName>"
      + "<FromUserName><![CDATA[openid_user1]]></FromUserName><CreateTime>1700000001</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType><Event><![CDATA[unsubscribe]]></Event></xml>";
    WxMpXmlMessage unsubscribeMsg = WxMpXmlMessage.fromXml(unsubscribeXml);
    assertEquals(unsubscribeMsg.getEvent(), WxConsts.EventType.UNSUBSCRIBE);

    String scanXml = "<xml><ToUserName><![CDATA[gh_mp]]></ToUserName>"
      + "<FromUserName><![CDATA[openid_user2]]></FromUserName><CreateTime>1700000002</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType><Event><![CDATA[SCAN]]></Event>"
      + "<EventKey><![CDATA[SCENE_VALUE]]></EventKey><Ticket><![CDATA[TICKET_SCAN]]></Ticket></xml>";
    WxMpXmlMessage scanMsg = WxMpXmlMessage.fromXml(scanXml);
    assertEquals(scanMsg.getEvent(), WxConsts.EventType.SCAN);
    assertEquals(scanMsg.getEventKey(), "SCENE_VALUE");
    assertEquals(scanMsg.getTicket(), "TICKET_SCAN");

    String locationXml = "<xml><ToUserName><![CDATA[gh_mp]]></ToUserName>"
      + "<FromUserName><![CDATA[openid_user3]]></FromUserName><CreateTime>1700000003</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType><Event><![CDATA[LOCATION]]></Event>"
      + "<Latitude>23.137466</Latitude><Longitude>113.352425</Longitude><Precision>119.385040</Precision></xml>";
    WxMpXmlMessage locationMsg = WxMpXmlMessage.fromXml(locationXml);
    assertEquals(locationMsg.getEvent(), WxConsts.EventType.LOCATION);
    assertEquals(locationMsg.getLatitude(), Double.valueOf(23.137466));
    assertEquals(locationMsg.getLongitude(), Double.valueOf(113.352425));
    assertEquals(locationMsg.getPrecision(), Double.valueOf(119.385040));
  }

  public void testAccreditationEventsFromXmlAndDesensitization() {
    String successXml = "<xml><ToUserName><![CDATA[gh_mp]]></ToUserName>"
      + "<FromUserName><![CDATA[SECRET_MP_OPENID]]></FromUserName><CreateTime>1442401156</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[qualification_verify_success]]></Event>"
      + "<ExpiredTime>1473937156</ExpiredTime></xml>";
    WxMpXmlMessage successMsg = WxMpXmlMessage.fromXml(successXml);
    assertEquals(successMsg.getEvent(), WxMpEventConstants.Qualification.QUALIFICATION_VERIFY_SUCCESS);
    assertEquals(successMsg.getExpiredTime(), Long.valueOf(1473937156L));
    assertFalse(successMsg.toString().contains("SECRET_MP_OPENID"));

    String failXml = "<xml><ToUserName><![CDATA[gh_mp]]></ToUserName>"
      + "<FromUserName><![CDATA[SECRET_MP_OPENID]]></FromUserName><CreateTime>1442401156</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[qualification_verify_fail]]></Event>"
      + "<FailTime>1442401122</FailTime><FailReason><![CDATA[资料不全]]></FailReason></xml>";
    WxMpXmlMessage failMsg = WxMpXmlMessage.fromXml(failXml);
    assertEquals(failMsg.getEvent(), WxMpEventConstants.Qualification.QUALIFICATION_VERIFY_FAIL);
    assertEquals(failMsg.getFailTime(), Long.valueOf(1442401122L));
    assertEquals(failMsg.getFailReason(), "资料不全");
    assertFalse(failMsg.toString().contains("SECRET_MP_OPENID"));

    String namingSuccessXml = "<xml><ToUserName><![CDATA[gh_mp]]></ToUserName>"
      + "<FromUserName><![CDATA[o1]]></FromUserName><CreateTime>1442401093</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType><Event><![CDATA[naming_verify_success]]></Event>"
      + "<ExpiredTime>1473937093</ExpiredTime></xml>";
    assertEquals(WxMpXmlMessage.fromXml(namingSuccessXml).getEvent(),
      WxMpEventConstants.Qualification.NAMING_VERIFY_SUCCESS);

    String namingFailXml = "<xml><ToUserName><![CDATA[gh_mp]]></ToUserName>"
      + "<FromUserName><![CDATA[o1]]></FromUserName><CreateTime>1442401061</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType><Event><![CDATA[naming_verify_fail]]></Event>"
      + "<FailTime>1442401061</FailTime><FailReason><![CDATA[名称侵权]]></FailReason></xml>";
    assertEquals(WxMpXmlMessage.fromXml(namingFailXml).getFailReason(), "名称侵权");

    String renewXml = "<xml><ToUserName><![CDATA[gh_mp]]></ToUserName>"
      + "<FromUserName><![CDATA[o1]]></FromUserName><CreateTime>1442401004</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType><Event><![CDATA[annual_renew]]></Event>"
      + "<ExpiredTime>1442401004</ExpiredTime></xml>";
    assertEquals(WxMpXmlMessage.fromXml(renewXml).getEvent(), WxMpEventConstants.Qualification.ANNUAL_RENEW);

    String expiredXml = "<xml><ToUserName><![CDATA[gh_mp]]></ToUserName>"
      + "<FromUserName><![CDATA[o1]]></FromUserName><CreateTime>1442400900</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType><Event><![CDATA[verify_expired]]></Event>"
      + "<ExpiredTime>1442400900</ExpiredTime></xml>";
    assertEquals(WxMpXmlMessage.fromXml(expiredXml).getEvent(), WxMpEventConstants.Qualification.VERIFY_EXPIRED);
  }

  public void testCardAndGiftCardEventsFromXmlAndDesensitization() {
    String notPassXml = "<xml><ToUserName><![CDATA[gh_mp]]></ToUserName>"
      + "<FromUserName><![CDATA[SECRET_CARD_USER]]></FromUserName><CreateTime>123456789</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType><Event><![CDATA[card_not_pass_check]]></Event>"
      + "<CardId><![CDATA[card_id_1]]></CardId><RefuseReason><![CDATA[不符合规范]]></RefuseReason></xml>";
    WxMpXmlMessage notPassMsg = WxMpXmlMessage.fromXml(notPassXml);
    assertEquals(notPassMsg.getEvent(), WxMpEventConstants.Card.CARD_NOT_PASS_CHECK);
    assertEquals(notPassMsg.getCardId(), "card_id_1");
    assertEquals(notPassMsg.getRefuseReason(), "不符合规范");
    assertFalse(notPassMsg.toString().contains("SECRET_CARD_USER"));

    String getCardXml = "<xml><ToUserName><![CDATA[gh_mp]]></ToUserName>"
      + "<FromUserName><![CDATA[SECRET_CARD_USER]]></FromUserName>"
      + "<FriendUserName><![CDATA[SECRET_FRIEND_USER]]></FriendUserName><CreateTime>1408622107</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType><Event><![CDATA[user_get_card]]></Event>"
      + "<CardId><![CDATA[card_id_2]]></CardId><IsGiveByFriend>1</IsGiveByFriend>"
      + "<UserCardCode><![CDATA[SECRET_CARD_CODE]]></UserCardCode>"
      + "<OuterStr><![CDATA[12b]]></OuterStr><IsRestoreMemberCard>0</IsRestoreMemberCard>"
      + "<IsRecommendByFriend>1</IsRecommendByFriend>"
      + "<UnionId><![CDATA[SECRET_UNIONID]]></UnionId></xml>";
    WxMpXmlMessage getCardMsg = WxMpXmlMessage.fromXml(getCardXml);
    assertEquals(getCardMsg.getEvent(), WxMpEventConstants.Card.USER_GET_CARD);
    assertEquals(getCardMsg.getUserCardCode(), "SECRET_CARD_CODE");
    assertEquals(getCardMsg.getIsGiveByFriend(), Integer.valueOf(1));
    assertEquals(getCardMsg.getOuterStr(), "12b");
    assertEquals(getCardMsg.getUnionId(), "SECRET_UNIONID");
    assertFalse(getCardMsg.toString().contains("SECRET_CARD_USER"));
    assertFalse(getCardMsg.toString().contains("SECRET_FRIEND_USER"));
    assertFalse(getCardMsg.toString().contains("SECRET_CARD_CODE"));
    assertFalse(getCardMsg.toString().contains("SECRET_UNIONID"));

    String consumeXml = "<xml><ToUserName><![CDATA[gh_mp]]></ToUserName>"
      + "<FromUserName><![CDATA[SECRET_CARD_USER]]></FromUserName><CreateTime>1408622107</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType><Event><![CDATA[user_consume_card]]></Event>"
      + "<CardId><![CDATA[card_id_2]]></CardId><UserCardCode><![CDATA[SECRET_CARD_CODE]]></UserCardCode>"
      + "<ConsumeSource><![CDATA[FROM_API]]></ConsumeSource>"
      + "<LocationName><![CDATA[中关村店]]></LocationName>"
      + "<StaffOpenId><![CDATA[SECRET_STAFF_OPENID]]></StaffOpenId>"
      + "<VerifyCode><![CDATA[SECRET_VERIFY_CODE]]></VerifyCode>"
      + "<RemarkAmount><![CDATA[100]]></RemarkAmount></xml>";
    WxMpXmlMessage consumeMsg = WxMpXmlMessage.fromXml(consumeXml);
    assertEquals(consumeMsg.getEvent(), WxMpEventConstants.Card.USER_CONSUME_CARD);
    assertEquals(consumeMsg.getStaffOpenId(), "SECRET_STAFF_OPENID");
    assertEquals(consumeMsg.getVerifyCode(), "SECRET_VERIFY_CODE");
    assertFalse(consumeMsg.toString().contains("SECRET_STAFF_OPENID"));
    assertFalse(consumeMsg.toString().contains("SECRET_VERIFY_CODE"));

    String giftPayXml = "<xml><ToUserName><![CDATA[gh_mp]]></ToUserName>"
      + "<FromUserName><![CDATA[SECRET_GIFT_BUYER]]></FromUserName><CreateTime>1472631550</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType><Event><![CDATA[giftcard_pay_done]]></Event>"
      + "<PageId><![CDATA[PAGE_SHELF_001]]></PageId>"
      + "<OrderId><![CDATA[SECRET_GIFT_ORDER_001]]></OrderId>"
      + "<IsChatRoom>true</IsChatRoom></xml>";
    WxMpXmlMessage giftPayMsg = WxMpXmlMessage.fromXml(giftPayXml);
    assertEquals(giftPayMsg.getEvent(), WxMpEventConstants.Card.GIFTCARD_PAY_DONE);
    assertEquals(giftPayMsg.getPageId(), "PAGE_SHELF_001");
    assertEquals(giftPayMsg.getOrderId(), "SECRET_GIFT_ORDER_001");
    assertEquals(giftPayMsg.getIsChatRoom(), "true");
    assertFalse(giftPayMsg.toString().contains("SECRET_GIFT_BUYER"));
    assertFalse(giftPayMsg.toString().contains("SECRET_GIFT_ORDER_001"));
  }
}
