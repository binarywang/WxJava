package cn.binarywang.wx.miniapp.api.impl;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.cloud.WxCloudCreateSendSmsTaskRequest;
import cn.binarywang.wx.miniapp.bean.cloud.WxCloudCreateSendSmsTaskResult;
import cn.binarywang.wx.miniapp.bean.cloud.WxCloudDescribeExtensionUploadInfoRequest;
import cn.binarywang.wx.miniapp.bean.cloud.WxCloudDescribeExtensionUploadInfoResult;
import cn.binarywang.wx.miniapp.bean.cloud.WxCloudDescribeSmsRecordsRequest;
import cn.binarywang.wx.miniapp.bean.cloud.WxCloudDescribeSmsRecordsResult;
import cn.binarywang.wx.miniapp.bean.cloud.WxCloudGetStatisticsRequest;
import cn.binarywang.wx.miniapp.bean.cloud.WxCloudGetStatisticsResult;
import cn.binarywang.wx.miniapp.bean.cloud.WxCloudReportRequest;
import cn.binarywang.wx.miniapp.config.WxMaConfig;
import com.google.gson.JsonObject;
import java.util.Collections;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.Test;

/** 云开发第 2 批接口单元测试。 */
public class WxMaCloudServiceBatch2Test {

  private static final String CREATE_SEND_SMS_TASK_URL =
      "https://api.weixin.qq.com/tcb/createsendsmstask";
  private static final String CLOUDBASE_REPORT_URL =
      "https://api.weixin.qq.com/tcb/cloudbasereport";
  private static final String DESCRIBE_SMS_RECORDS_URL =
      "https://api.weixin.qq.com/tcb/describesmsrecords";
  private static final String DESCRIBE_EXTENSION_UPLOAD_INFO_URL =
      "https://api.weixin.qq.com/tcb/describeextensionuploadinfo";
  private static final String GET_STATISTICS_URL = "https://api.weixin.qq.com/tcb/getstatistics";

  @Test
  public void testCreateSendSmsTask() throws Exception {
    WxMaService service = mock(WxMaService.class);
    WxMaConfig config = mock(WxMaConfig.class);
    when(service.getWxMaConfig()).thenReturn(config);
    when(config.getCloudEnv()).thenReturn("env-default");
    when(service.post(eq(CREATE_SEND_SMS_TASK_URL), anyString()))
        .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"query_id\":\"q-123\"}");

