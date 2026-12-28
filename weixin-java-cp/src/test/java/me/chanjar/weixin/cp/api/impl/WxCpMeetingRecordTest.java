package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRecordFile;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRecordFiles;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRecordQuery;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRecordSharing;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRecordStatistics;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingRecordings;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingTranscript;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingTranscriptParagraphs;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingTranscriptSearch;
import org.testng.annotations.Test;

import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doThrow;
import static org.testng.Assert.*;

public class WxCpMeetingRecordTest extends WxCpMeetingTestBase {

  @Test
  public void listRecordings() throws Exception {
    expect("/cgi-bin/meeting/record/list", "{\"has_more\":true,\"next_cursor\":\"next\","
      + "\"record_meetings\":[{\"meeting_record_id\":\"02\",\"meetingid\":\"01\","
      + "\"meeting_code\":\"003\",\"host_user_id\":\"u\",\"meeting_start_time\":1700000000123,"
      + "\"state\":3,\"record_files\":[{\"record_file_id\":\"03\",\"record_size\":4000000000,"
      + "\"sharing_expire\":1700000000999,\"allow_download\":false,\"required_same_corp\":true}]}]}");
    WxCpMeetingRecordQuery query = new WxCpMeetingRecordQuery().setMeetingCode("003")
      .setStartTime(1L).setEndTime(1L + 31 * 86400L).setLimit(20).setCursor("page");
    WxCpMeetingRecordings result = service.listRecordings(query);
    assertBody("{\"meeting_code\":\"003\",\"start_time\":1,\"end_time\":2678401,\"cursor\":\"page\","
      + "\"limit\":20}");
    assertTrue(result.getHasMore());
    assertEquals(result.getNextCursor(), "next");
    WxCpMeetingRecordings.Recording recording = result.getRecordList().get(0);
    assertEquals(recording.getMeetingRecordId(), "02");
    assertEquals(recording.getMeetingStartTime().longValue(), 1700000000123L);
    assertEquals(recording.getHostUserId(), "u");
    WxCpMeetingRecordings.FileInfo file = recording.getRecordFileList().get(0);
    assertEquals(file.getRecordFileId(), "03");
    assertEquals(file.getRecordSize().longValue(), 4000000000L);
    assertEquals(file.getSharingExpire().longValue(), 1700000000999L);
    assertFalse(file.getAllowDownload());
  }

