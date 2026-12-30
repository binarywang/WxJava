package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.Arrays;
import java.util.Collections;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocBase64ImageUploadResult;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocDocumentBatchUpdateRequest;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocFileUploadInitRequest;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocFileUploadInitResult;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocFileUploadPartRequest;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocFileUploadRequest;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocFileUploadResult;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpFormCreateRequest;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpFormCreateResult;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpFormInfo;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpFormModifyRequest;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocDocumentBatchUpdateRequest.DeleteContent;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocDocumentBatchUpdateRequest.InsertImage;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocDocumentBatchUpdateRequest.InsertPageBreak;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocDocumentBatchUpdateRequest.InsertParagraph;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocDocumentBatchUpdateRequest.InsertTable;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocDocumentBatchUpdateRequest.InsertText;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocDocumentBatchUpdateRequest.Location;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocDocumentBatchUpdateRequest.Range;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocDocumentBatchUpdateRequest.ReplaceText;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocDocumentBatchUpdateRequest.TextProperty;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocDocumentBatchUpdateRequest.UpdateRequest;
import me.chanjar.weixin.cp.bean.oa.doc.WxCpDocDocumentBatchUpdateRequest.UpdateTextProperty;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.mockito.ArgumentCaptor;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.fail;

