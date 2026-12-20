package com.github.binarywang.wxpay.service.impl;

import com.github.binarywang.wxpay.bean.complaint.*;
import com.github.binarywang.wxpay.bean.media.ImageUploadResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.github.binarywang.wxpay.testbase.ApiTestModule;
import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.testng.annotations.Guice;
import org.testng.annotations.Test;

import javax.crypto.BadPaddingException;
import java.io.File;
import java.io.IOException;

/**
 * <pre>
 *  消费者投诉2.0 测试类
 * </pre>
 *
 * @author <a href="https://gitee.com/jeequan/jeepay">jmdhappy</a>
 */
@Test
@Slf4j
@Guice(modules = ApiTestModule.class)
public class ComplaintServiceImplTest {
  @Inject
  private WxPayService payService;

  private static final String complaintId = "200231020220320120496109901";

  /**
   * 查询投诉单列表API
   *
   * @throws WxPayException
   */
  @Test
  public void testQueryComplaints() throws WxPayException, BadPaddingException {
    ComplaintRequest request = ComplaintRequest
      .newBuilder()
      .offset(0)
      .limit(10)
      .beginDate("2022-03-01")
      .endDate("2022-03-20")
      .complaintedMchid(this.payService.getConfig().getMchId())
      .build();
    log.info(this.payService.getComplaintsService().queryComplaints(request).toString());
  }

  /**
   * 查询投诉单详情API
   *
   * @throws WxPayException
   */
  @Test
  public void testGetComplaint() throws WxPayException, BadPaddingException {
    ComplaintDetailRequest request = ComplaintDetailRequest
      .newBuilder()
      .complaintId(complaintId)
      .build();
    log.info(this.payService.getComplaintsService().getComplaint(request).toString());
  }

  /**
   * 查询投诉协商历史API
   *
   * @throws WxPayException
   */
  @Test
  public void testQueryNegotiationHistorys() throws WxPayException {
    NegotiationHistoryRequest request = NegotiationHistoryRequest
      .newBuilder()
      .complaintId(complaintId)
      .offset(0)
      .limit(20)
      .build();
    log.info(this.payService.getComplaintsService().queryNegotiationHistorys(request).toString());
  }

  /**
   * 创建投诉通知回调地址API
   *
   * @throws WxPayException
   */
  @Test
  public void testAddComplaintNotifyUrl() throws WxPayException {
    ComplaintNotifyUrlRequest request = ComplaintNotifyUrlRequest
      .newBuilder()
      .url("https://jeepay.natapp4.cc")
      .build();
    log.info(this.payService.getComplaintsService().addComplaintNotifyUrl(request).toString());
  }

  /**
   * 查询投诉通知回调地址API
   *
   * @throws WxPayException
   */
  @Test
  public void testGetComplaintNotifyUrl() throws WxPayException {
    log.info(this.payService.getComplaintsService().getComplaintNotifyUrl().toString());
  }

  /**
   * 更新投诉通知回调地址API
   *
   * @throws WxPayException
   */
  @Test
  public void testUpdateComplaintNotifyUrl() throws WxPayException {
    ComplaintNotifyUrlRequest request = ComplaintNotifyUrlRequest
      .newBuilder()
      .url("https://jeepay1.natapp4.cc")
      .build();
    log.info(this.payService.getComplaintsService().updateComplaintNotifyUrl(request).toString());
  }

  /**
   * 删除投诉通知回调地址API
   *
   * @throws WxPayException
   */
  @Test
  public void testDeleteComplaintNotifyUrl() throws WxPayException {
    this.payService.getComplaintsService().deleteComplaintNotifyUrl();
  }

  /**
   * 提交回复API
   *
   * @throws WxPayException
   */
  @Test
  public void testSubmitResponse() throws WxPayException {
    ResponseRequest request = ResponseRequest
      .newBuilder()
      .complaintId(complaintId)
      .complaintedMchid(this.payService.getConfig().getMchId())
      .responseContent("测试投诉接口1233，正在处理，不要炸鸡")
      //.jumpUrl("https://www.baidu.com")
      //.jumpUrlText("问题解决方案")
      .build();
    this.payService.getComplaintsService().submitResponse(request);
  }

  /**
   * 反馈处理完成API
   *
   * @throws WxPayException
   */
  @Test
  public void testComplete() throws WxPayException {
    CompleteRequest request = CompleteRequest
      .newBuilder()
      .complaintId(complaintId)
      .complaintedMchid(this.payService.getConfig().getMchId())
      .build();
    this.payService.getComplaintsService().complete(request);
  }

  /**
   * 商户上传反馈图片API
   *
   * @throws WxPayException
   * @throws IOException
   */
  @Test
  public void testUploadResponseImage() throws WxPayException, IOException {
    File file = java.nio.file.Files.createTempFile("wxpay-complaint-", ".jpg").toFile();
    file.deleteOnExit();
    java.nio.file.Files.write(file.toPath(), new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xD9});

    ImageUploadResult imageUploadResult = this.payService.getComplaintsService().uploadResponseImage(file);
    imageUploadResult.getMediaId();

  }

}