    WxCloudCreateSendSmsTaskRequest request =
        new WxCloudCreateSendSmsTaskRequest().setFileUrl("extension://sms-file.csv");
    WxCloudCreateSendSmsTaskResult result =
        new WxMaCloudServiceImpl(service).createSendSmsTask(request);
    assertEquals(result.getQueryId(), "q-123");
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(CREATE_SEND_SMS_TASK_URL));
    assertFalse(request.toString().contains("sms-file.csv"));

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(CREATE_SEND_SMS_TASK_URL), captor.capture());
    JsonObject sent = GsonParser.parse(captor.getValue());
    assertEquals(sent.get("env").getAsString(), "env-default");
    assertEquals(sent.get("file_url").getAsString(), "extension://sms-file.csv");
    assertEquals(sent.get("template_id").getAsString(), "844110");
  }

  @Test
  public void testCreateSendSmsTaskErrorSanitized() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(CREATE_SEND_SMS_TASK_URL), anyString()))
        .thenReturn("{\"errcode\":85088,\"errmsg\":\"no qbase privilege file-secret\"}");
    try {
      new WxMaCloudServiceImpl(service)
          .createSendSmsTask(
              new WxCloudCreateSendSmsTaskRequest()
                  .setEnv("env-1")
                  .setFileUrl("extension://file-secret.csv")
                  .setTemplateId("900001"));
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 85088);
      assertFalse(e.getMessage().contains("file-secret"));
    }
  }

  @Test
  public void testCloudbaseReport() throws Exception {
    WxMaService service = mock(WxMaService.class);
    WxMaConfig config = mock(WxMaConfig.class);
    when(service.getWxMaConfig()).thenReturn(config);
    when(config.getCloudEnv()).thenReturn("env-default");
    when(service.post(eq(CLOUDBASE_REPORT_URL), anyString()))
        .thenReturn("{\"errcode\":0,\"errmsg\":\"\"}");

    WxCloudReportRequest request =
        new WxCloudReportRequest()
            .setReportAction("sendSmsTask")
            .setActivityId("act-1")
            .setTaskId("task-1")
            .setPhoneCount("100");
    WxMaBaseResponse result = new WxMaCloudServiceImpl(service).report(request);
    assertEquals(result.getErrcode().intValue(), 0);
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(CLOUDBASE_REPORT_URL));
    assertFalse(request.toString().contains("act-1"));

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(CLOUDBASE_REPORT_URL), captor.capture());
    JsonObject sent = GsonParser.parse(captor.getValue());
    assertEquals(sent.get("report_action").getAsString(), "sendSmsTask");
    assertEquals(sent.get("env_id").getAsString(), "env-default");
    assertEquals(sent.get("activity_id").getAsString(), "act-1");
    assertEquals(sent.get("task_id").getAsString(), "task-1");
    assertEquals(sent.get("phone_count").getAsString(), "100");
  }

  @Test
  public void testDescribeSmsRecordsTopLevelAndWrapped() throws Exception {
    WxMaService service = mock(WxMaService.class);
    WxMaConfig config = mock(WxMaConfig.class);
    when(service.getWxMaConfig()).thenReturn(config);
    when(config.getCloudEnv()).thenReturn("env-default");
    when(service.post(eq(DESCRIBE_SMS_RECORDS_URL), anyString()))
        .thenReturn(
            "{\"SmsRecords\":[{\"Content\":\"【测试】内容\",\"ContentSize\":10,"
                + "\"CreateTime\":\"2021-03-22 17:18:37\",\"Fee\":1,\"Mobile\":\"+8613800000000\","
                + "\"ReceivedTime\":\"2021-03-22 17:18:43\",\"Remarks\":\"成功\",\"Status\":\"sent\"}],"
                + "\"TotalCount\":1,\"RequestId\":\"req-1\"}")
        .thenReturn(
            "{\"Response\":{\"SmsRecords\":[{\"Mobile\":\"+8613900000000\",\"Status\":\"error\"}],"
                + "\"TotalCount\":1,\"RequestId\":\"req-2\"}}");

    WxCloudDescribeSmsRecordsRequest request =
        new WxCloudDescribeSmsRecordsRequest()
            .setStartDate("2021-03-01")
            .setEndDate("2021-03-23")
            .setMobile("+8613800000000")
            .setQueryId("q-1")
            .setPageNumber(1)
            .setPageSize(20);
    WxCloudDescribeSmsRecordsResult topResult =
        new WxMaCloudServiceImpl(service).describeSmsRecords(request);
    assertEquals(topResult.getTotalCount().intValue(), 1);
    assertEquals(topResult.getRequestId(), "req-1");
    assertEquals(topResult.getSmsRecords().get(0).getMobile(), "+8613800000000");
    assertEquals(topResult.getSmsRecords().get(0).getStatus(), "sent");
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(DESCRIBE_SMS_RECORDS_URL));
    assertFalse(request.toString().contains("13800000000"));
    assertFalse(topResult.toString().contains("13800000000"));

    WxCloudDescribeSmsRecordsResult wrappedResult =
        new WxMaCloudServiceImpl(service).describeSmsRecords(request);
    assertEquals(wrappedResult.getRequestId(), "req-2");
    assertEquals(wrappedResult.getSmsRecords().get(0).getMobile(), "+8613900000000");

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    org.mockito.Mockito.verify(service, org.mockito.Mockito.times(2))
        .post(eq(DESCRIBE_SMS_RECORDS_URL), captor.capture());
    JsonObject postData = GsonParser.parse(captor.getValue()).getAsJsonObject("PostData");
    assertEquals(postData.get("EnvId").getAsString(), "env-default");
    assertEquals(postData.get("Mobile").getAsString(), "+8613800000000");
    assertEquals(postData.get("PageNumber").getAsInt(), 1);
  }

  @Test
  public void testDescribeSmsRecordsErrorSanitized() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(DESCRIBE_SMS_RECORDS_URL), anyString()))
        .thenReturn("{\"errcode\":85088,\"errmsg\":\"mobile +8613800000000 error\"}");
    try {
      new WxMaCloudServiceImpl(service)
          .describeSmsRecords(new WxCloudDescribeSmsRecordsRequest().setEnvId("env-1"));
      fail("预期应抛出 WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 85088);
      assertFalse(e.getMessage().contains("13800000000"));
    }
  }

  @Test
  public void testDescribeExtensionUploadInfo() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(DESCRIBE_EXTENSION_UPLOAD_INFO_URL), anyString()))
        .thenReturn(
            "{\"Response\":{\"FilesData\":[{\"CodeUri\":\"extension://xxx.zip\","
                + "\"UploadUrl\":\"https://upload.example.com/signed?sig=abc\","
                + "\"CustomKey\":\"key-secret\",\"MaxSize\":30}],\"RequestId\":\"req-ext-1\"}}");

    WxCloudDescribeExtensionUploadInfoRequest request =
        new WxCloudDescribeExtensionUploadInfoRequest()
            .setExtensionFiles(
                Collections.singletonList(
                    new WxCloudDescribeExtensionUploadInfoRequest.ExtensionFile()
                        .setFileType("SMS")
                        .setFileName("gongzi.csv")));

    WxCloudDescribeExtensionUploadInfoResult result =
        new WxMaCloudServiceImpl(service).describeExtensionUploadInfo(request);
    assertEquals(result.getRequestId(), "req-ext-1");
    assertEquals(result.getFilesData().size(), 1);
    assertEquals(result.getFilesData().get(0).getCodeUri(), "extension://xxx.zip");
    assertEquals(
        result.getFilesData().get(0).getUploadUrl(), "https://upload.example.com/signed?sig=abc");
    assertEquals(result.getFilesData().get(0).getCustomKey(), "key-secret");
    assertEquals(result.getFilesData().get(0).getMaxSize().longValue(), 30L);
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(DESCRIBE_EXTENSION_UPLOAD_INFO_URL));
    assertFalse(result.toString().contains("key-secret"));
    assertFalse(result.toString().contains("sig=abc"));

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(DESCRIBE_EXTENSION_UPLOAD_INFO_URL), captor.capture());
    JsonObject fileObj =
        GsonParser.parse(captor.getValue())
            .getAsJsonObject("PostData")
            .getAsJsonArray("ExtensionFiles")
            .get(0)
            .getAsJsonObject();
    assertEquals(fileObj.get("FileType").getAsString(), "SMS");
    assertEquals(fileObj.get("FileName").getAsString(), "gongzi.csv");
  }

  @Test
  public void testGetStatistics() throws Exception {
    WxMaService service = mock(WxMaService.class);
    when(service.post(eq(GET_STATISTICS_URL), anyString()))
        .thenReturn(
            "{\"data_column\":[{\"col_id\":\"appid\",\"col_name\":\"小程序id\",\"col_data_type\":\"0\"}],"
                + "\"data_value\":[{\"data_value\":[\"wx123\"]}],\"total_num\":1}");

    WxCloudGetStatisticsRequest request =
        new WxCloudGetStatisticsRequest()
            .setAction("smsMarketingOverviewData")
            .setBeginDate(1614182400L)
            .setEndDate(1614268800L)
            .setPageOffset(0)
            .setPageLimit(1000)
            .setCondition(
                new WxCloudGetStatisticsRequest.Condition()
                    .setEnvId("env-1")
                    .setActivityId("act-1")
                    .setByChannelId("0"));

    WxCloudGetStatisticsResult result =
        new WxMaCloudServiceImpl(service).getStatistics(request);
    assertEquals(result.getTotalNum().intValue(), 1);
    assertEquals(result.getDataColumn().get(0).getColId(), "appid");
    assertEquals(result.getDataColumn().get(0).getColDataType(), "0");
    assertEquals(result.getDataValue().get(0).getDataValue().get(0), "wx123");
    assertTrue(new WxMaServiceImpl().isSensitiveRequest(GET_STATISTICS_URL));

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(service).post(eq(GET_STATISTICS_URL), captor.capture());
    JsonObject sent = GsonParser.parse(captor.getValue());
    assertEquals(sent.get("action").getAsString(), "smsMarketingOverviewData");
    assertEquals(sent.getAsJsonObject("condition").get("env_id").getAsString(), "env-1");
  }
}
