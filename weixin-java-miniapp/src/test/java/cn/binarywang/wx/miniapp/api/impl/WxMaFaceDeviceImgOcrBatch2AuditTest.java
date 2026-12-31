package cn.binarywang.wx.miniapp.api.impl;

import cn.binarywang.wx.miniapp.api.WxMaDeviceSubscribeService;
import cn.binarywang.wx.miniapp.api.WxMaFaceService;
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.device.*;
import cn.binarywang.wx.miniapp.bean.face.*;
import me.chanjar.weixin.common.bean.imgproc.WxImgProcAiCropResult;
import me.chanjar.weixin.common.bean.imgproc.WxImgProcQrCodeResult;
import me.chanjar.weixin.common.bean.imgproc.WxImgProcSuperResolutionResult;
import me.chanjar.weixin.common.bean.ocr.*;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.service.WxImgProcService;
import me.chanjar.weixin.common.service.WxOcrService;
import me.chanjar.weixin.common.util.http.HttpClientType;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.common.util.http.RequestHttp;
import org.testng.annotations.Test;

import java.io.File;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicReference;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

/**
 * 小程序人脸核身（#58~#59）、硬件设备（#60~#65）与图像/OCR（#66~#74）离线审计单测.
 */
public class WxMaFaceDeviceImgOcrBatch2AuditTest {