  @Test
  public void listRecordingsByCreator() throws Exception {
    expect("/cgi-bin/meeting/record/list", "{\"record_list\":[{\"state\":1},{\"state\":3,"
      + "\"record_file_list\":[{\"record_file_id\":\"file\"}]}]}");
    WxCpMeetingRecordQuery query = new WxCpMeetingRecordQuery().setUserId("u").setStartTime(1L).setEndTime(2L);
    WxCpMeetingRecordings result = service.listRecordings(query);
    assertBody("{\"userid\":\"u\",\"start_time\":1,\"end_time\":2}");
    assertNull(result.getRecordList().get(0).getRecordFileList());
    assertEquals(result.getRecordList().get(1).getRecordFileList().get(0).getRecordFileId(), "file");
    service.listRecordings(query.setUserId(null).setMeetingId("01"));
    assertEquals(body.get("meetingid").getAsString(), "01");
    assertFalse(body.has("userid"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsRecordConflictingIds() throws Exception {
    service.listRecordings(new WxCpMeetingRecordQuery().setStartTime(1L).setEndTime(2L)
      .setMeetingId("01").setUserId("u").setMeetingCode("01"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsRecordMonthRange() throws Exception {
    service.listRecordings(new WxCpMeetingRecordQuery().setStartTime(1L).setEndTime(2L)
      .setMeetingId("01").setEndTime(31 * 86400L + 2));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsRecordLargePage() throws Exception {
    service.listRecordings(new WxCpMeetingRecordQuery().setStartTime(1L).setEndTime(2L)
      .setMeetingId("01").setLimit(21));
  }

  @Test
  public void getRecordStatistics() throws Exception {
    expect("/cgi-bin/meeting/record/get_statistics",
      "{\"summaries\":[{\"date\":\"2026-02-01\",\"view_count\":3,\"download_count\":0}]}");
    WxCpMeetingRecordStatistics result = service.getRecordStatistics("02", "01", 1L, 2L);
    assertBody("{\"meetingid\":\"01\",\"meeting_record_id\":\"02\",\"start_time\":1,\"end_time\":2}");
    assertEquals(result.getSummaries().get(0).getDate(), "2026-02-01");
    assertEquals(result.getSummaries().get(0).getDownloadCount().intValue(), 0);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getRecordStatisticsRejectsInvalidInput() throws Exception {
    service.getRecordStatistics(" ", null, null, null);
  }

  @Test
  public void getRecordStatisticsWithDefaultPeriod() throws Exception {
    expect("/cgi-bin/meeting/record/get_statistics",
      "{\"summaries\":{\"date\":\"2026-02-01\",\"view_count\":3,\"download_count\":0}}");
    WxCpMeetingRecordStatistics result = service.getRecordStatistics("02", null, null, null);
    assertBody("{\"meeting_record_id\":\"02\"}");
    assertEquals(result.getSummaries().get(0).getViewCount().intValue(), 3);
  }

  @Test
  public void updateRecordSharing() throws Exception {
    expect("/cgi-bin/meeting/record/update_sharing_config", "{\"errcode\":0}");
    WxCpMeetingRecordSharing config = new WxCpMeetingRecordSharing().setEnableSharing(true)
      .setSharingAuthType(2).setEnablePassword(true).setPassword("sample").setAllowDownload(false)
      .setEnableSharingExpire(true).setSharingExpire(1700000000123L);
    service.updateRecordSharing("01", "02", config);
    assertBody("{\"meetingid\":\"01\",\"meeting_record_id\":\"02\","
      + "\"sharing_config\":{\"enable_sharing\":true,\"sharing_auth_type\":2,"
      + "\"enable_password\":true,\"password\":\"sample\",\"allow_download\":false,"
      + "\"enable_sharing_expire\":true,\"sharing_expire\":1700000000123}}");
  }

  @Test
  public void updateRecordSharingDisable() throws Exception {
    expect("/cgi-bin/meeting/record/update_sharing_config", "{\"errcode\":0}");
    service.updateRecordSharing("01", "02", new WxCpMeetingRecordSharing().setEnableSharing(false));
    assertBody("{\"meetingid\":\"01\",\"meeting_record_id\":\"02\","
      + "\"sharing_config\":{\"enable_sharing\":false}}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsDisabledSharingSettings() throws Exception {
    service.updateRecordSharing("01", "02", new WxCpMeetingRecordSharing()
      .setEnableSharing(false).setAllowDownload(true));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsPasswordSharingSettings() throws Exception {
    service.updateRecordSharing("01", "02", new WxCpMeetingRecordSharing()
      .setEnablePassword(true));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsUnexpectedPasswordSharingSettings() throws Exception {
    service.updateRecordSharing("01", "02", new WxCpMeetingRecordSharing()
      .setEnablePassword(false).setPassword("sample"));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsMissingExpirySharingSettings() throws Exception {
    service.updateRecordSharing("01", "02", new WxCpMeetingRecordSharing()
      .setEnableSharingExpire(true));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsUnexpectedExpirySharingSettings() throws Exception {
    service.updateRecordSharing("01", "02", new WxCpMeetingRecordSharing()
      .setEnableSharingExpire(false).setSharingExpire(1L));
  }

  @Test
  public void deleteRecording() throws Exception {
    expect("/cgi-bin/meeting/record/delete", "{\"errcode\":0}");
    service.deleteRecording("01", "02");
    assertBody("{\"meetingid\":\"01\",\"meeting_record_id\":\"02\"}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void deleteRecordingRejectsInvalidInput() throws Exception {
    service.deleteRecording("01", " ");
  }

  @Test
  public void propagatesRecordingDeletionErrors() throws Exception {
    WxErrorException error = new WxErrorException("test");
    doThrow(error).when(cp).post(anyString(), anyString());
    try {
      service.deleteRecording("01", "02");
      fail("应传递接口异常");
    } catch (WxErrorException actual) {
      assertSame(actual, error);
    }
  }

  @Test
  public void deleteRecordFile() throws Exception {
    expect("/cgi-bin/meeting/record/delete_file", "{\"errcode\":0}");
    service.deleteRecordFile("01", "03");
    assertBody("{\"meetingid\":\"01\",\"record_file_id\":\"03\"}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void deleteRecordFileRejectsInvalidInput() throws Exception {
    service.deleteRecordFile("01", null);
  }

  @Test
  public void getRecordFile() throws Exception {
    expect("/cgi-bin/meeting/record/get_file",
      "{\"record_file_id\":\"03\",\"view_address\":\"https://example.test/view\","
      + "\"download_address\":\"https://example.test/video\","
      + "\"download_address_file_type\":\"mp4\","
      + "\"audio_address\":\"https://example.test/audio\",\"audio_address_file_type\":\"m4a\","
      + "\"meetingid\":\"01\",\"meeting_code\":\"002\",\"record_name\":\"file\","
      + "\"meeting_summary\":{\"download_address\":\"https://example.test/summary\","
      + "\"file_type\":\"pdf\"},\"ai_meeting_transcripts\":[{\"file_type\":\"txt\","
      + "\"download_address\":\"https://example.test/ai\"}],\"meeting_record_name\":\"record\","
      + "\"start_time\":1700000000123,\"end_time\":1700000000999}");
    WxCpMeetingRecordFile result = service.getRecordFile("01", "03");
    assertBody("{\"meetingid\":\"01\",\"record_file_id\":\"03\"}");
    assertEquals(result.getRecordName(), "file");
    assertEquals(result.getMeetingRecordName(), "record");
    assertEquals(result.getStartTime().longValue(), 1700000000123L);
    assertEquals(result.getMeetingSummary().get(0).getFileType(), "pdf");
    assertEquals(result.getAiMeetingTranscripts().get(0).getDownloadAddress(), "https://example.test/ai");
    assertEquals(result.getAudioAddressFileType(), "m4a");
    assertEquals(result.getDownloadAddress(), "https://example.test/video");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getRecordFileRejectsInvalidInput() throws Exception {
    service.getRecordFile("01", "");
  }

  @Test
  public void getRecordFileWithSummaryList() throws Exception {
    expect("/cgi-bin/meeting/record/get_file",
      "{\"meeting_summary\":[{\"download_address\":\"https://example.test/summary\","
      + "\"file_type\":\"pdf\"},{\"download_address\":\"https://example.test/summary\","
      + "\"file_type\":\"pdf\"}]}");
    WxCpMeetingRecordFile result = service.getRecordFile("01", "03");
    assertBody("{\"meetingid\":\"01\",\"record_file_id\":\"03\"}");
    assertEquals(result.getMeetingSummary().size(), 2);
  }

  @Test
  public void getRecordFileList() throws Exception {
    expect("/cgi-bin/meeting/record/get_file_list",
      "{\"meetingid\":\"01\",\"meeting_record_id\":\"02\",\"meeting_code\":\"002\",\"title\":\"周会\","
      + "\"record_files\":[{\"record_file_id\":\"03\","
      + "\"view_address\":\"https://example.test/view\","
      + "\"download_address\":\"https://example.test/video\","
      + "\"download_address_file_type\":\"mp4\","
      + "\"audio_address\":\"https://example.test/audio\",\"audio_address_file_type\":\"m4a\","
      + "\"meeting_summary\":[{\"download_address\":\"https://example.test/summary\","
      + "\"file_type\":\"pdf\"}]}]}");
    WxCpMeetingRecordFiles result = service.getRecordFileList("01", "02");
    assertBody("{\"meetingid\":\"01\",\"meeting_record_id\":\"02\"}");
    assertEquals(result.getMeetingRecordId(), "02");
    assertEquals(result.getMeetingCode(), "002");
    WxCpMeetingRecordFiles.FileInfo file = result.getRecordFiles().get(0);
    assertEquals(file.getRecordFileId(), "03");
    assertEquals(file.getViewAddress(), "https://example.test/view");
    assertEquals(file.getAudioAddress(), "https://example.test/audio");
    assertEquals(file.getMeetingSummary().get(0).getDownloadAddress(), "https://example.test/summary");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getRecordFileListRejectsInvalidInput() throws Exception {
    service.getRecordFileList("", "02");
  }

  @Test
  public void getTranscriptParagraphs() throws Exception {
    expect("/cgi-bin/meeting/record/transcript/get_paragraph_list",
      "{\"audio_detect\":0,\"paragraphs\":[{\"pid\":\"001\",\"start_time\":0,\"end_time\":2345}]}");
    WxCpMeetingTranscriptParagraphs result = service.getTranscriptParagraphs("01", "03");
    assertBody("{\"meetingid\":\"01\",\"record_file_id\":\"03\"}");
    assertEquals(result.getAudioDetect().intValue(), 0);
    assertEquals(result.getParagraphs().get(0).getPid(), "001");
    assertEquals(result.getParagraphs().get(0).getEndTime().longValue(), 2345L);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getTranscriptParagraphsRejectsInvalidInput() throws Exception {
    service.getTranscriptParagraphs("01", null);
  }

  @Test
  public void getTranscriptDetail() throws Exception {
    expect("/cgi-bin/meeting/record/transcript/get_detail",
      "{\"has_more\":true,\"transcripts\":{\"paragraphs\":[{\"pid\":\"001\",\"start_time\":0,"
      + "\"end_time\":2000,\"speaker_info\":{\"userid\":\"u\"},\"sentences\":[{\"sid\":\"002\","
      + "\"start_time\":123,\"end_time\":1000,\"words\":[{\"wid\":\"003\",\"start_time\":123,"
      + "\"end_time\":456,\"text\":\"会议\"}]}]}],\"keywords\":[\"周会\"],\"audio_detect\":1}}");
    WxCpMeetingTranscript result = service.getTranscriptDetail("01", "03", "001", 1);
    assertBody("{\"meetingid\":\"01\",\"record_file_id\":\"03\",\"pid\":\"001\",\"limit\":1}");
    assertTrue(result.getHasMore());
    assertEquals(result.getTranscripts().getKeywords().get(0), "周会");
    WxCpMeetingTranscript.Paragraph paragraph = result.getTranscripts().getParagraphs().get(0);
    assertEquals(paragraph.getPid(), "001");
    assertEquals(paragraph.getSpeakerInfo().getUserId(), "u");
    assertEquals(paragraph.getSentences().get(0).getSid(), "002");
    WxCpMeetingTranscript.Word word = paragraph.getSentences().get(0).getWords().get(0);
    assertEquals(word.getWid(), "003");
    assertEquals(word.getText(), "会议");
    assertEquals(word.getStartTime().longValue(), 123L);
    service.getTranscriptDetail("01", "03", null, null);
    assertEquals(body.entrySet().size(), 2);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getTranscriptDetailRejectsInvalidInput() throws Exception {
    service.getTranscriptDetail("01", "03", "001", 0);
  }

  @Test
  public void searchTranscript() throws Exception {
    expect("/cgi-bin/meeting/record/transcript/search",
      "{\"hits\":[{\"pid\":\"001\",\"sid\":\"002\",\"offset\":0,\"length\":2}],"
      + "\"timelines\":[{\"pid\":\"001\",\"sid\":\"002\",\"start_time\":456}]}");
    WxCpMeetingTranscriptSearch result = service.searchTranscript("01", "03", "会议");
    assertBody("{\"meetingid\":\"01\",\"record_file_id\":\"03\",\"text\":\"会议\"}");
    assertEquals(result.getHits().get(0).getPid(), "001");
    assertEquals(result.getHits().get(0).getOffset().intValue(), 0);
    assertEquals(result.getHits().get(0).getLength().intValue(), 2);
    assertEquals(result.getTimelines().get(0).getSid(), "002");
    assertEquals(result.getTimelines().get(0).getStartTime().longValue(), 456L);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void searchTranscriptRejectsInvalidInput() throws Exception {
    service.searchTranscript("01", "03", " ");
  }
}
