package me.chanjar.weixin.cp.bean.message;

import java.util.Arrays;
import me.chanjar.weixin.cp.constant.WxCpConsts;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;

public class WxCpXmlApprovalCallbackTest {

  @Test
  public void shouldParseSysApprovalChangeWithSpNoStrAndProcessList() {
    String xml = "<xml>"
      + "<ToUserName><![CDATA[ww1cSD21f1e9c0caaa]]></ToUserName>"
      + "<FromUserName><![CDATA[sys]]></FromUserName>"
      + "<CreateTime>1571732272</CreateTime>"
      + "<MsgType><![CDATA[event]]></MsgType>"
      + "<Event><![CDATA[sys_approval_change]]></Event>"
      + "<AgentID>3010040</AgentID>"
      + "<ApprovalInfo>"
      + "<SpNoStr><![CDATA[202506110001]]></SpNoStr>"
      + "<SpNo>202506110001</SpNo>"
      + "<SpName><![CDATA[示例模板]]></SpName>"
      + "<SpStatus>1</SpStatus>"
      + "<TemplateId><![CDATA[TPL_1]]></TemplateId>"
      + "<ApplyTime>1571728713</ApplyTime>"
      + "<Applyer><UserId><![CDATA[WuJunJie]]></UserId><Party><![CDATA[1]]></Party></Applyer>"
      + "<ProcessList>"
      + "  <NodeList>"
      + "    <NodeType>1</NodeType>"
      + "    <SpStatus>2</SpStatus>"
      + "    <ApvRel>2</ApvRel>"
      + "    <SubNodeList>"
      + "      <UserInfo><UserId><![CDATA[userid1]]></UserId></UserInfo>"
      + "      <Speech><![CDATA[同意]]></Speech>"
      + "      <SpYj>2</SpYj>"
      + "      <Sptime>1700000001</Sptime>"
      + "      <MediaIds><![CDATA[MEDIA_1]]></MediaIds>"
      + "      <MediaIds><![CDATA[MEDIA_2]]></MediaIds>"
      + "    </SubNodeList>"
      + "    <SubNodeList>"
      + "      <UserInfo><UserId><![CDATA[userid2]]></UserId></UserInfo>"
      + "      <Speech><![CDATA[]]></Speech>"
      + "      <SpYj>1</SpYj>"
      + "      <Sptime>0</Sptime>"
      + "    </SubNodeList>"
      + "  </NodeList>"
      + "  <NodeList>"
      + "    <NodeType>2</NodeType>"
      + "    <SubNodeList>"
      + "      <UserInfo><UserId><![CDATA[userid3]]></UserId></UserInfo>"
      + "    </SubNodeList>"
      + "  </NodeList>"
      + "</ProcessList>"
      + "<StatuChangeEvent>10</StatuChangeEvent>"
      + "</ApprovalInfo>"
      + "</xml>";

    WxCpXmlMessage msg = WxCpXmlMessage.fromXml(xml);
    assertEquals(msg.getEvent(), WxCpConsts.EventType.SYS_APPROVAL_CHANGE);
    WxCpXmlApprovalInfo info = msg.getApprovalInfo();
    assertNotNull(info);
    assertEquals(info.getSpNoStr(), "202506110001");
    assertEquals(info.getSpNo(), "202506110001");
    assertEquals(info.getStatusChangeEvent(), Integer.valueOf(10));

    assertNotNull(info.getProcessList());
    assertEquals(info.getProcessList().getNodeList().size(), 2);

    WxCpXmlApprovalInfo.ProcessNode node1 = info.getProcessList().getNodeList().get(0);
    assertEquals(node1.getNodeType(), Integer.valueOf(1));
    assertEquals(node1.getSpStatus(), Integer.valueOf(2));
    assertEquals(node1.getApvRel(), Integer.valueOf(2));
    assertEquals(node1.getSubNodeList().size(), 2);

    WxCpXmlApprovalInfo.ProcessSubNode sub1 = node1.getSubNodeList().get(0);
    assertEquals(sub1.getUserInfo().getUserId(), "userid1");
    assertEquals(sub1.getSpeech(), "同意");
    assertEquals(sub1.getSpYj(), Integer.valueOf(2));
    assertEquals(sub1.getSptime(), Long.valueOf(1700000001L));
    assertEquals(sub1.getMediaIds(), Arrays.asList("MEDIA_1", "MEDIA_2"));

    WxCpXmlApprovalInfo.ProcessNode node2 = info.getProcessList().getNodeList().get(1);
    assertEquals(node2.getNodeType(), Integer.valueOf(2));
    assertEquals(node2.getSubNodeList().get(0).getUserInfo().getUserId(), "userid3");
  }
}