  @Test
  @SuppressWarnings("unchecked")
  public void shouldHandleFaceDeviceImgAndOcrApisSafely() throws Exception {
    AtomicReference<String> uriRef = new AtomicReference<>();
    AtomicReference<String> bodyRef = new AtomicReference<>();
    AtomicReference<String> respRef = new AtomicReference<>("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxMaService maService = mock(WxMaService.class);
    RequestHttp requestHttp = mock(RequestHttp.class);
    when(requestHttp.getRequestType()).thenReturn(HttpClientType.APACHE_HTTP);
    when(maService.getRequestHttp()).thenReturn(requestHttp);
    when(maService.post(anyString(), nullable(String.class))).thenAnswer(inv -> {
      String url = inv.getArgument(0);
      String postData = inv.getArgument(1);
      uriRef.set(url);
      bodyRef.set(postData);
      if ((postData != null && postData.contains("trigger_sanitize"))
        || (url != null && url.contains("trigger_sanitize"))) {
        throw new WxErrorException("接口错误 access_token=tok_face_secret&openid=secret_op");
      }
      return respRef.get();
    });
    when(maService.get(anyString(), nullable(String.class))).thenAnswer(inv -> {
      String url = inv.getArgument(0);
      String query = inv.getArgument(1);
      uriRef.set(url);
      bodyRef.set(query);
      if ((query != null && query.contains("trigger_sanitize"))
        || (url != null && url.contains("trigger_sanitize"))) {
        throw new WxErrorException("接口错误 access_token=tok_face_secret&openid=secret_op");
      }
      return respRef.get();
    });
    when(maService.execute(any(RequestExecutor.class), anyString(), any())).thenAnswer(inv -> {
      String uri = inv.getArgument(1);
      Object data = inv.getArgument(2);
      uriRef.set(uri);
      if (data instanceof File && ((File) data).getName().contains("trigger_sanitize")) {
        throw new WxErrorException("文件错误 access_token=tok_ocr_secret");
      }
      return respRef.get();
    });

    // #58~#59 人脸核身 + 身份证姓名/openid脱敏 + 异常脱敏
    WxMaFaceService faceService = new WxMaFaceServiceImpl(maService);
    WxMaFaceGetVerifyIdRequest.CertInfo certInfo = WxMaFaceGetVerifyIdRequest.CertInfo.builder()
      .certType("IDENTITY_CARD").certName("李核身").certNo("310101199001019999").build();
    WxMaFaceGetVerifyIdRequest getVerifyReq = WxMaFaceGetVerifyIdRequest.builder()
      .outSeqNo("SEQ001").openid("secret_face_openid").certInfo(certInfo).build();
    assertFalse(certInfo.toString().contains("李核身"));
    assertFalse(certInfo.toString().contains("310101199001019999"));
    assertFalse(getVerifyReq.toString().contains("secret_face_openid"));
    assertFalse(getVerifyReq.toString().contains("310101199001019999"));

    respRef.set("{\"errcode\":0,\"errmsg\":\"ok\",\"verify_id\":\"VID_001\",\"expires_in\":300}");
    WxMaFaceGetVerifyIdResponse verifyResp = faceService.getVerifyId(getVerifyReq);
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/cityservice/face/identify/getverifyid");
    assertEquals(verifyResp.getVerifyId(), "VID_001");

    WxMaFaceQueryVerifyInfoRequest queryVerifyReq = WxMaFaceQueryVerifyInfoRequest.builder()
      .verifyId("VID_001").outSeqNo("SEQ001").openid("secret_face_openid").certHash("secret_cert_hash_abc").build();
    assertFalse(queryVerifyReq.toString().contains("secret_face_openid"));
    assertFalse(queryVerifyReq.toString().contains("secret_cert_hash_abc"));
    respRef.set("{\"errcode\":0,\"errmsg\":\"ok\",\"verify_ret\":10000}");
    WxMaFaceQueryVerifyInfoResponse queryVerifyResp = faceService.queryVerifyInfo(queryVerifyReq);
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/cityservice/face/identify/queryverifyinfo");
    assertEquals(queryVerifyResp.getVerifyRet(), Integer.valueOf(10000));

    expectThrows(WxErrorException.class, () -> faceService.getVerifyId(null));
    expectThrows(WxErrorException.class, () -> faceService.queryVerifyInfo(null));
    WxErrorException faceErr = expectThrows(WxErrorException.class, () -> faceService.getVerifyId(
      WxMaFaceGetVerifyIdRequest.builder().openid("trigger_sanitize").build()));
    assertFalse(faceErr.getMessage().contains("tok_face_secret"));

    // #60~#65 硬件设备 + 设备号/openid/data脱敏
    WxMaDeviceSubscribeService deviceService = new WxMaDeviceSubscribeServiceImpl(maService);
    WxMaDeviceTicketRequest ticketReq = WxMaDeviceTicketRequest.builder().modelId("M1").sn("SN_SECRET_888").build();
    assertFalse(ticketReq.toString().contains("SN_SECRET_888"));
    respRef.set("{\"errcode\":0,\"sn_ticket\":\"TICKET_01\"}");
    assertEquals(deviceService.getSnTicket(ticketReq), "TICKET_01");
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/wxa/getsnticket");

    WxMaDeviceSubscribeMessageRequest msgReq = WxMaDeviceSubscribeMessageRequest.builder()
      .toOpenidList(Collections.singletonList("secret_dev_openid")).sn("SN_SECRET_888")
      .templateId("T1").data(Collections.singletonMap("thing1", "保密设备内容")).build();
    assertFalse(msgReq.toString().contains("secret_dev_openid"));
    assertFalse(msgReq.toString().contains("SN_SECRET_888"));
    assertFalse(msgReq.toString().contains("保密设备内容"));
    respRef.set("{\"errcode\":0}");
    deviceService.sendDeviceSubscribeMsg(msgReq);
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/cgi-bin/message/device/subscribe/send");

    respRef.set("{\"errcode\":0,\"group_id\":\"GRP_1\"}");
    assertEquals(deviceService.createIotGroupId(WxMaCreateIotGroupIdRequest.builder().modelId("M1").groupName("G1").build()), "GRP_1");
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/wxa/business/group/createid");

    respRef.set("{\"errcode\":0,\"group_name\":\"G1\",\"model_id\":\"M1\",\"device_list\":[{\"model_id\":\"M1\",\"sn\":\"SN1\"}]}");
    assertEquals(deviceService.getIotGroupInfo(WxMaGetIotGroupInfoRequest.builder().groupId("GRP_1").build()).getGroupName(), "G1");
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/wxa/business/group/getinfo");

    WxMaIotGroupDeviceRequest grpDevReq = WxMaIotGroupDeviceRequest.builder().groupId("GRP_1")
      .deviceList(Collections.singletonList(ticketReq)).build();
    assertEquals(deviceService.addIotGroupDevice(grpDevReq).size(), 1);
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/wxa/business/group/adddevice");
    assertEquals(deviceService.removeIotGroupDevice(grpDevReq).size(), 1);
    assertEquals(uriRef.get(), "https://api.weixin.qq.com/wxa/business/group/removedevice");

    expectThrows(WxErrorException.class, () -> deviceService.getSnTicket(null));
    expectThrows(WxErrorException.class, () -> deviceService.sendDeviceSubscribeMsg(null));
    expectThrows(WxErrorException.class, () -> deviceService.addIotGroupDevice(null));

    // #66~#68 图像处理
    WxImgProcService imgProc = new WxMaImgProcServiceImpl(maService);
    respRef.set("{\"errcode\":0,\"results\":[{\"crop_left\":0}]}");
    WxImgProcAiCropResult cropRes = imgProc.aiCrop("https://img.example/a b.png", "1.5,2:3");
    assertNotNull(cropRes);
    assertTrue(uriRef.get().contains("/cv/img/aicrop?img_url=https%3A%2F%2Fimg.example%2Fa+b.png&ratios=1.5%2C2%3A3"));

    respRef.set("{\"errcode\":0,\"code_results\":[{\"type_name\":\"QR_CODE\",\"data\":\"ok\"}]}");
    WxImgProcQrCodeResult qrRes = imgProc.qrCode("https://img.example/q.png");
    assertNotNull(qrRes);
    assertTrue(uriRef.get().contains("/cv/img/qrcode?img_url="));

    respRef.set("{\"errcode\":0,\"media_id\":\"MID_1\"}");
    WxImgProcSuperResolutionResult srRes = imgProc.superResolution("https://img.example/sr.png");
    assertEquals(srRes.getMediaId(), "MID_1");
    assertTrue(uriRef.get().contains("/cv/img/superresolution?img_url="));

    expectThrows(WxErrorException.class, () -> imgProc.qrCode(" "));
    expectThrows(WxErrorException.class, () -> imgProc.superResolution((File) null));
    expectThrows(WxErrorException.class, () -> imgProc.aiCrop((String) null));

    // #69~#74 OCR 识别（URL 与 File 路径 + 空参拒斥 + 异常脱敏）
    WxOcrService ocr = new WxMaOcrServiceImpl(maService);
    File dummyFile = new File("dummy.jpg");
    respRef.set("{\"errcode\":0,\"number\":\"62220000\"}");
    assertNotNull(ocr.bankCard("https://img.example/b.png"));
    assertTrue(uriRef.get().contains("/cv/ocr/bankcard?img_url="));
    assertNotNull(ocr.bankCard(dummyFile));
    assertTrue(uriRef.get().endsWith("/cv/ocr/bankcard"));

    respRef.set("{\"errcode\":0,\"enterprise_name\":\"示例公司\"}");
    assertNotNull(ocr.bizLicense("https://img.example/biz.png"));
    assertTrue(uriRef.get().contains("/cv/ocr/bizlicense?img_url="));
    assertNotNull(ocr.bizLicense(dummyFile));

    respRef.set("{\"errcode\":0,\"items\":[]}");
    assertNotNull(ocr.comm("https://img.example/c.png"));
    assertTrue(uriRef.get().contains("/cv/ocr/comm?img_url="));
    assertNotNull(ocr.comm(dummyFile));

    respRef.set("{\"errcode\":0,\"plate_num\":\"粤B12345\"}");
    assertNotNull(ocr.driving("https://img.example/d.png"));
    assertTrue(uriRef.get().contains("/cv/ocr/driving?img_url="));
    assertNotNull(ocr.driving(dummyFile));

    respRef.set("{\"errcode\":0,\"name\":\"张三\"}");
    assertNotNull(ocr.drivingLicense("https://img.example/dl.png"));
    assertTrue(uriRef.get().contains("/cv/ocr/drivinglicense?img_url="));
    assertNotNull(ocr.drivingLicense(dummyFile));

    respRef.set("{\"errcode\":0,\"type\":\"Front\",\"name\":\"张三\",\"id\":\"3101\"}");
    WxOcrIdCardResult idRes = ocr.idCard("https://img.example/id.png");
    assertEquals(idRes.getName(), "张三");
    assertTrue(uriRef.get().contains("/cv/ocr/idcard?img_url="));
    assertNotNull(ocr.idCard(dummyFile));

    expectThrows(WxErrorException.class, () -> ocr.idCard(" "));
    expectThrows(WxErrorException.class, () -> ocr.bankCard((File) null));
    WxErrorException ocrErr = expectThrows(WxErrorException.class, () -> ocr.idCard("https://img.example/trigger_sanitize.jpg"));
    assertFalse(ocrErr.getMessage().contains("secret_op"));
    WxErrorException ocrFileErr = expectThrows(WxErrorException.class, () -> ocr.idCard(new File("trigger_sanitize.jpg")));
    assertFalse(ocrFileErr.getMessage().contains("tok_ocr_secret"));

    // 日志敏感路由覆盖校验
    WxMaServiceHttpClientImpl sensitiveCheck = new WxMaServiceHttpClientImpl();
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/cityservice/face/identify/getverifyid"));
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/cityservice/face/identify/queryverifyinfo"));
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/cgi-bin/message/device/subscribe/send"));
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/wxa/getsnticket"));
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/wxa/business/group/getinfo"));
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/cv/ocr/idcard?img_url=abc"));
    assertTrue(sensitiveCheck.isSensitiveRequest("https://api.weixin.qq.com/cv/img/qrcode?img_url=abc"));
  }
}