public class WxCpWeDocSupplementTest {
  private WxCpService cp;
  private WxCpOaWeDocServiceImpl service;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
    service = new WxCpOaWeDocServiceImpl(cp);
  }

  @Test
  public void shouldDocumentBatchUpdateWithAllEightOperations() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/wedoc/document/batch_update"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    Location loc = new Location().setIndex(3);
    Range range = new Range().setStartIndex(0).setLength(5);

    WxCpDocDocumentBatchUpdateRequest request = new WxCpDocDocumentBatchUpdateRequest()
      .setDocId("DOC_1")
      .setVersion(10L)
      .setRequests(Arrays.asList(
        new UpdateRequest().setReplaceText(new ReplaceText().setText("hello").setRanges(Collections.singletonList(range))),
        new UpdateRequest().setInsertText(new InsertText().setText("world").setLocation(loc)),
        new UpdateRequest().setDeleteContent(new DeleteContent().setRange(range)),
        new UpdateRequest().setInsertImage(new InsertImage().setImageId("https://img.test/a.png").setLocation(loc).setWidth(200).setHeight(100)),
        new UpdateRequest().setInsertPageBreak(new InsertPageBreak().setLocation(loc)),
        new UpdateRequest().setInsertTable(new InsertTable().setRows(3).setCols(4).setLocation(loc)),
        new UpdateRequest().setInsertParagraph(new InsertParagraph().setLocation(loc)),
        new UpdateRequest().setUpdateTextProperty(new UpdateTextProperty()
          .setTextProperty(new TextProperty().setBold(true).setColor("0000FF").setBackgroundColor("FFFF00"))
          .setRanges(Collections.singletonList(range)))
      ));

    WxCpBaseResp resp = service.documentBatchUpdate(request);
    assertTrue(resp.success());

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/wedoc/document/batch_update"), captor.capture());
    JsonObject sent = GsonParser.parse(captor.getValue());
    assertEquals(sent.get("docid").getAsString(), "DOC_1");
    assertEquals(sent.get("version").getAsLong(), 10L);
    JsonArray reqArray = sent.getAsJsonArray("requests");
    assertEquals(reqArray.size(), 8);
    assertEquals(reqArray.get(0).getAsJsonObject().getAsJsonObject("replace_text").get("text").getAsString(), "hello");
    assertTrue(reqArray.get(7).getAsJsonObject().getAsJsonObject("update_text_property")
      .getAsJsonObject("text_property").get("bold").getAsBoolean());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectMultipleActionsInSingleUpdateRequest() throws Exception {
    Location loc = new Location().setIndex(0);
    WxCpDocDocumentBatchUpdateRequest request = new WxCpDocDocumentBatchUpdateRequest()
      .setDocId("DOC_1")
      .setRequests(Collections.singletonList(
        new UpdateRequest()
          .setInsertPageBreak(new InsertPageBreak().setLocation(loc))
          .setInsertParagraph(new InsertParagraph().setLocation(loc))
      ));
    service.documentBatchUpdate(request);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectOversizedTableInDocumentBatchUpdate() throws Exception {
    Location loc = new Location().setIndex(0);
    WxCpDocDocumentBatchUpdateRequest request = new WxCpDocDocumentBatchUpdateRequest()
      .setDocId("DOC_1")
      .setRequests(Collections.singletonList(
        new UpdateRequest().setInsertTable(new InsertTable().setRows(50).setCols(25).setLocation(loc))
      ));
    service.documentBatchUpdate(request);
  }

  @Test
  public void shouldSanitizeDocumentBatchUpdateException() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/wedoc/document/batch_update"), anyString()))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(40058).errorMsg("secret-doc-body").build()));
    try {
      service.documentBatchUpdate(new WxCpDocDocumentBatchUpdateRequest()
        .setDocId("DOC_1")
        .setRequests(Collections.singletonList(
          new UpdateRequest().setInsertParagraph(new InsertParagraph().setLocation(new Location().setIndex(0))))));
      fail("Expected WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 40058);
      assertFalse(e.getMessage().contains("secret-doc-body"));
    }
  }

  @Test
  public void shouldUploadImageByBase64() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/wedoc/image_upload"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"url\":\"https://img.test/1.png\","
        + "\"height\":480,\"width\":640,\"size\":12345}");

    WxCpDocBase64ImageUploadResult res = service.docImageUpload("DOC_1", "iVBORw0KGgo=");
    assertTrue(res.success());
    assertEquals(res.getUrl(), "https://img.test/1.png");
    assertEquals(res.getHeight(), Integer.valueOf(480));
    assertEquals(res.getWidth(), Integer.valueOf(640));
    assertEquals(res.getSize(), Long.valueOf(12345L));

    ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/wedoc/image_upload"), captor.capture());
    JsonObject sent = GsonParser.parse(captor.getValue());
    assertEquals(sent.get("docid").getAsString(), "DOC_1");
    assertEquals(sent.get("base64_content").getAsString(), "iVBORw0KGgo=");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectBlankBase64OnImageUpload() throws Exception {
    service.docImageUpload("DOC_1", " ");
  }

  @Test
  public void shouldUploadDocFileAndChunkUploadFile() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/wedoc/file_upload"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"file_url\":\"https://doc.test/f1.pdf\"}");
    when(cp.post(eq("https://api.test/cgi-bin/wedoc/file_upload_init"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"hit_exist\":false,\"upload_key\":\"DOC_UK_1\"}");
    when(cp.post(eq("https://api.test/cgi-bin/wedoc/file_upload_part"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");
    when(cp.post(eq("https://api.test/cgi-bin/wedoc/file_upload_finish"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"file_url\":\"https://doc.test/big.zip\"}");

    WxCpDocFileUploadResult directRes = service.docFileUpload(new WxCpDocFileUploadRequest()
      .setDocId("DOC_1")
      .setFileName("demo.pdf")
      .setFileBase64Content("JVBERi0="));
    assertTrue(directRes.success());
    assertEquals(directRes.getFileUrl(), "https://doc.test/f1.pdf");

    WxCpDocFileUploadInitResult initRes = service.docFileUploadInit(new WxCpDocFileUploadInitRequest()
      .setDocId("DOC_1")
      .setFileName("big.zip")
      .setSize(4096L)
      .setBlockSha(Collections.singletonList("0123456789abcdef")));
    assertTrue(initRes.success());
    assertFalse(initRes.getHitExist());
    assertEquals(initRes.getUploadKey(), "DOC_UK_1");

    WxCpBaseResp partRes = service.docFileUploadPart(new WxCpDocFileUploadPartRequest()
      .setUploadKey("DOC_UK_1")
      .setIndex(1)
      .setFileBase64Content("AQID"));
    assertTrue(partRes.success());

    WxCpDocFileUploadResult finishRes = service.docFileUploadFinish("DOC_UK_1");
    assertTrue(finishRes.success());
    assertEquals(finishRes.getFileUrl(), "https://doc.test/big.zip");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectTooLongFileNameOnDocFileUpload() throws Exception {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < 128; i++) {
      sb.append("汉");
    }
    service.docFileUpload(new WxCpDocFileUploadRequest()
      .setDocId("DOC_1")
      .setFileName(sb.toString())
      .setFileBase64Content("AQID"));
  }

  @Test
  public void shouldCreateAndModifyFormViaStandardPaths() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/wedoc/create_form"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"formid\":\"FORM_1\"}");
    when(cp.post(eq("https://api.test/cgi-bin/wedoc/modify_form"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\"}");

    WxCpFormInfo formInfo = new WxCpFormInfo();
    formInfo.setFormTitle("问卷");
    WxCpFormCreateResult createRes = service.createForm(WxCpFormCreateRequest.builder()
      .spaceId("SPACE_1")
      .fatherId("FATHER_1")
      .formInfo(formInfo)
      .build());
    assertTrue(createRes.success());
    assertEquals(createRes.getFormId(), "FORM_1");

    WxCpFormInfo modifyInfo = new WxCpFormInfo();
    modifyInfo.setFormTitle("问卷v2");
    WxCpBaseResp modifyRes = service.modifyForm(WxCpFormModifyRequest.builder()
      .oper(1)
      .formId("FORM_1")
      .formInfo(modifyInfo)
      .build());
    assertTrue(modifyRes.success());

    verify(cp).post(eq("https://api.test/cgi-bin/wedoc/create_form"), anyString());
    verify(cp).post(eq("https://api.test/cgi-bin/wedoc/modify_form"), anyString());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectInvalidBase64OnDocFileUpload() throws Exception {
    service.docFileUpload(new WxCpDocFileUploadRequest()
      .setDocId("DOC_1")
      .setFileName("demo.txt")
      .setFileBase64Content("not-valid-base64!!!"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectOversizedBase64OnDocFileUpload() throws Exception {
    char[] chars = new char[14 * 1024 * 1024];
    Arrays.fill(chars, 'A');
    service.docFileUpload(new WxCpDocFileUploadRequest()
      .setDocId("DOC_1")
      .setFileName("big.bin")
      .setFileBase64Content(new String(chars)));
  }
}
