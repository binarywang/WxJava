package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.bean.oa.smartdoc.*;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class WxCpSmartDocExportTest extends WxCpSmartDocTestBase {

  @Test
  public void exportPage() throws Exception {
    expect("export_task", "{\"docid\":\"d\",\"page_id\":\"p\",\"content_type\":1}",
      "{\"errcode\":0,\"task_id\":\"t\"}");
    assertThat(docs.exportTask("d", "p").getTaskId()).isEqualTo("t");
  }

  @Test
  public void exportDocument() throws Exception {
    expect("export_task", "{\"docid\":\"d\",\"content_type\":1}",
      "{\"errcode\":0,\"task_id\":\"t\"}");
    assertThat(docs.exportTask("d", null).getTaskId()).isEqualTo("t");
  }

  @Test
  public void pending() throws Exception {
    expect("get_export_result", "{\"task_id\":\"t\"}",
      "{\"errcode\":0,\"task_done\":false}");
    WxCpSmartDocExportResult result = docs.getExportResult("t");
    assertThat(result.getTaskDone()).isFalse();
    assertThat(result.getContent()).isNull();
  }

  @Test
  public void done() throws Exception {
    expect("get_export_result", "{\"task_id\":\"t\"}",
      "{\"errcode\":0,\"task_done\":true,\"content\":\"# 标题\\n正文\"}");
    WxCpSmartDocExportResult result = docs.getExportResult("t");
    assertThat(result.getTaskDone()).isTrue();
    assertThat(result.getContent()).isEqualTo("# 标题\n正文");
  }
}
