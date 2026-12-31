package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.api.WxStoreAfterSaleService;
import com.binarywang.wxjava.store.bean.after.AfterSaleCreateResponse;
import com.binarywang.wxjava.store.bean.after.AfterSaleGenAfterSaleOrderParam;
import com.binarywang.wxjava.store.bean.after.AfterSaleHandleFastExchangeReceiptParam;
import com.binarywang.wxjava.store.bean.after.AfterSaleInfo;
import com.binarywang.wxjava.store.bean.after.AfterSaleInfoResponse;
import com.binarywang.wxjava.store.bean.after.AfterSaleMediaFile;
import com.binarywang.wxjava.store.bean.after.AfterSaleMerchantUpdateParam;
import com.binarywang.wxjava.store.bean.after.AfterSaleRefundPriceDiffParam;
import com.binarywang.wxjava.store.bean.after.AfterSaleRejectExchangeReshipParam;
import com.binarywang.wxjava.store.bean.after.AfterSaleRejectParam;
import com.binarywang.wxjava.store.bean.after.AfterSaleVirtualTelNumResponse;
import com.binarywang.wxjava.store.bean.after.GuaranteeOrderInfoResponse;
import com.binarywang.wxjava.store.bean.after.GuaranteeProofRequest;
import com.binarywang.wxjava.store.bean.after.GuaranteeRefuseRequest;
import com.binarywang.wxjava.store.bean.after.SyncWorkOrderParam;
import com.binarywang.wxjava.store.bean.complaint.ComplaintHistory;
import com.binarywang.wxjava.store.bean.complaint.ComplaintOrderResponse;
import com.binarywang.wxjava.store.bean.complaint.ComplaintParam;
import com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants;
import com.binarywang.wxjava.store.util.JsonUtils;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Collections;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.HttpClientType;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertThrows;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 微信小店售后、纠纷与保障单（Audit2 子域 2）回归测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxStoreAfterSaleAudit2Test extends WxStoreJsonRequestTestSupport {

  @Test
  @SuppressWarnings("unchecked")
  public void testAfterSaleFiveNewApisMediaFilesAndDesensitization() throws Exception {
    WxStoreAfterSaleService afterSaleService = service.getAfterSaleService();

    response = "{\"errcode\":0,\"errmsg\":\"ok\",\"virtual_tel_number\":\"95013123456\",\"virtual_tel_expire_time\":1780000000}";
    AfterSaleVirtualTelNumResponse vRes = afterSaleService.applyVirtualTelNum("12345");
    verifyPost("/channels/ec/aftersale/applyvirtualtelnum", "{\"after_sale_order_id\":12345}");
    assertEquals(vRes.getVirtualTelNumber(), "95013123456");
    assertFalse(vRes.toString().contains("95013123456"));
    assertThrows(IllegalArgumentException.class, () -> afterSaleService.applyVirtualTelNum(" "));

    response = "{\"errcode\":0,\"errmsg\":\"ok\",\"aftersale_id\":\"2082648273412\"}";
    AfterSaleGenAfterSaleOrderParam.VoucherTimeItem timeItem = new AfterSaleGenAfterSaleOrderParam.VoucherTimeItem();
    timeItem.setSerialId("SER_SECRET_1");
    timeItem.setAmount(800);
    AfterSaleGenAfterSaleOrderParam.VoucherItem voucherItem = new AfterSaleGenAfterSaleOrderParam.VoucherItem();
    voucherItem.setVoucherCode("VOUCHER_SECRET_CODE");
    voucherItem.setTimesList(Collections.singletonList(timeItem));
    AfterSaleGenAfterSaleOrderParam genParam = new AfterSaleGenAfterSaleOrderParam();
    genParam.setRequestId("req-1");
    genParam.setOrderId("ORD_SECRET_100");
    genParam.setProductId("11");
    genParam.setSkuId("22");
    genParam.setCount(1);
    genParam.setReason("10000014");
    genParam.setType("REFUND");
    genParam.setAddressId("ADDR_SECRET_1");
    genParam.setVoucherList(Collections.singletonList(voucherItem));
    assertFalse(genParam.toString().contains("ORD_SECRET_100"));
    assertFalse(genParam.toString().contains("ADDR_SECRET_1"));
    assertFalse(genParam.toString().contains("VOUCHER_SECRET_CODE"));
    AfterSaleCreateResponse createRes = afterSaleService.genAfterSaleOrder(genParam);
    assertEquals(createRes.getAfterSaleOrderId(), "2082648273412");
    roundTrip(genParam);

    response = "{\"errcode\":0,\"errmsg\":\"ok\"}";
    AfterSaleMediaFile videoFile = new AfterSaleMediaFile(2, null,
      new AfterSaleMediaFile.MediaContent("https://173.wxapp.tc.qq.com/v?dis_k=SECRET_K"), 15);
    AfterSaleHandleFastExchangeReceiptParam fastParam = new AfterSaleHandleFastExchangeReceiptParam();
    fastParam.setAfterSaleOrderId("AS_100");
    fastParam.setAct(2);
    fastParam.setRejectReasonType(46);
    fastParam.setMediaFiles(Collections.singletonList(videoFile));
    assertFalse(fastParam.toString().contains("SECRET_K"));
    assertTrue(afterSaleService.handleFastExchangeReceipt(fastParam).isSuccess());
    verifyPost("/channels/ec/aftersale/handlefastexchangereceipt", JsonUtils.encode(fastParam));
    roundTrip(videoFile);

    response = "{\"errcode\":0,\"errmsg\":\"ok\",\"aftersale_id\":\"998877\"}";
    AfterSaleRefundPriceDiffParam diffParam = new AfterSaleRefundPriceDiffParam();
    diffParam.setRequestId("req-diff-1");
    diffParam.setOrderId("ORD_SECRET_DIFF");
    diffParam.setProductId("11");
    diffParam.setSkuId("22");
    diffParam.setAmount(500);
    diffParam.setReason("10001336");
    assertFalse(diffParam.toString().contains("ORD_SECRET_DIFF"));
    assertEquals(afterSaleService.refundPriceDiff(diffParam).getAfterSaleOrderId(), "998877");

    response = "{\"errcode\":0,\"errmsg\":\"ok\"}";
    SyncWorkOrderParam.WorkOrderItem woItem = new SyncWorkOrderParam.WorkOrderItem();
    woItem.setStatus(3);
    woItem.setDesc("处理完成");
    woItem.setUpdateTime(1700000000L);
    woItem.setResultType(1);
    woItem.setRefundAmount(500);
    SyncWorkOrderParam.WorkOrderInfo woInfo = new SyncWorkOrderParam.WorkOrderInfo();
    woInfo.setVersion(1);
    woInfo.setWorkOrderId("WO-1");
    woInfo.setItems(Collections.singletonList(woItem));
    SyncWorkOrderParam syncParam = new SyncWorkOrderParam();
    syncParam.setComplaintId("COMP-1");
    syncParam.setWorkOrderInfo(woInfo);
    assertTrue(afterSaleService.syncWorkOrder(syncParam).isSuccess());
    verifyPost("/channels/ec/aftersale/syncworkorder", JsonUtils.encode(syncParam));

    response = "{\"errcode\":0,\"order_id\":\"ORD_COMP_SECRET\",\"after_sale_order_id\":\"AS1\","
      + "\"virtual_tel_num_info\":{\"virtual_tel_number\":\"95013999888\",\"virtual_tel_expire_time\":1780000000},"
      + "\"history\":[{\"item_type\":7,\"time\":1700000000,\"phone_number\":\"13911112222\",\"content\":\"举证内容敏感\","
      + "\"media_infos\":[{\"type\":1,\"picture\":{\"ticket_url\":\"https://cos.example.com/pic?ticket=SECRET_TKT\"}}]}]}";
    ComplaintOrderResponse compRes = afterSaleService.getComplaint("COMP-1");
    assertEquals(compRes.getVirtualTelNumInfo().getVirtualTelNumber(), "95013999888");
    ComplaintHistory hist = compRes.getHistory().get(0);
    assertEquals(hist.getMediaInfos().get(0).getPicture().getTicketUrl(),
      "https://cos.example.com/pic?ticket=SECRET_TKT");
    assertFalse(compRes.toString().contains("ORD_COMP_SECRET"));
    assertFalse(compRes.toString().contains("95013999888"));
    assertFalse(compRes.toString().contains("13911112222"));
    assertFalse(compRes.toString().contains("举证内容敏感"));
    assertFalse(compRes.toString().contains("SECRET_TKT"));
    roundTrip(compRes);

    response = "{\"errcode\":0,\"after_sale_order\":{\"after_sale_order_id\":\"AS1\",\"order_id\":\"ORD_AS_SEC\","
      + "\"openid\":\"OPENID_SEC\",\"unionid\":\"UNION_SEC\","
      + "\"present_giver_openid\":\"GIVER_OPENID_SEC\",\"present_giver_unionid\":\"GIVER_UNION_SEC\","
      + "\"sub_type\":\"REFUND_PRICE_DIFF\",\"complete_time\":1780000001,\"need_offline_refund\":false,"
      + "\"compensation_liability_amount\":100,"
      + "\"details\":{\"tel_number\":\"13812345678\",\"desc\":\"退款描述秘密\"},"
      + "\"return_info\":{\"waybill_id\":\"WB_RET_SEC\"},"
      + "\"exchange_delivery_info\":{\"waybill_id\":\"WB_EXC_SEC\"}}}";
    AfterSaleInfoResponse asRes = afterSaleService.get("AS1");
    AfterSaleInfo asInfo = asRes.getInfo();
    assertEquals(asInfo.getPresentGiverOpenid(), "GIVER_OPENID_SEC");
    assertEquals(asInfo.getSubType(), "REFUND_PRICE_DIFF");
    assertEquals(asInfo.getCompensationLiabilityAmount(), Long.valueOf(100L));
    assertFalse(asInfo.toString().contains("ORD_AS_SEC"));
    assertFalse(asInfo.toString().contains("OPENID_SEC"));
    assertFalse(asInfo.toString().contains("UNION_SEC"));
    assertFalse(asInfo.toString().contains("GIVER_OPENID_SEC"));
    assertFalse(asInfo.toString().contains("13812345678"));
    assertFalse(asInfo.toString().contains("WB_RET_SEC"));
    assertFalse(asInfo.toString().contains("WB_EXC_SEC"));

    GuaranteeOrderInfoResponse.GuaranteeOrder gOrder = new GuaranteeOrderInfoResponse.GuaranteeOrder();
    gOrder.setGuaranteeOrderId("G1");
    gOrder.setOrderId("ORD_G_SEC");
    gOrder.setOpenid("OPEN_G_SEC");
    gOrder.setUnionid("UNION_G_SEC");
    gOrder.setPayAmount(9900L);
    assertFalse(gOrder.toString().contains("ORD_G_SEC"));
    assertFalse(gOrder.toString().contains("OPEN_G_SEC"));
    assertFalse(gOrder.toString().contains("UNION_G_SEC"));

    AfterSaleMerchantUpdateParam mu = new AfterSaleMerchantUpdateParam("AS1", 3, 1, 3, 100, "desc_sec", null);
    mu.setNewSkuId(88L);
    mu.setProductCnt(1);
    mu.setReason("10001");
    mu.setMediaFiles(Collections.singletonList(videoFile));
    assertFalse(mu.toString().contains("SECRET_K"));
    assertFalse(mu.toString().contains("desc_sec"));

    AfterSaleRejectParam rejectParam = new AfterSaleRejectParam("AS1", "r", 1, Collections.singletonList("m1"));
    rejectParam.setMediaFiles(Collections.singletonList(videoFile));
    assertFalse(rejectParam.toString().contains("SECRET_K"));
    assertTrue(afterSaleService.reject(rejectParam).isSuccess());
    AfterSaleRejectExchangeReshipParam reshipReject = new AfterSaleRejectExchangeReshipParam("AS1", "r", 1, null);
    reshipReject.setMediaFiles(Collections.singletonList(videoFile));
    assertFalse(reshipReject.toString().contains("SECRET_K"));
    ComplaintParam cp = new ComplaintParam("C1", "comp_sec", Collections.singletonList("m1"));
    cp.setMediaFiles(Collections.singletonList(videoFile));
    assertFalse(cp.toString().contains("comp_sec"));
    assertFalse(cp.toString().contains("SECRET_K"));
    assertTrue(afterSaleService.addComplaintMaterial(cp).isSuccess());
    assertTrue(afterSaleService.addComplaintEvidence(cp).isSuccess());
    GuaranteeProofRequest gp = new GuaranteeProofRequest("G1", "gp_sec", null);
    gp.setMediaFiles(Collections.singletonList(videoFile));
    assertFalse(gp.toString().contains("gp_sec"));
    GuaranteeRefuseRequest gr = new GuaranteeRefuseRequest("G1", "gr_sec", null);
    gr.setMediaFiles(Collections.singletonList(videoFile));
    assertFalse(gr.toString().contains("gr_sec"));

    BaseWxStoreServiceImpl<?, ?> mockSvc = mock(BaseWxStoreServiceImpl.class);
    when(mockSvc.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(mockSvc.postSensitive(any(String.class), any(String.class), any(Class.class))).thenCallRealMethod();
    when(mockSvc.executeWithoutLog(any(RequestExecutor.class),
      eq(WxStoreApiUrlConstants.AfterSale.AFTER_SALE_APPLY_VIRTUAL_TEL_NUM_URL), any(String.class)))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(40001).errorMsg("access_token=TOK_SEC_AS").build()));
    WxStoreAfterSaleServiceImpl mockAsImpl = new WxStoreAfterSaleServiceImpl(mockSvc);
    try {
      mockAsImpl.applyVirtualTelNum("12345");
      fail("预期抛出脱敏异常");
    } catch (WxErrorException ex) {
      assertFalse(ex.getMessage().contains("TOK_SEC_AS"));
    }
  }

  @SuppressWarnings("unchecked")
  private static <T extends Serializable> T roundTrip(T obj) throws Exception {
    ByteArrayOutputStream bos = new ByteArrayOutputStream();
    try (ObjectOutputStream oos = new ObjectOutputStream(bos)) {
      oos.writeObject(obj);
    }
    try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bos.toByteArray()))) {
      return (T) ois.readObject();
    }
  }
}
