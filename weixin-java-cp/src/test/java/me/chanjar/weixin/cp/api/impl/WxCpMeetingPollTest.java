package me.chanjar.weixin.cp.api.impl;

import java.util.Arrays;
import java.util.Collections;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingPollDetail;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingPollResult;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingPollTheme;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingPollThemeResult;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingPolls;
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

  @Test
  public void listPolls() throws Exception {
    expect("/cgi-bin/meeting/poll/get_poll_list",
      "{\"polls_theme_info\":[{\"poll_theme_id\":\"001\",\"polls_info\":[{\"poll_id\":\"002\","
      + "\"poll_topic\":\"主题\",\"status\":1,\"is_anony\":0,\"is_shared\":1}]}]}");
    WxCpMeetingPolls result = service.listPolls("m", "u", 1);
    assertBody("{\"meetingid\":\"m\",\"operator_userid\":\"u\",\"instance_id\":1}");
    WxCpMeetingPolls.Theme theme = result.getPollsThemeInfo().get(0);
    assertEquals(theme.getPollThemeId(), "001");
    assertEquals(theme.getPollsInfo().get(0).getPollId(), "002");
    assertEquals(theme.getPollsInfo().get(0).getStatus().intValue(), 1);
    assertEquals(theme.getPollsInfo().get(0).getIsShared().intValue(), 1);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void listPollsRejectsInvalidInput() throws Exception {
    service.listPolls("m", " ", 1);
  }

  @Test
  public void getPollTheme() throws Exception {
    expect("/cgi-bin/meeting/poll/get_theme_info", "{\"poll_topic\":\"决定\",\"poll_desc\":\"说明\",\"is_anony\":0,"
      + "\"poll_question_data\":[{\"question_desc\":\"选项\",\"question_type\":0,"
      + "\"option_info\":[{\"option_desc\":\"甲\"}]}]}");
    WxCpMeetingPollDetail result = service.getPollTheme(null, "u", 1, "001");
    assertBody("{\"operator_userid\":\"u\",\"instance_id\":1,\"poll_theme_id\":\"001\"}");
    assertEquals(result.getPollTopic(), "决定");
    assertEquals(result.getPollQuestionData().get(0).getOptionInfo().get(0).getOptionDesc(), "甲");
    assertNull(result.getVoteTotalNum());
    service.getPollTheme("m", "u", 1, "001");
    assertEquals(body.get("meetingid").getAsString(), "m");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getPollThemeRejectsInvalidInput() throws Exception {
    service.getPollTheme("m", "u", 1, null);
  }

  @Test
  public void getPollDetail() throws Exception {
    expect("/cgi-bin/meeting/poll/get_poll_detail",
      "{\"poll_topic\":\"决定\",\"poll_desc\":\"说明\",\"is_anony\":0,\"poll_theme_id\":\"001\","
      + "\"status\":2,\"is_shared\":1,\"vote_total_num\":4,"
      + "\"poll_question_data\":[{\"question_id\":\"003\",\"question_desc\":\"选项\","
      + "\"question_type\":1,\"option_info\":[{\"option_id\":1,\"option_desc\":\"甲\","
      + "\"option_num\":3,\"rate\":75,\"option_user\":[{\"userid\":\"v\",\"tmp_openid\":\"t\"},"
      + "{\"tmp_openid\":\"t2\"}]}]}]}");
    WxCpMeetingPollDetail result = service.getPollDetail("m", "u", 1, "002");
    assertBody("{\"meetingid\":\"m\",\"operator_userid\":\"u\",\"instance_id\":1,\"poll_id\":\"002\"}");
    assertEquals(result.getVoteTotalNum().intValue(), 4);
    assertEquals(result.getPollThemeId(), "001");
    WxCpMeetingPollDetail.Question question = result.getPollQuestionData().get(0);
    assertEquals(question.getQuestionId(), "003");
    WxCpMeetingPollDetail.Option option = question.getOptionInfo().get(0);
    assertEquals(option.getOptionNum().intValue(), 3);
    assertEquals(option.getRate().intValue(), 75);
    assertEquals(option.getOptionUser().get(0).getUserId(), "v");
    assertNull(option.getOptionUser().get(1).getUserId());
    assertEquals(option.getOptionUser().get(1).getTmpOpenId(), "t2");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getPollDetailRejectsInvalidInput() throws Exception {
    service.getPollDetail("m", "u", 1, "");
  }

  @Test
  public void deletePollByTheme() throws Exception {
    expect("/cgi-bin/meeting/poll/delete", "{\"errcode\":0}");
    service.deletePoll("m", "u", 1, "001", null);
    assertBody("{\"meetingid\":\"m\",\"operator_userid\":\"u\",\"instance_id\":1,\"poll_theme_id\":\"001\"}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void deletePollRejectsInvalidInput() throws Exception {
    service.deletePoll("m", "u", 1, "001", "002");
  }

  @Test
  public void deletePollByInstance() throws Exception {
    expect("/cgi-bin/meeting/poll/delete", "{\"errcode\":0}");
    service.deletePoll("m", "u", 1, null, "002");
    assertBody("{\"meetingid\":\"m\",\"operator_userid\":\"u\",\"instance_id\":1,\"poll_id\":\"002\"}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void deletePollRequiresTarget() throws Exception {
    service.deletePoll("m", "u", 1, null, null);
  }

  @Test
  public void startPoll() throws Exception {
    expect("/cgi-bin/meeting/poll/start", "{\"poll_id\":\"002\"}");
    WxCpMeetingPollResult result = service.startPoll("m", "u", 1, "001");
    assertBody("{\"meetingid\":\"m\",\"operator_userid\":\"u\",\"instance_id\":1,\"poll_theme_id\":\"001\"}");
    assertEquals(result.getPollId(), "002");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void startPollRejectsInvalidInput() throws Exception {
    service.startPoll("m", "u", 1, null);
  }

  @Test
  public void finishPoll() throws Exception {
    expect("/cgi-bin/meeting/poll/finish", "{\"errcode\":0}");
    service.finishPoll("m", "u", 1, "001", "002");
    assertBody("{\"meetingid\":\"m\",\"operator_userid\":\"u\",\"instance_id\":1,\"poll_theme_id\":\"001\","
      + "\"poll_id\":\"002\"}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void finishPollRejectsInvalidInput() throws Exception {
    service.finishPoll("m", "u", 1, "001", "");
  }

  @Test
  public void createsStartsAndFinishesPollUsingBothIds() throws Exception {
    expect("/cgi-bin/meeting/poll/create_theme", "{\"poll_theme_id\":\"theme\"}");
    String themeId = service.createPollTheme("m", "u", 1, theme()).getPollThemeId();
    expect("/cgi-bin/meeting/poll/start", "{\"poll_id\":\"instance\"}");
    String pollId = service.startPoll("m", "u", 1, themeId).getPollId();
    assertEquals(body.get("poll_theme_id").getAsString(), "theme");
    expect("/cgi-bin/meeting/poll/finish", "{\"errcode\":0}");
    service.finishPoll("m", "u", 1, themeId, pollId);
    assertEquals(body.get("poll_theme_id").getAsString(), "theme");
    assertEquals(body.get("poll_id").getAsString(), "instance");
  }
}
