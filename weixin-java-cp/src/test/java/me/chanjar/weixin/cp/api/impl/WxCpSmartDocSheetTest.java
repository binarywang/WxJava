package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.bean.oa.smartdoc.*;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class WxCpSmartDocSheetTest extends WxCpSmartDocTestBase {

  @Test
  public void getSmartSheetInfo() throws Exception {
    expect("get_smartsheet_info", "{\"docid\":\"d\"}",
      "{\"errcode\":0,\"ss_docid\":\"source\"}");
    assertThat(docs.getSmartSheetInfo("d").getSsDocId()).isEqualTo("source");
  }

  @Test
  public void addSmartSheet() throws Exception {
    expect("add_smartsheet", "{\"docid\":\"d\",\"info\":{\"title\":\"进度\",\"after_id\":\"b\"}}",
      "{\"errcode\":0,\"info\":{\"block_id\":\"b1\",\"sheet_id\":\"s\",\"ss_docid\":\"source\"}}");
    WxCpSmartDocSheet info = new WxCpSmartDocSheet().setTitle("进度").setAfterId("b");
    WxCpSmartDocSheetResult.Info added = docs.addSmartSheet("d", info).getInfo();
    assertThat(added.getBlockId()).isEqualTo("b1");
    assertThat(added.getSheetId()).isEqualTo("s");
    assertThat(added.getSsDocId()).isEqualTo("source");
  }

  @Test
  public void deleteSmartSheet() throws Exception {
    expect("delete_smartsheet", "{\"docid\":\"d\",\"block_id\":\"b\"}",
      "{\"errcode\":0}");
    assertThat(docs.deleteSmartSheet("d", "b").success()).isTrue();
  }

  @Test
  public void updateSmartSheet() throws Exception {
    expect("update_smartsheet", "{\"docid\":\"d\",\"info\":{\"block_id\":\"b\",\"after_id\":\"\"}}",
      "{\"errcode\":0,\"info\":{\"block_id\":\"b\",\"title\":\"进度\"}}");
    WxCpSmartDocSheet info = new WxCpSmartDocSheet().setBlockId("b").setAfterId("");
    assertThat(docs.updateSmartSheet("d", info).getInfo().getTitle()).isEqualTo("进度");
  }
}
