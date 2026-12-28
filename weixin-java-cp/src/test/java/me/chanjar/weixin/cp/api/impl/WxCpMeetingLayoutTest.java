package me.chanjar.weixin.cp.api.impl;

import java.util.Arrays;
import java.util.Collections;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingBasicLayout;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingLayoutTemplates;
import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingLayouts;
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
}
