package me.chanjar.weixin.cp.api.impl;

import com.google.gson.JsonObject;
import java.util.Collections;
import java.util.Date;
import me.chanjar.weixin.common.error.WxError;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.oa.journal.WxCpJournalDownloadWedriveFileResult;
import me.chanjar.weixin.cp.bean.oa.journal.WxCpJournalRecordDetailResult;
import me.chanjar.weixin.cp.bean.oa.journal.WxCpJournalRecordListRequest;
import me.chanjar.weixin.cp.bean.oa.journal.WxCpJournalRecordListResult;
import me.chanjar.weixin.cp.bean.oa.journal.WxCpJournalStatListResult;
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

public class WxCpOaJournalServiceTest {
  private WxCpService cp;
  private WxCpOaJournalServiceImpl service;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
    service = new WxCpOaJournalServiceImpl(cp);
  }

  @Test
  public void shouldGetJournalRecordListAndDetail() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/oa/journal/get_record_list"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"journaluuid_list\":[\"J_1\",\"J_2\"],\"next_cursor\":34,\"endflag\":0}");
    when(cp.post(eq("https://api.test/cgi-bin/oa/journal/get_record_detail"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"info\":{"
        + "\"journal_uuid\":\"J_1\",\"template_name\":\"日报\",\"template_id\":\"TPL_1\",\"report_time\":1606365591,"
        + "\"submitter\":{\"userid\":\"u1\"},\"receivers\":[{\"userid\":\"u2\"}],\"readed_receivers\":[{\"userid\":\"u2\"}],"
        + "\"apply_data\":{\"contents\":["
        + "{\"control\":\"Text\",\"id\":\"Text-1\",\"title\":[{\"text\":\"工作内容\"}],\"value\":{\"text\":\"秘密汇报正文\"}},"
        + "{\"control\":\"Location\",\"id\":\"Loc-1\",\"title\":[{\"text\":\"位置\"}],\"value\":{\"location\":{\"latitude\":\"30.5\",\"longitude\":\"104.0\",\"title\":\"大厦\",\"address\":\"涉密详细地址\",\"time\":1605690460}}},"
        + "{\"control\":\"WedriveFile\",\"id\":\"Wd-1\",\"title\":[{\"text\":\"微盘\"}],\"value\":{\"wedrive_files\":[{\"fileid\":\"WD_FILE_1\"}]}}"
        + "]},"
        + "\"comments\":[{\"commentid\":101,\"tocommentid\":0,\"comment_userinfo\":{\"userid\":\"u2\"},\"content\":\"私密点评\",\"comment_time\":1606365615}]}}");

    WxCpJournalRecordListRequest listReq = new WxCpJournalRecordListRequest()
      .setStartTime(1606230000L)
      .setEndTime(1606361304L)
      .setCursor(0L)
      .setLimit(10)
      .setFilters(Collections.singletonList(
        new WxCpJournalRecordListRequest.FilterItem().setKey("creator").setValue("u1")));
    WxCpJournalRecordListResult listRes = service.getRecordList(listReq);
    assertTrue(listRes.success());
    assertEquals(listRes.getJournalUuidList().size(), 2);
    assertEquals(listRes.getNextCursor(), Long.valueOf(34L));
    assertEquals(listRes.getEndFlag(), Integer.valueOf(0));

    WxCpJournalRecordDetailResult detailRes = service.getRecordDetail("J_1");
    assertTrue(detailRes.success());
    assertEquals(detailRes.getInfo().getJournalUuid(), "J_1");
    assertEquals(detailRes.getInfo().getSubmitter().getUserId(), "u1");
    assertEquals(detailRes.getInfo().getApplyData().getContents().get(0).getValue().getText(), "秘密汇报正文");
    assertEquals(detailRes.getInfo().getApplyData().getContents().get(1).getValue().getLocation().getAddress(),
      "涉密详细地址");
    assertEquals(detailRes.getInfo().getApplyData().getContents().get(2).getValue().getWedriveFiles().get(0).getFileId(),
      "WD_FILE_1");
    assertEquals(detailRes.getInfo().getComments().get(0).getContent(), "私密点评");

    // 验证敏感正文/地址/评论不在 toString 明文泄露
    assertFalse(detailRes.toString().contains("秘密汇报正文"));
    assertFalse(detailRes.getInfo().toString().contains("秘密汇报正文"));
    assertFalse(detailRes.getInfo().getApplyData().getContents().get(1).getValue().getLocation().toString()
      .contains("涉密详细地址"));
    assertFalse(detailRes.getInfo().getComments().get(0).toString().contains("私密点评"));
  }

  @Test
  public void shouldGetStatListAndDownloadWedriveFile() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/oa/journal/get_stat_list"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"stat_list\":[{\"template_id\":\"TPL_1\","
        + "\"template_name\":\"日报\",\"report_range\":{\"user_list\":[{\"userid\":\"u1\"}],\"party_list\":[{\"open_partyid\":\"1\"}],\"tag_list\":[]},"
        + "\"receivers\":{\"user_list\":[{\"userid\":\"u3\"}],\"tag_list\":[],\"leader_list\":[{\"level\":1}]},"
        + "\"cycle_begin_time\":1606147200,\"cycle_end_time\":1606233600,\"stat_begin_time\":1606147200,\"stat_end_time\":1606230000,"
        + "\"report_list\":[{\"user\":{\"userid\":\"u2\"},\"itemlist\":[{\"journaluuid\":\"J_1\",\"reporttime\":1606218548,\"flag\":0}]}],"
        + "\"unreport_list\":[{\"user\":{\"userid\":\"u1\"},\"itemlist\":[{\"journaluuid\":\"\",\"reporttime\":1606147200,\"flag\":0}]}],"
        + "\"report_type\":2}]}");
    when(cp.post(eq("https://api.test/cgi-bin/oa/journal/download_wedrive_file"), anyString()))
      .thenReturn("{\"errcode\":0,\"errmsg\":\"ok\",\"download_url\":\"https://dl.test/secret\",\"cookie_name\":\"ck\",\"cookie_value\":\"SECRET_COOKIE\"}");

    WxCpJournalStatListResult statRes = service.getStatList("TPL_1", new Date(1604160000000L), new Date(1606363092000L));
    assertTrue(statRes.success());
    assertEquals(statRes.getStatList().size(), 1);
    assertEquals(statRes.getStatList().get(0).getReportType(), Integer.valueOf(2));
    assertEquals(statRes.getStatList().get(0).getReportList().get(0).getItemList().get(0).getJournalUuid(), "J_1");

    WxCpJournalDownloadWedriveFileResult dlRes = service.downloadWedriveFile("J_1", "WD_FILE_1");
    assertTrue(dlRes.success());
    assertEquals(dlRes.getDownloadUrl(), "https://dl.test/secret");
    assertEquals(dlRes.getCookieName(), "ck");
    assertEquals(dlRes.getCookieValue(), "SECRET_COOKIE");
    assertFalse(dlRes.toString().contains("SECRET_COOKIE"));
    assertFalse(dlRes.toString().contains("https://dl.test/secret"));

    ArgumentCaptor<String> dlCaptor = ArgumentCaptor.forClass(String.class);
    verify(cp).post(eq("https://api.test/cgi-bin/oa/journal/download_wedrive_file"), dlCaptor.capture());
    JsonObject sent = GsonParser.parse(dlCaptor.getValue());
    assertEquals(sent.get("journaluuid").getAsString(), "J_1");
    assertEquals(sent.get("fileid").getAsString(), "WD_FILE_1");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void shouldRejectOverOneMonthRangeInGetRecordList() throws Exception {
    service.getRecordList(new WxCpJournalRecordListRequest()
      .setStartTime(1600000000L)
      .setEndTime(1600000000L + 32L * 24 * 60 * 60)
      .setCursor(0L)
      .setLimit(10));
  }

  @Test
  public void shouldSanitizeJournalException() throws Exception {
    when(cp.post(eq("https://api.test/cgi-bin/oa/journal/get_record_detail"), anyString()))
      .thenThrow(new WxErrorException(WxError.builder().errorCode(301065).errorMsg("secret-journal").build()));
    try {
      service.getRecordDetail("J_1");
      fail("Expected WxErrorException");
    } catch (WxErrorException e) {
      assertEquals(e.getError().getErrorCode(), 301065);
      assertFalse(e.getMessage().contains("secret-journal"));
    }
  }
}
