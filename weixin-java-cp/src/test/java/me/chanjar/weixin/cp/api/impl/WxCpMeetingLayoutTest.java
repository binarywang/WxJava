package me.chanjar.weixin.cp.api.impl;

import java.util.Arrays;
import java.util.Collections;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingAdvancedLayout;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingBackgroundImage;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingBackgrounds;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingBasicLayout;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingLayoutTemplates;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingLayouts;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingUserLayout;
import org.testng.annotations.Test;

import static org.mockito.Mockito.when;
import static org.testng.Assert.*;

public class WxCpMeetingLayoutTest extends WxCpMeetingTestBase {

  @Test
  public void listLayoutTemplates() throws Exception {
    when(cp.get("https://api.test/custom/cgi-bin/meeting/layout/list_template", null))
      .thenReturn("{\"layout_template_list\":[{\"layout_template_id\":\"01\",\"thumbnail_url\":\"thumb\","
      + "\"picture_url\":\"pic\",\"render_rule\":\"{}\"}]}");
    WxCpMeetingLayoutTemplates.Template template = service.listLayoutTemplates().getLayoutTemplateList().get(0);
    assertEquals(template.getLayoutTemplateId(), "01");
    assertEquals(template.getPictureUrl(), "pic");
    assertEquals(template.getThumbnailUrl(), "thumb");
    assertEquals(template.getRenderRule(), "{}");
  }

  private WxCpMeetingBasicLayout basic() {
    WxCpMeetingBasicLayout.Seat seat = new WxCpMeetingBasicLayout.Seat().setGridId("01").setGridType(1)
      .setUserId("u").setNickName("甲");
    WxCpMeetingBasicLayout.Page page = new WxCpMeetingBasicLayout.Page().setLayoutTemplateId("t")
      .setUserSeatList(Collections.singletonList(seat));
    return new WxCpMeetingBasicLayout().setPageList(Collections.singletonList(page));
  }

