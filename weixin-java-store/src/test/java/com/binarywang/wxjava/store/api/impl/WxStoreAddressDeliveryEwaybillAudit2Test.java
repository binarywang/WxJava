package com.binarywang.wxjava.store.api.impl;

import com.binarywang.wxjava.store.api.WxStoreEwaybillService;
import com.binarywang.wxjava.store.bean.address.AddressDetail;
import com.binarywang.wxjava.store.bean.base.AddressInfo;
import com.binarywang.wxjava.store.bean.delivery.DeliveryCompanyResponse;
import com.binarywang.wxjava.store.bean.delivery.DeliveryInfo;
import com.binarywang.wxjava.store.bean.ewaybill.CreateOrderRequest;
import com.binarywang.wxjava.store.bean.ewaybill.OrderDetailResponse;
import com.binarywang.wxjava.store.bean.ewaybill.WaybillIdParam;
import com.binarywang.wxjava.store.bean.ewaybill.WaybillIdsParam;
import com.binarywang.wxjava.store.bean.freight.FreightTemplate;
import com.binarywang.wxjava.store.bean.order.OrderCompensationDeliveryParam;
import com.binarywang.wxjava.store.constant.WxStoreApiUrlConstants;
import com.binarywang.wxjava.store.util.JsonUtils;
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
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertThrows;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 微信小店地址、发货、电子面单与运费模板（Audit2 子域 3）回归测试.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
public class WxStoreAddressDeliveryEwaybillAudit2Test extends WxStoreJsonRequestTestSupport {

  @Test
  @SuppressWarnings("unchecked")
  public void testAddressDeliveryEwaybillAndFreightTemplate() throws Exception {
    AddressInfo addrInfo = new AddressInfo("广东省", "深圳市", "南山区");
    addrInfo.setUserName("李四联系人");
    addrInfo.setTelNumber("13700001111");
    addrInfo.setDetailInfo("科技园秘密路1号");
    AddressDetail detail = new AddressDetail();
    detail.setName("王五联系人");
    detail.setLandline("0755-88889999");
    detail.setAddressInfo(addrInfo);
    assertFalse(detail.toString().contains("王五联系人"));
    assertFalse(detail.toString().contains("0755-88889999"));
    assertFalse(detail.toString().contains("李四联系人"));
    assertFalse(detail.toString().contains("13700001111"));

    FreightTemplate ft = new FreightTemplate();
    ft.setName("模板1");
    ft.setAddressInfo(addrInfo);
    assertFalse(ft.toString().contains("李四联系人"));
    assertFalse(ft.toString().contains("科技园秘密路1号"));

    assertThrows(IllegalArgumentException.class, () -> service.getAddressService().listAddress(-1, 10));
    assertThrows(IllegalArgumentException.class, () -> service.getAddressService().getAddress(" "));
    assertThrows(IllegalArgumentException.class, () -> service.getAddressService().addAddress(null));
    assertThrows(IllegalArgumentException.class, () -> service.getFreightTemplateService().getTemplate(" "));
    assertThrows(IllegalArgumentException.class, () -> service.getFreightTemplateService().addTemplate(null));

    DeliveryInfo.CoursePath cp = new DeliveryInfo.CoursePath();
    cp.setType(0);
    cp.setWxaAppid("wx_course_app");
    cp.setWxaPath("pages/course/index");
    DeliveryInfo.CourseInfo courseInfo = new DeliveryInfo.CourseInfo();
    courseInfo.setStartTime(1700000000L);
    courseInfo.setEndTime(1700086400L);
    courseInfo.setCoursePath(cp);
    DeliveryInfo.SnInfo snInfo = new DeliveryInfo.SnInfo();
    snInfo.setSnCode("SN_SECRET_888");
    snInfo.setImei1("IMEI_SECRET_1");

    DeliveryInfo deliveryInfo = new DeliveryInfo();
    deliveryInfo.setWaybillId("SF_WAYBILL_SEC");
    deliveryInfo.setDeliveryId("SF");
    deliveryInfo.setDeliverType(1);
    deliveryInfo.setCourseInfo(courseInfo);
    deliveryInfo.setSnInfo(snInfo);
    assertFalse(deliveryInfo.toString().contains("SF_WAYBILL_SEC"));
    assertFalse(deliveryInfo.toString().contains("SN_SECRET_888"));
    assertFalse(deliveryInfo.toString().contains("IMEI_SECRET_1"));

    OrderCompensationDeliveryParam compParamLegacy =
      new OrderCompensationDeliveryParam("ORD_COMP_SEC", Collections.singletonList(deliveryInfo));
    compParamLegacy.setReason(1);
    assertFalse(compParamLegacy.toString().contains("ORD_COMP_SEC"));
    assertFalse(compParamLegacy.toString().contains("SF_WAYBILL_SEC"));
    assertTrue(JsonUtils.encode(compParamLegacy).contains("\"reason\":1"));
    assertTrue(JsonUtils.encode(compParamLegacy).contains("\"sn_code\":\"SN_SECRET_888\""));
    assertTrue(JsonUtils.encode(compParamLegacy).contains("\"wxa_appid\":\"wx_course_app\""));

    response = "{\"errcode\":0,\"company_list\":[]}";
    DeliveryCompanyResponse dc = service.getOrderService().listDeliveryCompany(Boolean.TRUE);
    assertTrue(dc.isSuccess());
    verifyPost("/channels/ec/order/deliverycompanylist/new/get", "{\"ewaybill_only\":true}");

    CreateOrderRequest ewReq = new CreateOrderRequest();
    ewReq.addParam("sender", "张三发件人_13800001111");
    assertFalse(ewReq.toString().contains("张三发件人"));
    OrderDetailResponse ewRes = new OrderDetailResponse();
    ewRes.addExtra("waybill_id", "EW_WB_SECRET");
    assertFalse(ewRes.toString().contains("EW_WB_SECRET"));
    assertFalse(new WaybillIdParam("WB_SEC_1").toString().contains("WB_SEC_1"));
    assertFalse(new WaybillIdsParam(Collections.singletonList("WB_SEC_2")).toString().contains("WB_SEC_2"));

    WxStoreEwaybillService ewService = service.getEwaybillService();
    assertThrows(IllegalArgumentException.class, () -> ewService.deleteTemplate(" "));
    assertThrows(IllegalArgumentException.class, () -> ewService.getOrder(null));
    assertThrows(IllegalArgumentException.class, () -> ewService.getPrintContent("1", ""));

    BaseWxStoreServiceImpl<?, ?> mockSvc = mock(BaseWxStoreServiceImpl.class);
    when(mockSvc.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(mockSvc.executeWithoutLog(any(RequestExecutor.class),
      eq(WxStoreApiUrlConstants.Ewaybill.GET_ORDER_URL), any(String.class)))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(40001).errorMsg("secret_ew_tok").build()));
    WxStoreEwaybillServiceImpl ewImpl = new WxStoreEwaybillServiceImpl(mockSvc);
    try {
      ewImpl.getOrder("EW_1");
      fail("预期抛出脱敏异常");
    } catch (WxErrorException ex) {
      assertFalse(ex.getMessage().contains("secret_ew_tok"));
    }
  }
}
