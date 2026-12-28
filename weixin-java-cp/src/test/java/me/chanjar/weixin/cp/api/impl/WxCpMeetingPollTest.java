package me.chanjar.weixin.cp.api.impl;

import java.util.Arrays;
import java.util.Collections;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingPollTheme;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingPollThemeResult;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

public class WxCpMeetingPollTest extends WxCpMeetingTestBase {

  private WxCpMeetingPollTheme theme() {
    WxCpMeetingPollTheme.Question question = new WxCpMeetingPollTheme.Question()
      .setQuestionType(0).setQuestionDesc("选项").setPollOption(Arrays.asList("甲", "乙"));
    return new WxCpMeetingPollTheme().setPollTopic("决定").setPollDesc("说明").setIsAnony(0)
      .setPollQuestions(Collections.singletonList(question));
  }

  @Test
  public void createPollTheme() throws Exception {
    expect("/cgi-bin/meeting/poll/create_theme", "{\"poll_theme_id\":\"001\"}");
    WxCpMeetingPollThemeResult result = service.createPollTheme("m", "u", 1, theme());
    assertBody("{\"meetingid\":\"m\",\"operator_userid\":\"u\",\"instance_id\":1,\"poll_topic\":\"决定\","
      + "\"poll_desc\":\"说明\",\"is_anony\":0,\"poll_questions\":[{\"question_desc\":\"选项\","
      + "\"question_type\":0,\"poll_option\":[\"甲\",\"乙\"]}]}");
    assertEquals(result.getPollThemeId(), "001");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void createPollThemeRejectsInvalidInput() throws Exception {
    service.createPollTheme("m", "u", 1, theme().setPollTopic(" "));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsSingleOption() throws Exception {
    WxCpMeetingPollTheme theme = theme();
    theme.getPollQuestions().get(0).setPollOption(Collections.singletonList("甲"));
    service.createPollTheme("m", "u", 1, theme);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void checksQuestionCount() throws Exception {
    WxCpMeetingPollTheme theme = theme();
    theme.setPollQuestions(Collections.nCopies(11, theme.getPollQuestions().get(0)));
    service.createPollTheme("m", "u", 1, theme);
  }

  @Test
  public void updatePollTheme() throws Exception {
    expect("/cgi-bin/meeting/poll/update_theme", "{\"errcode\":0}");
    service.updatePollTheme("m", "u", 1, "001", theme());
    assertBody("{\"meetingid\":\"m\",\"operator_userid\":\"u\",\"instance_id\":1,\"poll_topic\":\"决定\","
      + "\"poll_desc\":\"说明\",\"is_anony\":0,\"poll_questions\":[{\"question_desc\":\"选项\","
      + "\"question_type\":0,\"poll_option\":[\"甲\",\"乙\"]}],\"poll_theme_id\":\"001\"}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void updatePollThemeRejectsInvalidInput() throws Exception {
    service.updatePollTheme("m", "u", 1, " ", theme());
  }
}
