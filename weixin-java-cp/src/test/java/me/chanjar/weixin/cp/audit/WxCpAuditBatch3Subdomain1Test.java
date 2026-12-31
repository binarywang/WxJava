package me.chanjar.weixin.cp.audit;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import me.chanjar.weixin.common.enums.WxType;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.http.RequestExecutor;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.api.impl.BaseWxCpServiceImpl;
import me.chanjar.weixin.cp.api.impl.WxCpOaWeDocServiceImpl;
import me.chanjar.weixin.cp.api.impl.WxCpServiceImpl;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocAuthInfo;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocInfo;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocModifyMemberRequest;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocShare;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocShareRequest;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocSheetBatchUpdateRequest;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocSheetBatchUpdateResponse;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocSheetData;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocSheetGetDataRequest;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocSmartSheetRequest;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocSmartSheetResult;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpFormAnswer;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpFormAnswerRequest;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpFormInfo;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpFormStatistic;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.mockito.ArgumentCaptor;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.WEDOC_DEL_DOC;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.WEDOC_DOC_SHARE;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.WEDOC_GET_DOC_BASE_INFO;
import static me.chanjar.weixin.cp.constant.WxCpApiPathConsts.Oa.WEDOC_SMARTSHEET_GET_VIEWS;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

/**
 * 企业微信文档、表格、智能表格、文档权限及收集表契约加固与脱敏单测（P4-CP-AUDIT3 子域1）.
 */
public class WxCpAuditBatch3Subdomain1Test {

  @Test
  public void testDocDeleteValidationAndSingleFieldJson() throws Exception {
    WxCpService cpService = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cpService.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(WEDOC_DEL_DOC)).thenReturn("https://api.test/cgi-bin/wedoc/del_doc");
    when(cpService.post(anyString(), anyString())).thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxCpOaWeDocServiceImpl service = new WxCpOaWeDocServiceImpl(cpService);
    service.docDelete("doc-123", null);

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(cpService).post(eq("https://api.test/cgi-bin/wedoc/del_doc"), captor.capture());
    assertTrue(captor.getValue().contains("\"docid\":\"doc-123\""));
    assertFalse(captor.getValue().contains("formid"));

