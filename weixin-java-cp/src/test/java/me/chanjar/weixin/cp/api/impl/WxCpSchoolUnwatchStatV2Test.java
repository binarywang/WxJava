package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.school.WxCpSchoolUnwatchStatV2;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class WxCpSchoolUnwatchStatV2Test {
  private final String url = "https://api.test/custom/cgi-bin/school/living/get_unwatch_stat_v2";
  private WxCpService cp;
  private WxCpSchoolServiceImpl service;

  @BeforeMethod
  public void setUp() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl("/cgi-bin/school/living/get_unwatch_stat_v2")).thenReturn(url);
    service = new WxCpSchoolServiceImpl(cp);
  }

  @Test
  public void readsTwoPagesAndKeepsParentsSeparate() throws Exception {
    when(cp.post(eq(url), anyString())).thenReturn(
      "{\"errcode\":0,\"has_more\":1,\"next_cursor\":\"001\","
      + "\"stat_info\":{\"students\":[{\"student_userid\":\"s\",\"partyids\":[11,"
      + "12]}],\"parents\":[{\"student_userid\":\"s\",\"parent_userid\":\"p\","
      + "\"partyids\":[11]}]}}",
      "{\"errcode\":0,\"has_more\":0,\"next_cursor\":\"002\","
      + "\"stat_info\":{\"students\":[],\"parents\":[]}}");
    WxCpSchoolUnwatchStatV2 first = service.getUnwatchStatV2("live", null);
    assertEquals(first.getHasMore().intValue(), 1);
    assertEquals(first.getNextCursor(), "001");
    WxCpSchoolUnwatchStatV2.StatInfo stat = first.getStatInfo();
    assertEquals(stat.getStudents().get(0).getPartyIds().get(1).longValue(), 12L);
    assertEquals(stat.getParents().get(0).getStudentUserId(), "s");
    assertEquals(stat.getParents().get(0).getParentUserId(), "p");
    WxCpSchoolUnwatchStatV2 last = service.getUnwatchStatV2("live", first.getNextCursor());
    assertEquals(last.getHasMore().intValue(), 0);
    assertTrue(last.getStatInfo().getStudents().isEmpty());
    verify(cp).post(url, "{\"livingid\":\"live\"}");
    verify(cp).post(url, "{\"livingid\":\"live\",\"next_cursor\":\"001\"}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsMissingLivingId() throws Exception {
    service.getUnwatchStatV2(" ", "0");
  }
}
