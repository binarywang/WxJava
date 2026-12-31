package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.external.WxCpContactWayInfo;
import me.chanjar.weixin.cp.bean.external.WxCpGetMomentComments;
import me.chanjar.weixin.cp.bean.external.WxCpGetMomentTask;
import me.chanjar.weixin.cp.bean.external.WxCpGroupWelcomeTemplateResult;
import me.chanjar.weixin.cp.bean.external.WxCpMsgTemplate;
import me.chanjar.weixin.cp.bean.external.WxCpUpdateRemarkRequest;
import me.chanjar.weixin.cp.bean.external.WxCpUserExternalGroupChatInfo;
import me.chanjar.weixin.cp.bean.external.WxCpWelcomeMsg;
import me.chanjar.weixin.cp.bean.external.contact.FollowedUser;
import me.chanjar.weixin.cp.bean.external.contact.WxCpExternalContactBatchInfo;
import me.chanjar.weixin.cp.bean.external.contact.WxCpExternalContactInfo;
import me.chanjar.weixin.cp.bean.external.interceptrule.WxCpInterceptRuleInfo;
import me.chanjar.weixin.cp.bean.external.msg.Text;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.File;
import java.io.Serializable;
import java.util.Collections;
import java.util.Date;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 第一批企业微信路径审计子域3（客户联系）离线单元测试.
 */
public class WxCpAuditBatch1Subdomain3Test {
  private WxCpService cpService;
  private WxCpExternalContactServiceImpl service;

  @BeforeMethod
  public void setUp() {
    cpService = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cpService.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(invocation -> "https://api.test" + invocation.getArgument(0));
    service = new WxCpExternalContactServiceImpl(cpService);
  }

  @Test
  public void testNewContractFieldsMarkSourceFailInfoAndExtraRule() {
    WxCpContactWayInfo wayInfo = WxCpContactWayInfo.fromJson("{\"errcode\":0,\"errmsg\":\"ok\",\"contact_way\":{"
      + "\"config_id\":\"cfg1\",\"type\":1,\"scene\":2,\"mark_source\":true,\"user\":[\"secret_u\"],\"unionid\":\"secret_uid\"}}");
    assertEquals(wayInfo.getContactWay().getMarkSource(), Boolean.TRUE);
    assertFalse(wayInfo.toString().contains("secret_u"));
    assertFalse(wayInfo.getContactWay().toString().contains("secret_uid"));

    WxCpExternalContactBatchInfo batchInfo = WxCpExternalContactBatchInfo.fromJson(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"external_contact_list\":[],\"fail_info\":{\"unlicensed_userid_list\":[\"u_unlicensed\"]}}");
    assertNotNull(batchInfo.getFailInfo());
    assertEquals(batchInfo.getFailInfo().getUnlicensedUserIdList(), Collections.singletonList("u_unlicensed"));
    assertFalse(batchInfo.toString().contains("u_unlicensed"));

    WxCpInterceptRuleInfo ruleInfo = WxCpInterceptRuleInfo.fromJson("{\"errcode\":0,\"errmsg\":\"ok\",\"rule\":{"
      + "\"rule_id\":\"r1\",\"rule_name\":\"敏感词\",\"word_list\":[\"forbidden_word\"],"
      + "\"extra_rule\":{\"semantics_list\":[1,2]},\"intercept_type\":1}}");
    assertEquals(ruleInfo.getRule().getExtraRule().getSemanticsList().size(), 2);
    assertFalse(ruleInfo.toString().contains("forbidden_word"));
  }

