package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.external.contact.ExternalContact;
import me.chanjar.weixin.cp.bean.kf.WxCpKfAccountLinkResp;
import me.chanjar.weixin.cp.bean.kf.WxCpKfAccountListResp;
import me.chanjar.weixin.cp.bean.kf.WxCpKfCustomerBatchGetResp;
import me.chanjar.weixin.cp.bean.kf.WxCpKfGetCorpStatisticRequest;
import me.chanjar.weixin.cp.bean.kf.WxCpKfGetServicerStatisticRequest;
import me.chanjar.weixin.cp.bean.kf.WxCpKfMsgListResp;
import me.chanjar.weixin.cp.bean.kf.WxCpKfMsgSendRequest;
import me.chanjar.weixin.cp.bean.kf.WxCpKfServiceStateResp;
import me.chanjar.weixin.cp.bean.kf.WxCpKfServiceUpgradeConfigResp;
import me.chanjar.weixin.cp.bean.kf.WxCpKfServicerListResp;
import me.chanjar.weixin.cp.bean.kf.WxCpKfServicerOpResp;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.Serializable;
import java.util.Collections;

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
 * 第二批企业微信路径审计子域3（微信客服全系接口）离线单元测试.
 */
public class WxCpAuditBatch2Subdomain3Test {
  private WxCpService cpService;
  private WxCpKfServiceImpl kfService;

  @BeforeMethod
  public void setUp() {
    cpService = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cpService.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(invocation -> "https://api.test" + invocation.getArgument(0));
    kfService = new WxCpKfServiceImpl(cpService);
  }

  @Test
  public void testListServicerEncodingAndDepartmentId() throws Exception {
    when(cpService.get(anyString(), isNull())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"servicer_list\":[{\"userid\":\"secret_srv\",\"status\":0},{\"department_id\":3}]}");

    WxCpKfServicerListResp resp = kfService.listServicer("kf+1/a");
    verify(cpService).get(eq("https://api.test/cgi-bin/kf/servicer/list?open_kfid=kf%2B1%2Fa"), isNull());
    assertNotNull(resp.getServicerList());
    assertEquals(resp.getServicerList().size(), 2);
    assertEquals(resp.getServicerList().get(1).getDepartmentId(), Integer.valueOf(3));
    assertTrue(resp.getServicerList().get(0) instanceof Serializable);
    assertFalse(resp.toString().contains("secret_srv"));
    assertFalse(resp.getServicerList().get(0).toString().contains("secret_srv"));
  }

  @Test
  public void testCustomerBatchGetWithEnterSessionContext() throws Exception {
    when(cpService.post(anyString(), anyString())).thenReturn(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"customer_list\":[{\"external_userid\":\"secret_ext_1\","
        + "\"nickname\":\"secret_nick\",\"enter_session_context\":{\"scene\":\"123\",\"scene_param\":\"secret_param\","
        + "\"wechat_channels\":{\"nickname\":\"secret_channel\",\"scene\":1}}}]}");

    WxCpKfCustomerBatchGetResp resp = kfService.customerBatchGet(Collections.singletonList("ext_1"), 1);
    ArgumentCaptor<String> bodyCaptor = ArgumentCaptor.forClass(String.class);
    verify(cpService).post(eq("https://api.test/cgi-bin/kf/customer/batchget"), bodyCaptor.capture());
    JsonObject body = GsonParser.parse(bodyCaptor.getValue());
    assertEquals(body.get("need_enter_session_context").getAsInt(), 1);
    assertEquals(body.getAsJsonArray("external_userid_list").get(0).getAsString(), "ext_1");

    assertNotNull(resp.getCustomerList());
    ExternalContact ec = resp.getCustomerList().get(0);
    assertNotNull(ec.getEnterSessionContext());
    assertEquals(ec.getEnterSessionContext().getScene(), "123");
    assertEquals(ec.getEnterSessionContext().getSceneParam(), "secret_param");
    assertNotNull(ec.getEnterSessionContext().getWechatChannels());
    assertEquals(ec.getEnterSessionContext().getWechatChannels().getScene(), Integer.valueOf(1));
    assertTrue(ec.getEnterSessionContext() instanceof Serializable);
    assertTrue(ec.getEnterSessionContext().getWechatChannels() instanceof Serializable);
    assertFalse(ec.toString().contains("secret_ext_1"));
    assertFalse(ec.getEnterSessionContext().toString().contains("secret_param"));
    assertFalse(ec.getEnterSessionContext().getWechatChannels().toString().contains("secret_channel"));
    assertFalse(resp.toString().contains("secret_ext_1"));
  }