  @Test
  public void addBasicLayouts() throws Exception {
    expect("/cgi-bin/meeting/layout/add",
      "{\"selected_layout_id\":\"01\",\"layout_list\":[{\"layout_id\":\"01\","
      + "\"page_list\":[{\"layout_template_id\":\"t\",\"user_seat_list\":[{\"grid_id\":\"01\","
      + "\"grid_type\":1,\"userid\":\"u\",\"nick_name\":\"甲\"}]}]}]}");
    WxCpMeetingLayouts result = service.addBasicLayouts("m", Collections.singletonList(basic()), 1);
    assertBody("{\"meetingid\":\"m\",\"layout_list\":[{\"page_list\":[{\"layout_template_id\":\"t\","
      + "\"user_seat_list\":[{\"grid_id\":\"01\",\"grid_type\":1,\"userid\":\"u\","
      + "\"nick_name\":\"甲\"}]}]}],\"default_layout_order\":1}");
    assertEquals(result.getSelectedLayoutId(), "01");
    assertEquals(result.getLayoutList().get(0).getPageList().get(0).getUserSeatList().get(0).getNickName(), "甲");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void addBasicLayoutsRejectsInvalidInput() throws Exception {
    service.addBasicLayouts("m", Collections.singletonList(basic()), 0);
  }

  @Test
  public void updateBasicLayout() throws Exception {
    expect("/cgi-bin/meeting/layout/update", "{\"errcode\":0}");
    service.updateBasicLayout("m", "01", basic().getPageList(), false);
    assertBody("{\"meetingid\":\"m\",\"layout_id\":\"01\",\"page_list\":[{\"layout_template_id\":\"t\","
      + "\"user_seat_list\":[{\"grid_id\":\"01\",\"grid_type\":1,\"userid\":\"u\","
      + "\"nick_name\":\"甲\"}]}],\"enable_set_default\":false}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void updateBasicLayoutRejectsInvalidInput() throws Exception {
    service.updateBasicLayout("m", "", basic().getPageList(), null);
  }

  private WxCpMeetingAdvancedLayout advanced() {
    WxCpMeetingAdvancedLayout.Polling polling = new WxCpMeetingAdvancedLayout.Polling()
      .setPollingIntervalUnit(1).setPollingInterval(5).setIgnoreUserNovideo(false).setIgnoreUserAbsence(true);
    WxCpMeetingAdvancedLayout.Seat seat = new WxCpMeetingAdvancedLayout.Seat().setGridId("02").setGridType(1)
      .setVideoType(3).setUserList(Arrays.asList(
        new WxCpMeetingAdvancedLayout.User().setTmpOpenId("x").setNickName("QQ=="),
        new WxCpMeetingAdvancedLayout.User().setUserId("u").setNickName("Qg==")));
    WxCpMeetingAdvancedLayout.Page page = new WxCpMeetingAdvancedLayout.Page().setLayoutTemplateId("t")
      .setEnablePolling(true).setPollingSetting(polling).setUserSeatList(Collections.singletonList(seat));
    return new WxCpMeetingAdvancedLayout().setLayoutName("轮询").setPageList(Collections.singletonList(page));
  }

  @Test
  public void addAdvancedLayouts() throws Exception {
    expect("/cgi-bin/meeting/advanced_layout/add",
      "{\"layout_list\":[{\"layout_name\":\"轮询\",\"page_list\":[{\"layout_template_id\":\"t\","
      + "\"enable_polling\":true,\"polling_setting\":{\"polling_interval_unit\":1,"
      + "\"polling_interval\":5,\"ignore_user_novideo\":false,\"ignore_user_absence\":true},"
      + "\"user_seat_list\":[{\"grid_id\":\"02\",\"grid_type\":1,\"video_type\":3,"
      + "\"user_list\":[{\"tmp_openid\":\"x\",\"nick_name\":\"QQ==\"},{\"userid\":\"u\","
      + "\"nick_name\":\"Qg==\"}]}]}],\"layout_id\":\"02\"}]}");
    WxCpMeetingLayouts result = service.addAdvancedLayouts("m", Collections.singletonList(advanced()));
    assertBody("{\"meetingid\":\"m\",\"layout_list\":[{\"layout_name\":\"轮询\","
      + "\"page_list\":[{\"layout_template_id\":\"t\",\"enable_polling\":true,"
      + "\"polling_setting\":{\"polling_interval_unit\":1,\"polling_interval\":5,"
      + "\"ignore_user_novideo\":false,\"ignore_user_absence\":true},"
      + "\"user_seat_list\":[{\"grid_id\":\"02\",\"grid_type\":1,\"video_type\":3,"
      + "\"user_list\":[{\"tmp_openid\":\"x\",\"nick_name\":\"QQ==\"},{\"userid\":\"u\","
      + "\"nick_name\":\"Qg==\"}]}]}]}]}");
    WxCpMeetingLayouts.Page page = result.getLayoutList().get(0).getPageList().get(0);
    assertFalse(page.getPollingSetting().getIgnoreUserNovideo());
    assertEquals(page.getUserSeatList().get(0).getUserList().get(1).getUserId(), "u");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void addAdvancedLayoutsRejectsInvalidInput() throws Exception {
    service.addAdvancedLayouts("m", Collections.nCopies(21, advanced()));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsZeroInterval() throws Exception {
    WxCpMeetingAdvancedLayout layout = advanced();
    layout.getPageList().get(0).getPollingSetting().setPollingInterval(0);
    service.addAdvancedLayouts("m", Collections.singletonList(layout));
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsSeveralUsersWithoutPolling() throws Exception {
    WxCpMeetingAdvancedLayout layout = advanced();
    layout.getPageList().get(0).setEnablePolling(false);
    service.addAdvancedLayouts("m", Collections.singletonList(layout));
  }

  @Test
  public void updateAdvancedLayout() throws Exception {
    expect("/cgi-bin/meeting/advanced_layout/update", "{\"errcode\":0}");
    service.updateAdvancedLayout("m", "02", advanced());
    assertBody("{\"layout_name\":\"轮询\",\"page_list\":[{\"layout_template_id\":\"t\","
      + "\"enable_polling\":true,\"polling_setting\":{\"polling_interval_unit\":1,"
      + "\"polling_interval\":5,\"ignore_user_novideo\":false,\"ignore_user_absence\":true},"
      + "\"user_seat_list\":[{\"grid_id\":\"02\",\"grid_type\":1,\"video_type\":3,"
      + "\"user_list\":[{\"tmp_openid\":\"x\",\"nick_name\":\"QQ==\"},{\"userid\":\"u\","
      + "\"nick_name\":\"Qg==\"}]}]}],\"meetingid\":\"m\",\"layout_id\":\"02\"}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void updateAdvancedLayoutRejectsInvalidInput() throws Exception {
    service.updateAdvancedLayout("m", "02", null);
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void updateRequiresExplicitPollingFlag() throws Exception {
    WxCpMeetingAdvancedLayout layout = advanced();
    layout.getPageList().get(0).setEnablePolling(null);
    service.updateAdvancedLayout("m", "02", layout);
  }

  @Test
  public void setDefaultLayout() throws Exception {
    expect("/cgi-bin/meeting/layout/set_default", "{\"errcode\":0}");
    service.setDefaultLayout("m", "");
    assertBody("{\"meetingid\":\"m\",\"selected_layout_id\":\"\"}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void setDefaultLayoutRejectsInvalidInput() throws Exception {
    service.setDefaultLayout("m", null);
  }

  @Test
  public void setDefaultLayoutById() throws Exception {
    expect("/cgi-bin/meeting/layout/set_default", "{\"errcode\":0}");
    service.setDefaultLayout("m", "01");
    assertBody("{\"meetingid\":\"m\",\"selected_layout_id\":\"01\"}");
  }

  @Test
  public void applyAdvancedLayout() throws Exception {
    expect("/cgi-bin/meeting/advanced_layout/apply", "{\"errcode\":0}");
    service.applyAdvancedLayout("m", "01", Collections.singletonList("x"));
    assertBody("{\"meetingid\":\"m\",\"layout_id\":\"01\",\"user_list\":[{\"tmp_openid\":\"x\"}]}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void applyAdvancedLayoutRejectsInvalidInput() throws Exception {
    service.applyAdvancedLayout("m", "", Collections.nCopies(21, "x"));
  }

  @Test
  public void applyAdvancedLayoutRestoreMeeting() throws Exception {
    expect("/cgi-bin/meeting/advanced_layout/apply", "{\"errcode\":0}");
    service.applyAdvancedLayout("m", "", null);
    assertBody("{\"meetingid\":\"m\",\"layout_id\":\"\"}");
  }

  @Test
  public void listLayouts() throws Exception {
    expect("/cgi-bin/meeting/advanced_layout/list",
      "{\"selected_layout_id\":\"02\",\"layout_list\":[{\"layout_id\":\"01\","
      + "\"page_list\":[{\"layout_template_id\":\"t\",\"user_seat_list\":[{\"grid_id\":\"01\","
      + "\"grid_type\":1,\"userid\":\"u\",\"nick_name\":\"甲\"}]}]},{\"layout_name\":\"轮询\","
      + "\"page_list\":[{\"layout_template_id\":\"t\",\"enable_polling\":true,"
      + "\"polling_setting\":{\"polling_interval_unit\":1,\"polling_interval\":5,"
      + "\"ignore_user_novideo\":false,\"ignore_user_absence\":true},"
      + "\"user_seat_list\":[{\"grid_id\":\"02\",\"grid_type\":1,\"video_type\":3,"
      + "\"user_list\":[{\"tmp_openid\":\"x\",\"nick_name\":\"QQ==\"},{\"userid\":\"u\","
      + "\"nick_name\":\"Qg==\"}]}]}],\"layout_id\":\"02\"}]}");
    WxCpMeetingLayouts result = service.listLayouts("m");
    assertBody("{\"meetingid\":\"m\"}");
    assertEquals(result.getSelectedLayoutId(), "02");
    assertEquals(result.getLayoutList().get(0).getPageList().get(0).getUserSeatList().get(0).getUserId(), "u");
    assertEquals(result.getLayoutList().get(1).getLayoutName(), "轮询");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void listLayoutsRejectsInvalidInput() throws Exception {
    service.listLayouts(null);
  }

  @Test
  public void getUserLayout() throws Exception {
    expect("/cgi-bin/meeting/advanced_layout/get_user_layout",
      "{\"selected_layout_id\":\"02\",\"layout_type\":3,"
      + "\"page_list\":[{\"layout_template_id\":\"t\",\"enable_polling\":true,"
      + "\"polling_setting\":{\"polling_interval_unit\":1,\"polling_interval\":5,"
      + "\"ignore_user_novideo\":false,\"ignore_user_absence\":true},"
      + "\"user_seat_list\":[{\"grid_id\":\"02\",\"grid_type\":1,\"video_type\":3,"
      + "\"user_list\":[{\"tmp_openid\":\"x\",\"nick_name\":\"QQ==\"},{\"userid\":\"u\","
      + "\"nick_name\":\"Qg==\"}]}]}]}");
    WxCpMeetingUserLayout result = service.getUserLayout("m", "x", 0);
    assertBody("{\"meetingid\":\"m\",\"tmp_openid\":\"x\",\"instance_id\":0}");
    assertEquals(result.getLayoutType().intValue(), 3);
    assertTrue(result.getPageList().get(0).getEnablePolling());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void getUserLayoutRejectsInvalidInput() throws Exception {
    service.getUserLayout("m", "x", -1);
  }

  @Test
  public void deleteLayouts() throws Exception {
    expect("/cgi-bin/meeting/advanced_layout/batch_delete", "{\"errcode\":0}");
    service.deleteLayouts("m", Arrays.asList("01", "02"));
    assertBody("{\"meetingid\":\"m\",\"layout_id_list\":[\"01\",\"02\"]}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void deleteLayoutsRejectsInvalidInput() throws Exception {
    service.deleteLayouts("m", Collections.nCopies(21, "01"));
  }

  @Test
  public void addBackgrounds() throws Exception {
    expect("/cgi-bin/meeting/layout/add_background",
      "{\"selected_background_id\":\"01\",\"background_list\":[{\"background_id\":\"01\","
      + "\"image_md5\":\"00000000000000000000000000000000\"}]}");
    WxCpMeetingBackgroundImage image = new WxCpMeetingBackgroundImage()
      .setImageMd5("00000000000000000000000000000000").setImageUrl("https://example.test/image.png");
    WxCpMeetingBackgrounds result = service.addBackgrounds("m", Collections.singletonList(image), 1);
    assertBody("{\"meetingid\":\"m\",\"image_list\":[{\"image_md5\":\"0000000000000000000000000000000"
      + "0\",\"image_url\":\"https://example.test/image.png\"}],\"default_image_order\":1}");
    assertEquals(result.getSelectedBackgroundId(), "01");
    assertEquals(result.getBackgroundList().get(0).getImageMd5(), image.getImageMd5());
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void addBackgroundsRejectsInvalidInput() throws Exception {
    service.addBackgrounds("m", Collections.nCopies(8, new WxCpMeetingBackgroundImage()), null);
  }

  @Test
  public void setDefaultBackground() throws Exception {
    expect("/cgi-bin/meeting/layout/set_default_background", "{\"errcode\":0}");
    service.setDefaultBackground("m", "");
    assertBody("{\"meetingid\":\"m\",\"selected_background_id\":\"\"}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void setDefaultBackgroundRejectsInvalidInput() throws Exception {
    service.setDefaultBackground("m", null);
  }

  @Test
  public void setDefaultBackgroundById() throws Exception {
    expect("/cgi-bin/meeting/layout/set_default_background", "{\"errcode\":0}");
    service.setDefaultBackground("m", "01");
    assertBody("{\"meetingid\":\"m\",\"selected_background_id\":\"01\"}");
  }

  @Test
  public void listBackgrounds() throws Exception {
    expect("/cgi-bin/meeting/layout/list_background",
      "{\"selected_background_id\":\"01\",\"background_list\":[{\"background_id\":\"01\","
      + "\"image_md5\":\"00000000000000000000000000000000\"}]}");
    WxCpMeetingBackgrounds result = service.listBackgrounds("m");
    assertBody("{\"meetingid\":\"m\"}");
    assertEquals(result.getBackgroundList().get(0).getBackgroundId(), "01");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void listBackgroundsRejectsInvalidInput() throws Exception {
    service.listBackgrounds("");
  }

  @Test
  public void deleteBackground() throws Exception {
    expect("/cgi-bin/meeting/layout/delete_background", "{\"errcode\":0}");
    service.deleteBackground("m", "01");
    assertBody("{\"meetingid\":\"m\",\"background_id\":\"01\"}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void deleteBackgroundRejectsInvalidInput() throws Exception {
    service.deleteBackground("m", "");
  }

  @Test
  public void restoreBeforeDeletingSelectedBackground() throws Exception {
    expect("/cgi-bin/meeting/layout/list_background", "{\"selected_background_id\":\"01\"}");
    String selected = service.listBackgrounds("m").getSelectedBackgroundId();
    expect("/cgi-bin/meeting/layout/set_default_background", "{\"errcode\":0}");
    service.setDefaultBackground("m", "");
    assertEquals(body.get("selected_background_id").getAsString(), "");
    expect("/cgi-bin/meeting/layout/delete_background", "{\"errcode\":0}");
    service.deleteBackground("m", selected);
    assertEquals(body.get("background_id").getAsString(), "01");
  }

  @Test
  public void deleteBackgrounds() throws Exception {
    expect("/cgi-bin/meeting/layout/batch_delete_background", "{\"errcode\":0}");
    service.deleteBackgrounds("m", Arrays.asList("01", "02"));
    assertBody("{\"meetingid\":\"m\",\"background_id_list\":[\"01\",\"02\"]}");
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void deleteBackgroundsRejectsInvalidInput() throws Exception {
    service.deleteBackgrounds("m", Collections.singletonList(""));
  }
}