  @Test
  public void testUrlEncodingAndNullFieldFiltering() throws Exception {
    when(cpService.get(eq("https://api.test/cgi-bin/externalcontact/get?external_userid=ext%261&cursor=cur%3D2"), isNull()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"external_contact\":{\"external_userid\":\"ext&1\"}}");
    WxCpExternalContactInfo detail = service.getContactDetail("ext&1", "cur=2");
    assertNotNull(detail.getExternalContact());
    assertFalse(detail.toString().contains("ext&1"));

    when(cpService.get(eq("https://api.test/cgi-bin/externalcontact/get_moment_task_result"), eq("jobid=job%261")))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"status\":3}");
    assertEquals(service.getMomentTaskResult("job&1").getStatus(), Integer.valueOf(3));

    when(cpService.post(eq("https://api.test/cgi-bin/externalcontact/list_contact_way"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"contact_way\":[]}");
    service.listContactWay(null, null, null, null);
    ArgumentCaptor<String> wayCaptor = ArgumentCaptor.forClass(String.class);
    verify(cpService).post(eq("https://api.test/cgi-bin/externalcontact/list_contact_way"), wayCaptor.capture());
    assertEquals(wayCaptor.getValue(), "{}");

    when(cpService.post(eq("https://api.test/cgi-bin/externalcontact/get_product_album_list"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"product_list\":[]}");
    service.getProductAlbumList(null, null);
    ArgumentCaptor<String> albumCaptor = ArgumentCaptor.forClass(String.class);
    verify(cpService).post(eq("https://api.test/cgi-bin/externalcontact/get_product_album_list"), albumCaptor.capture());
    assertEquals(albumCaptor.getValue(), "{}");

    when(cpService.post(eq("https://api.test/cgi-bin/externalcontact/get_groupmsg_list_v2"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"group_msg_list\":[]}");
    service.getGroupMsgListV2(null, new Date(1000L), new Date(2000L), null, null, null, null);
    ArgumentCaptor<String> msgCaptor = ArgumentCaptor.forClass(String.class);
    verify(cpService).post(eq("https://api.test/cgi-bin/externalcontact/get_groupmsg_list_v2"), msgCaptor.capture());
    JsonObject msgBody = GsonParser.parse(msgCaptor.getValue());
    assertFalse(msgBody.has("creator"));
    assertFalse(msgBody.has("limit"));
    assertFalse(msgBody.has("cursor"));

    when(cpService.post(eq("https://api.test/cgi-bin/externalcontact/get_groupmsg_task"), any(JsonObject.class)))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"task_list\":[]}");
    service.getGroupMsgTask("msg_1", null, null);
    ArgumentCaptor<JsonObject> taskCaptor = ArgumentCaptor.forClass(JsonObject.class);
    verify(cpService).post(eq("https://api.test/cgi-bin/externalcontact/get_groupmsg_task"), taskCaptor.capture());
    assertFalse(taskCaptor.getValue().has("limit"));
    assertFalse(taskCaptor.getValue().has("cursor"));
  }

  @Test
  public void testValidationRedactionSerializableAndSanitize() throws Exception {
    try {
      service.getExternalContact(" ");
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
      // expected
    }
    try {
      service.uploadAttachment("image", 1, (File) null);
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
      // expected
    }

    assertTrue(new WxCpGetMomentComments.CommentLikeItem() instanceof Serializable);
    assertTrue(new WxCpGetMomentTask.MomentTaskItem() instanceof Serializable);
    assertTrue(new WxCpUserExternalGroupChatInfo.Invitor() instanceof Serializable);
    assertTrue(new WxCpUserExternalGroupChatInfo.GroupAdmin() instanceof Serializable);

    FollowedUser fu = new FollowedUser();
    fu.setUserId("secret_staff");
    fu.setRemarkMobiles(new String[]{"13900139000"});
    assertFalse(fu.toString().contains("secret_staff"));
    assertFalse(fu.toString().contains("13900139000"));

    Text t1 = new Text();
    t1.setContent("secret_text");
    WxCpMsgTemplate tpl = WxCpMsgTemplate.builder().sender("secret_sender").text(t1).build();
    assertFalse(tpl.toString().contains("secret_sender"));
    assertFalse(tpl.toString().contains("secret_text"));

    WxCpWelcomeMsg welcome = WxCpWelcomeMsg.builder().welcomeCode("secret_code").build();
    assertFalse(welcome.toString().contains("secret_code"));

    Text t2 = new Text();
    t2.setContent("secret_group_text");
    WxCpGroupWelcomeTemplateResult groupWelcome = WxCpGroupWelcomeTemplateResult.builder()
      .text(t2).templateId("t1").build();
    assertFalse(groupWelcome.toString().contains("secret_group_text"));

    WxCpUpdateRemarkRequest remarkReq = WxCpUpdateRemarkRequest.builder()
      .userId("u_secret").externalUserId("ext_secret").remarkMobiles(new String[]{"13811112222"}).build();
    assertFalse(remarkReq.toString().contains("13811112222"));

    when(cpService.get(eq("https://api.test/cgi-bin/externalcontact/get?external_userid=e1"), isNull()))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(84061).errorMsg("secret-ext-msg").build()));
    try {
      service.getContactDetail("e1", null);
      fail("Expected WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 84061);
      assertFalse(e.getMessage().contains("secret-ext-msg"));
    }
  }
}
