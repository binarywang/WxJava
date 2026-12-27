package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.bean.oa.smartdoc.*;
import org.testng.annotations.Test;

import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;

public class WxCpSmartDocPublishTest extends WxCpSmartDocTestBase {

  @Test
  public void publish() throws Exception {
    expect("publish", "{\"docid\":\"d\",\"publish_range\":4,\"auth_list\":[{\"type\":1,\"userid\":\"user\"}]}",
      "{\"errcode\":0,\"share_code\":\"share\",\"publish_url\":\"url\",\"version\":4000000000,"
      + "\"publish_time\":1800000000,\"publish_doc_title\":\"公告\"}");
    WxCpSmartDocPublishRequest.Member member = new WxCpSmartDocPublishRequest.Member().setType(1).setUserId("user");
    WxCpSmartDocPublishResult result = docs.publish(new WxCpSmartDocPublishRequest()
      .setDocId("d").setPublishRange(4).setAuthList(singletonList(member)));
    assertThat(result.getPublishUrl()).isEqualTo("url");
    assertThat(result.getShareCode()).isEqualTo("share");
    assertThat(result.getVersion()).isEqualTo(4000000000L);
    assertThat(result.getPublishTime()).isEqualTo(1800000000L);
    assertThat(result.getPublishDocTitle()).isEqualTo("公告");
  }

  @Test
  public void cancelPublish() throws Exception {
    expect("cancel_publish", "{\"docid\":\"d\"}",
      "{\"errcode\":0}");
    assertThat(docs.cancelPublish("d").success()).isTrue();
  }

  @Test
  public void publishSetting() throws Exception {
    expect("publish_setting", "{\"docid\":\"d\",\"publish_range\":4,\"auth_list\":[{\"type\":2,\"departmentid\":4000000000}]}",
      "{\"errcode\":0}");
    WxCpSmartDocPublishRequest.Member department = new WxCpSmartDocPublishRequest.Member()
      .setType(2).setDepartmentId(4000000000L);
    assertThat(docs.publishSetting(new WxCpSmartDocPublishRequest()
      .setDocId("d").setPublishRange(4).setAuthList(singletonList(department))).success()).isTrue();
  }
}
