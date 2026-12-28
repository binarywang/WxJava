package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.bean.oa.meeting.WxCpMeetingLayoutTemplates;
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
}
