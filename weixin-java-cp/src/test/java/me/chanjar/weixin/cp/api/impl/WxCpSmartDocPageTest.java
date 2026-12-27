package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.bean.oa.smartdoc.*;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class WxCpSmartDocPageTest extends WxCpSmartDocTestBase {

  @Test
  public void addPage() throws Exception {
    expect("add_page", "{\"docid\":\"doc\",\"info\":{\"title\":\"标题\",\"parent_id\":\"root\",\"layout_mode\":3}}",
      "{\"errcode\":0,\"info\":{\"page_id\":\"page\",\"layout_mode\":3}}");
    WxCpSmartDocPage info = new WxCpSmartDocPage().setTitle("标题").setParentId("root").setLayoutMode(3);
    WxCpSmartDocPage page = docs.addPage("doc", info).getInfo();
    assertThat(page.getPageId()).isEqualTo("page");
    assertThat(page.getLayoutMode()).isEqualTo(3);
  }

  @Test
  public void movePageToEnd() throws Exception {
    expect("update_page", "{\"docid\":\"doc\",\"info\":{\"page_id\":\"p\",\"after_id\":\"\"}}",
      "{\"errcode\":0,\"info\":{\"title\":\"old\"}}");
    WxCpSmartDocPage info = new WxCpSmartDocPage().setPageId("p").setAfterId("");
    assertThat(docs.updatePage("doc", info).getInfo().getTitle()).isEqualTo("old");
  }

  @Test
  public void deletePage() throws Exception {
    expect("delete_page", "{\"docid\":\"doc\",\"page_id\":\"p\"}",
      "{\"errcode\":0}");
    assertThat(docs.deletePage("doc", "p").success()).isTrue();
  }

  @Test
  public void getPageHierarchy() throws Exception {
    expect("get_page_hierarchy", "{\"docid\":\"doc\"}",
      "{\"errcode\":0,\"pages\":[{\"page_id\":\"p\",\"parent_id\":\"root\"}]}");
    assertThat(docs.getPageHierarchy("doc").getPages().get(0).getParentId()).isEqualTo("root");
  }
}
