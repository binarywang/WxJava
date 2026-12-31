package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.bean.kf.MchTicket;
import com.binarywang.wxjava.store.bean.kf.WxStoreKfSendMsgParam;
import com.binarywang.wxjava.store.bean.qic.InspectCodeResponse;
import com.binarywang.wxjava.store.bean.qic.RegisterLogisticsRequest;
import com.binarywang.wxjava.store.bean.qic.SubmitInspectRequest;
import com.binarywang.wxjava.store.bean.shop.ShopInfo;
import com.binarywang.wxjava.store.bean.vip.UserInfo;
import com.binarywang.wxjava.store.bean.vip.VipInfo;
import com.binarywang.wxjava.store.bean.vip.VipInfoResponse;
import com.binarywang.wxjava.store.bean.vip.VipListParam;
import com.binarywang.wxjava.store.bean.vip.VipListResponse;
import com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import me.chanjar.weixin.common.bean.CommonUploadParam;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.HttpClientType;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertThrows;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 微信小店客服、质检、店铺信息与会员（Audit3 子域 3）回归测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxStoreKfQicShopVipAudit3Test extends WxStoreJsonRequestTestSupport {

  @Test
  @SuppressWarnings("unchecked")
  public void testKfUploadWithoutLogSendMsgAndTicketDesensitization() throws Exception {
    WxStoreKfSendMsgParam.Text txt = new WxStoreKfSendMsgParam.Text();
    txt.setContent("客服私密消息");
    WxStoreKfSendMsgParam.OrderShareMessage orderShare = new WxStoreKfSendMsgParam.OrderShareMessage();
    orderShare.setOrderId("ORD_KF_SEC");
    WxStoreKfSendMsgParam sendParam = new WxStoreKfSendMsgParam();
    sendParam.setOpenId("OPENID_KF_SEC");
    sendParam.setMsgType("text");
    sendParam.setText(txt);
    sendParam.setOrderShare(orderShare);
    assertFalse(sendParam.toString().contains("OPENID_KF_SEC"));
    assertFalse(sendParam.toString().contains("客服私密消息"));
    assertFalse(sendParam.toString().contains("ORD_KF_SEC"));

    MchTicket ticket = new MchTicket();
    ticket.setOrderId("ORD_TKT_SEC");
    ticket.setDescription("工单隐私内容");
    assertFalse(ticket.toString().contains("ORD_TKT_SEC"));
    assertFalse(ticket.toString().contains("工单隐私内容"));

    BaseWxStoreServiceImpl<?, ?> mockSvc = mock(BaseWxStoreServiceImpl.class);
    when(mockSvc.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(mockSvc.executeWithoutLog(any(RequestExecutor.class), eq(WxStoreApiUrlConstants.Kf.COS_UPLOAD_URL),
      any(CommonUploadParam.class))).thenReturn("{\"errcode\":0,\"cos_url\":\"https://cos.example.com/kf.png\"}");
    WxStoreKfServiceImpl kfImpl = new WxStoreKfServiceImpl(mockSvc);
    String url = kfImpl.uploadMedia("OPENID_KF", "image", "kf.png", "abc".getBytes(StandardCharsets.UTF_8));
    assertEquals(url, "https://cos.example.com/kf.png");
    verify(mockSvc).executeWithoutLog(any(RequestExecutor.class), eq(WxStoreApiUrlConstants.Kf.COS_UPLOAD_URL),
      any(CommonUploadParam.class));

    assertThrows(IllegalArgumentException.class, () -> kfImpl.uploadMedia(" ", "image", new byte[]{1}));
    assertThrows(IllegalArgumentException.class, () -> kfImpl.uploadMedia("oid", "image", new byte[0]));
    assertThrows(IllegalArgumentException.class, () -> kfImpl.sendMessage(new WxStoreKfSendMsgParam()));
    assertThrows(IllegalArgumentException.class, () -> kfImpl.getMchTicketDetail(" "));
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testQicQueryEncodingShopInfoAndVipExtensions() throws Exception {
    BaseWxStoreServiceImpl<?, ?> mockSvc = mock(BaseWxStoreServiceImpl.class);
    when(mockSvc.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(mockSvc.executeWithoutLog(any(RequestExecutor.class), eq(WxStoreApiUrlConstants.Qic.GET_SUBMIT_CONFIG_URL),
      any(String.class))).thenReturn("{\"errcode\":0}");
    WxStoreQicServiceImpl qicImpl = new WxStoreQicServiceImpl(mockSvc);
    assertTrue(qicImpl.getSubmitConfig("ORD&1=2").isSuccess());
    ArgumentCaptor<String> queryCaptor = ArgumentCaptor.forClass(String.class);
    verify(mockSvc).executeWithoutLog(any(RequestExecutor.class),
      eq(WxStoreApiUrlConstants.Qic.GET_SUBMIT_CONFIG_URL), queryCaptor.capture());
    assertEquals(queryCaptor.getValue(), "order_id=ORD%261%3D2");

    when(mockSvc.executeWithoutLog(any(RequestExecutor.class), eq(WxStoreApiUrlConstants.Qic.GET_SUBMIT_CONFIG_URL),
      eq("order_id=TOK_TEST"))).thenThrow(
      new WxErrorException(WxError.builder().errorCode(40001).errorMsg("order_id=SECRET_QIC_TOK").build()));
    try {
      qicImpl.getSubmitConfig("TOK_TEST");
      fail("预期抛出脱敏异常");
    } catch (WxErrorException ex) {
      assertFalse(ex.getMessage().contains("SECRET_QIC_TOK"));
    }

    SubmitInspectRequest sir = new SubmitInspectRequest();
    sir.setOrderId("ORD_QIC_SEC");
    SubmitInspectRequest.InspectInfo ii = new SubmitInspectRequest.InspectInfo();
    ii.setWarehouseAddr("秘密质检仓地址");
    sir.setInspectInfo(ii);
    assertFalse(sir.toString().contains("ORD_QIC_SEC"));
    assertFalse(sir.toString().contains("秘密质检仓地址"));

    RegisterLogisticsRequest rlr = new RegisterLogisticsRequest();
    rlr.setOrderIdList(Collections.singletonList("ORD_REG_SEC"));
    RegisterLogisticsRequest.LogisticsInfo li = new RegisterLogisticsRequest.LogisticsInfo();
    li.setWaybillId("WB_QIC_SEC");
    rlr.setLogisticsInfo(li);
    assertFalse(rlr.toString().contains("ORD_REG_SEC"));
    assertFalse(rlr.toString().contains("WB_QIC_SEC"));

    InspectCodeResponse icr = new InspectCodeResponse();
    InspectCodeResponse.DataPayload dp = new InspectCodeResponse.DataPayload();
    dp.setOrderId("ORD_IC_SEC");
    dp.setPrintInfo("PRINT_RAW_SEC");
    dp.setInspectCode("CODE_IC_SEC");
    icr.setData(dp);
    assertFalse(icr.toString().contains("ORD_IC_SEC"));
    assertFalse(icr.toString().contains("PRINT_RAW_SEC"));
    assertFalse(icr.toString().contains("CODE_IC_SEC"));

    ShopInfo shopInfo = new ShopInfo();
    shopInfo.setNickname("测试小店");
    shopInfo.setUsername("gh_secret_raw_id");
    assertFalse(shopInfo.toString().contains("gh_secret_raw_id"));

    // VIP 游标分页与脱敏
    response = "{\"errcode\":0,\"info\":{\"openid\":\"VIP_OPENID_SEC\",\"unionid\":\"VIP_UNION_SEC\","
      + "\"user_info\":{\"phone_number\":\"13988887777\"}}}";
    VipInfoResponse vipInfoRes = service.getVipService().getVipInfo("VIP_OPENID_SEC", true);
    VipInfo vipInfo = vipInfoRes.getVipInfo();
    assertEquals(vipInfo.getUnionId(), "VIP_UNION_SEC");
    assertFalse(vipInfoRes.toString().contains("VIP_OPENID_SEC"));
    assertFalse(vipInfoRes.toString().contains("VIP_UNION_SEC"));
    assertFalse(vipInfoRes.toString().contains("13988887777"));

    UserInfo u = new UserInfo();
    u.setPhoneNumber("13800009999");
    assertFalse(u.toString().contains("13800009999"));

    VipListParam legacyVipListParam = new VipListParam(false, 1, 20);
    assertEquals(legacyVipListParam.getPageSize(), Integer.valueOf(20));
    VipListParam cursorParam = new VipListParam(false, null, 50, 100L, true);
    response = "{\"errcode\":0,\"list\":[],\"total_num\":0,\"last_id\":200,\"continue_flag\":1}";
    VipListResponse listRes = service.getVipService().getVipList(cursorParam);
    verifyPost("/channels/ec/vip/user/list/get",
      "{\"need_phone_number\":false,\"page_size\":50,\"last_id\":100,\"no_need_total_num\":true}");
    assertEquals(listRes.getLastId(), Long.valueOf(200L));
    assertEquals(listRes.getContinueFlag(), Integer.valueOf(1));

    assertThrows(IllegalArgumentException.class, () -> service.getVipService().getVipInfo(" ", true));
    assertThrows(IllegalArgumentException.class, () -> service.getVipService().getVipScore(null));
    assertThrows(IllegalArgumentException.class, () -> service.getVipService().updateVipGrade("oid", null));
  }
}