    try {
      service.docDelete(null, null);
      fail("docId和formId同时为空应抛出异常");
    } catch (IllegalArgumentException ignored) {
    }
    try {
      service.docDelete("doc-1", "form-1");
      fail("docId和formId同时非空应抛出异常");
    } catch (IllegalArgumentException ignored) {
    }
  }

  @Test
  public void testDocShareValidationAndSanitizeException() throws Exception {
    WxCpService cpService = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cpService.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(WEDOC_DOC_SHARE))
      .thenReturn("https://api.test/cgi-bin/wedoc/doc_share?access_token=secret-tok-1");
    WxError error = WxError.builder().errorCode(40001).errorMsg("err access_token=secret-tok-1").build();
    when(cpService.post(anyString(), anyString())).thenThrow(new WxErrorException(error));

    WxCpOaWeDocServiceImpl service = new WxCpOaWeDocServiceImpl(cpService);
    try {
      service.docShare(WxCpDocShareRequest.builder().docId("doc-1").formId("form-1").build());
      fail("同时传入docId和formId应抛出异常");
    } catch (IllegalArgumentException ignored) {
    }

    try {
      service.docShare("doc-1");
      fail("应抛出脱敏后的WxErrorException");
    } catch (WxErrorException e) {
      assertFalse(e.getMessage().contains("secret-tok-1"));
    }
  }

  @Test
  public void testSpreadsheetOfficialWrapperResponses() {
    String batchJson = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\","
      + "\"data\":{\"responses\":["
      + "{\"add_sheet_response\":{\"properties\":{\"sheet_id\":\"s1\",\"title\":\"Sheet1\",\"row_count\":10,\"column_count\":5}}},"
      + "{\"update_range_response\":{\"updated_cells\":12}},"
      + "{\"delete_dimension_response\":{\"deleted\":3}},"
      + "{\"delete_sheet_response\":{\"sheet_id\":\"s2\"}}"
      + "]}}";
    WxCpDocSheetBatchUpdateResponse batchResp = WxCpDocSheetBatchUpdateResponse.fromJson(batchJson);
    assertEquals(batchResp.getErrcode(), Long.valueOf(0L));
    assertNotNull(batchResp.getEffectiveResponses());
    assertEquals(batchResp.getEffectiveResponses().size(), 4);
    assertEquals(batchResp.getAddSheetResponse().getProperties().getSheetId(), "s1");
    assertEquals(batchResp.getUpdateRangeResponse().getUpdatedCells(), 12);
    assertEquals(batchResp.getDeleteDimensionResponse().getDeleted(), 3);
    assertEquals(batchResp.getDeleteSheetResponse().getSheetId(), "s2");

    String rangeJson = "{"
      + "\"errcode\":0,\"errmsg\":\"ok\","
      + "\"data\":{\"result\":{\"start_row\":1,\"start_column\":2,"
      + "\"rows\":[{\"values\":[{\"cell_value\":{\"text\":\"secret-cell\"}}]}]}}}";
    WxCpDocSheetData sheetData = WxCpDocSheetData.fromJson(rangeJson);
    assertNotNull(sheetData.getEffectiveGridData());
    assertEquals(sheetData.getEffectiveGridData().getStartRow(), 1);
    assertEquals(sheetData.getGridData().getStartColumn(), 2);
    assertEquals(sheetData.getGridData().getRows().get(0).getValues().get(0).getCellValue().getText(), "secret-cell");
    assertFalse(sheetData.toString().contains("secret-cell"));
  }

  @Test
  public void testSmartSheetResultPaginationAndValidation() throws Exception {
    String json = "{\"errcode\":0,\"errmsg\":\"ok\",\"total\":15,\"has_more\":true,\"next\":10,\"ver\":160,"
      + "\"views\":[{\"view_id\":\"v1\",\"view_title\":\"secret-view\"}]}";
    WxCpDocSmartSheetResult result = WxCpDocSmartSheetResult.fromJson(json);
    assertEquals(result.getTotal(), Long.valueOf(15L));
    assertEquals(result.getNext(), Long.valueOf(10L));
    assertEquals(result.getVer(), Long.valueOf(160L));
    assertFalse(result.toString().contains("secret-view"));

    WxCpService cpService = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cpService.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(WEDOC_SMARTSHEET_GET_VIEWS)).thenReturn("https://api.test/cgi-bin/wedoc/smartsheet/get_views");
    WxCpOaWeDocServiceImpl service = new WxCpOaWeDocServiceImpl(cpService);
    try {
      service.smartSheetGetViews(WxCpDocSmartSheetRequest.builder().docId("doc-1").build());
      fail("缺少sheetId应报错");
    } catch (IllegalArgumentException ignored) {
    }
  }

  @Test
  public void testDocBatchAndMemberAndAnswerLimits() throws Exception {
    WxCpService cpService = mock(WxCpService.class);
    WxCpOaWeDocServiceImpl service = new WxCpOaWeDocServiceImpl(cpService);

    List<WxCpDocSheetBatchUpdateRequest.Request> tooManyOps = new ArrayList<>();
    for (int i = 0; i < 6; i++) {
      tooManyOps.add(new WxCpDocSheetBatchUpdateRequest.Request());
    }
    try {
      service.docBatchUpdate(WxCpDocSheetBatchUpdateRequest.builder().docId("doc-1").requests(tooManyOps).build());
      fail("batchUpdate超过5个操作应报错");
    } catch (IllegalArgumentException ignored) {
    }

    try {
      service.getSheetRangeData(WxCpDocSheetGetDataRequest.builder().docId("doc-1").sheetId("s1").build());
      fail("range为空应报错");
    } catch (IllegalArgumentException ignored) {
    }

    List<WxCpDocAuthInfo.DocMember> tooManyMembers = new ArrayList<>();
    for (int i = 0; i < 101; i++) {
      tooManyMembers.add(new WxCpDocAuthInfo.DocMember());
    }
    try {
      service.docModifyMember(WxCpDocModifyMemberRequest.builder().docId("doc-1").updateFileMemberList(tooManyMembers).build());
      fail("docModifyMember超过100个成员应报错");
    } catch (IllegalArgumentException ignored) {
    }

    List<Long> tooManyAnswers = new ArrayList<>();
    for (long i = 1; i <= 101; i++) {
      tooManyAnswers.add(i);
    }
    try {
      service.formAnswer(WxCpFormAnswerRequest.builder().repeatedId("r1").answerIds(tooManyAnswers).build());
      fail("formAnswer超过100个ID应报错");
    } catch (IllegalArgumentException ignored) {
    }
  }

  @Test
  public void testSensitiveDocAndFormBeansToStringAndLogsRedacted() throws Exception {
    WxCpDocInfo docInfo = WxCpDocInfo.fromJson(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"doc_base_info\":{\"docid\":\"d1\",\"doc_name\":\"secret-doc-name\",\"doc_type\":10}}");
    assertFalse(docInfo.toString().contains("secret-doc-name"));
    assertFalse(docInfo.getDocBaseInfo().toString().contains("secret-doc-name"));

    WxCpDocShare docShare = WxCpDocShare.fromJson("{\"errcode\":0,\"errmsg\":\"ok\",\"share_url\":\"https://secret.share/url\"}");
    assertFalse(docShare.toString().contains("secret.share"));

    WxCpDocAuthInfo authInfo = WxCpDocAuthInfo.fromJson("{\"errcode\":0,\"errmsg\":\"ok\","
      + "\"secure_setting\":{\"watermark\":{\"text\":\"secret-wm\"}},"
      + "\"doc_member_list\":[{\"type\":1,\"userid\":\"secret-uid\",\"tmp_external_userid\":\"secret-tmp\",\"auth\":7}]}");
    assertFalse(authInfo.toString().contains("secret-uid"));
    assertFalse(authInfo.toString().contains("secret-tmp"));
    assertFalse(authInfo.toString().contains("secret-wm"));
    assertFalse(authInfo.getDocMemberList().get(0).toString().contains("secret-uid"));
    assertFalse(authInfo.getSecureSetting().getWatermark().toString().contains("secret-wm"));

    WxCpFormStatistic stat = WxCpFormStatistic.fromJson(
      "{\"fill_cnt\":1,\"submit_users\":[{\"userid\":\"secret-suid\",\"tmp_external_userid\":\"secret-stmp\",\"user_name\":\"secret-uname\"}],"
        + "\"unfill_users\":[{\"userid\":\"secret-uuid\",\"user_name\":\"secret-uuname\"}]}");
    assertFalse(stat.toString().contains("secret-suid"));
    assertFalse(stat.getSubmitUsers().get(0).toString().contains("secret-uname"));
    assertFalse(stat.getUnfillUsers().get(0).toString().contains("secret-uuid"));

    WxCpFormAnswer answer = WxCpFormAnswer.fromJson(
      "{\"errcode\":0,\"errmsg\":\"ok\",\"answer\":{\"answer_list\":[{\"answer_id\":1,\"userid\":\"secret-auid\","
        + "\"tmp_external_userid\":\"secret-atmp\",\"user_name\":\"secret-aname\","
        + "\"reply\":{\"items\":[{\"question_id\":1,\"text_reply\":\"secret-reply-text\"}]}}]}}");
    assertFalse(answer.toString().contains("secret-auid"));
    assertFalse(answer.toString().contains("secret-reply-text"));
    assertFalse(answer.getAnswer().getAnswerList().get(0).toString().contains("secret-aname"));
    assertFalse(answer.getAnswer().getAnswerList().get(0).getReply().getItems().get(0).toString().contains("secret-reply-text"));

    WxCpFormInfo formInfo = new WxCpFormInfo();
    formInfo.setFormId("f1");
    formInfo.setFormTitle("secret-form-title");
    assertFalse(formInfo.toString().contains("secret-form-title"));

    // 验证 BaseWxCpServiceImpl 对 /cgi-bin/wedoc/ 日志脱敏
    WxCpServiceImpl cpService = new WxCpServiceImpl() {
      @Override
      public String getAccessToken(boolean forceRefresh) {
        return "tok-wedoc-secret";
      }
    };
    @SuppressWarnings("unchecked")
    RequestExecutor<String, String> executor = mock(RequestExecutor.class);
    when(executor.execute(anyString(), anyString(), eq(WxType.CP))).thenReturn("{\"errcode\":0,\"share_url\":\"secret-resp\"}");
    Logger logger = (Logger) LoggerFactory.getLogger(BaseWxCpServiceImpl.class);
    Level previous = logger.getLevel();
    ListAppender<ILoggingEvent> appender = new ListAppender<>();
    appender.start();
    logger.addAppender(appender);
    logger.setLevel(Level.DEBUG);
    try {
      cpService.execute(executor, "https://api.test/cgi-bin/wedoc/doc_get_auth", "{\"docid\":\"secret-body\"}");
      cpService.execute(executor, "https://api.test/cgi-bin/wedoc/get_form_answer", "{\"repeated_id\":\"secret-rep\"}");
      cpService.execute(executor, "https://api.test/cgi-bin/wedoc/spreadsheet/batch_update", "{\"docid\":\"secret-sheet\"}");
      for (ILoggingEvent event : appender.list) {
        assertFalse(event.getFormattedMessage().contains("secret-"));
      }
    } finally {
      logger.detachAppender(appender);
      logger.setLevel(previous);
      appender.stop();
    }
  }
}