  @Test
  public void testKfValidationAndExceptionSanitization() throws Exception {
    try {
      kfService.addAccount(null);
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }
    try {
      kfService.listAccount(0, 101);
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }
    try {
      kfService.syncMsg(null, null, 1001, 0, "kf_1");
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }
    try {
      kfService.customerBatchGet(Collections.emptyList(), 1);
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException ignored) {
    }

    when(cpService.post(anyString(), anyString()))
      .thenThrow(new WxErrorException(new WxError(40001, "leak_kfid_secret_msg")));
    try {
      kfService.getServiceState("kf_1", "ext_1");
      fail("Expected WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40001);
      assertFalse(e.getMessage().contains("leak_kfid_secret_msg"));
    }
  }

  @Test
  public void testKfBeansSerializableAndDesensitizedToString() {
    WxCpKfAccountListResp accResp = WxCpKfAccountListResp.fromJson(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"account_list\":[{\"open_kfid\":\"kf_1\",\"name\":\"客服\",\"avatar\":\"https://secret.avatar/img\",\"manage_privilege\":true}]}");
    assertTrue(accResp.getAccountList().get(0) instanceof Serializable);
    assertEquals(accResp.getAccountList().get(0).getHasManagePrivilege(), Boolean.TRUE);
    assertFalse(accResp.toString().contains("https://secret.avatar"));
    assertFalse(accResp.getAccountList().get(0).toString().contains("https://secret.avatar"));

    WxCpKfAccountLinkResp linkResp = new WxCpKfAccountLinkResp();
    linkResp.setUrl("https://work.weixin.qq.com/kf/secret?enc_scene=123");
    assertFalse(linkResp.toString().contains("enc_scene=123"));

    WxCpKfServicerOpResp opResp = new WxCpKfServicerOpResp();
    WxCpKfServicerOpResp.WxCpKfServicerResp opItem = new WxCpKfServicerOpResp.WxCpKfServicerResp();
    opItem.setUserId("secret_op_uid");
    opResp.setResultList(Collections.singletonList(opItem));
    assertFalse(opResp.toString().contains("secret_op_uid"));
    assertFalse(opItem.toString().contains("secret_op_uid"));

    WxCpKfServiceStateResp stateResp = new WxCpKfServiceStateResp();
    stateResp.setServicerUserId("secret_state_srv");
    assertFalse(stateResp.toString().contains("secret_state_srv"));

    WxCpKfServiceUpgradeConfigResp cfgResp = new WxCpKfServiceUpgradeConfigResp();
    WxCpKfServiceUpgradeConfigResp.MemberRange mr = new WxCpKfServiceUpgradeConfigResp.MemberRange();
    mr.setUseridList(Collections.singletonList("secret_mr_uid"));
    cfgResp.setMemberRange(mr);
    cfgResp.setGroupchatRange(new WxCpKfServiceUpgradeConfigResp.GroupchatRange());
    assertTrue(mr instanceof Serializable);
    assertTrue(cfgResp.getGroupchatRange() instanceof Serializable);
    assertFalse(cfgResp.toString().contains("secret_mr_uid"));
    assertFalse(mr.toString().contains("secret_mr_uid"));

    WxCpKfMsgListResp msgListResp = new WxCpKfMsgListResp();
    WxCpKfMsgListResp.WxCpKfMsgItem msgItem = new WxCpKfMsgListResp.WxCpKfMsgItem();
    msgItem.setExternalUserId("secret_msg_ext");
    msgItem.setServicerUserId("secret_msg_srv");
    msgListResp.setMsgList(Collections.singletonList(msgItem));
    assertTrue(msgItem instanceof Serializable);
    assertFalse(msgListResp.toString().contains("secret_msg_ext"));
    assertFalse(msgItem.toString().contains("secret_msg_srv"));

    WxCpKfMsgSendRequest sendReq = new WxCpKfMsgSendRequest();
    sendReq.setCode("secret_welcome_code");
    sendReq.setToUser("secret_to_user");
    assertTrue(sendReq instanceof Serializable);
    assertFalse(sendReq.toString().contains("secret_welcome_code"));
    assertFalse(sendReq.toString().contains("secret_to_user"));

    WxCpKfGetCorpStatisticRequest corpReq = new WxCpKfGetCorpStatisticRequest();
    assertTrue(corpReq instanceof Serializable);

    WxCpKfGetServicerStatisticRequest srvReq = new WxCpKfGetServicerStatisticRequest();
    srvReq.setServicerUserid("secret_stat_srv");
    assertTrue(srvReq instanceof Serializable);
    assertFalse(srvReq.toString().contains("secret_stat_srv"));
  }
}
