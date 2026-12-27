package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.cp.bean.oa.smartdoc.*;
import org.testng.annotations.Test;

import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;

public class WxCpSmartDocBlockTest extends WxCpSmartDocTestBase {

  @Test
  public void addBlocks() throws Exception {
    expect("add_blocks", "{\"docid\":\"d\",\"page_id\":\"p\",\"blocks\":[{\"type\":\"BLOCK_TYPE_TEXT\",\"title\":\"标题\","
      + "\"props\":{\"text_props\":{\"text_align\":1}}}]}",
      "{\"errcode\":0,\"blocks\":[{\"id\":\"b\",\"title\":\"标题\",\"children\":[\"c\"]}]}");
    WxCpSmartDocBlockProps props = new WxCpSmartDocBlockProps()
      .setTextProps(new WxCpSmartDocBlockProps.Text().setTextAlign(1));
    WxCpSmartDocBlock block = new WxCpSmartDocBlock().setType("BLOCK_TYPE_TEXT").setTitle("标题").setProps(props);
    WxCpSmartDocBlock added = docs.addBlocks(new WxCpSmartDocBlocksRequest()
      .setDocId("d").setPageId("p").setBlocks(singletonList(block))).getBlocks().get(0);
    assertThat(added.getId()).isEqualTo("b");
    assertThat(added.getChildren()).containsExactly("c");
  }

  @Test
  public void updateBlocks() throws Exception {
    expect("update_blocks", "{\"docid\":\"d\",\"page_id\":\"p\",\"blocks\":[{\"id\":\"b\",\"content\":\"x\","
      + "\"props\":{\"todo_props\":{\"checked\":false}}}]}",
      "{\"errcode\":0,\"blocks\":[{\"id\":\"b\",\"title\":\"x\"}]}");
    WxCpSmartDocBlock block = new WxCpSmartDocBlock().setId("b").setContent("x")
      .setProps(new WxCpSmartDocBlockProps().setTodoProps(new WxCpSmartDocBlockProps.Todo().setChecked(false)));
    WxCpSmartDocBlocksRequest request = new WxCpSmartDocBlocksRequest()
      .setDocId("d").setPageId("p").setBlocks(singletonList(block));
    assertThat(docs.updateBlocks(request).getBlocks().get(0).getTitle()).isEqualTo("x");
  }

  @Test
  public void deleteBlocks() throws Exception {
    expect("delete_blocks", "{\"docid\":\"d\",\"page_id\":\"p\",\"ids\":[\"b\"]}",
      "{\"errcode\":0}");
    assertThat(docs.deleteBlocks("d", "p", singletonList("b")).success()).isTrue();
  }

  @Test
  public void getBlockList() throws Exception {
    expect("get_block_list", "{\"docid\":\"d\",\"page_id\":\"p\",\"ids\":[\"b\"],\"start\":0,\"limit\":200}",
      "{\"errcode\":0,\"blocks\":[{\"content\":\"x\","
      + "\"props\":{\"table_props\":{\"cell_positions\":[{\"end_cell\":{\"row\":2,\"column\":4}}]}}}],"
      + "\"has_more\":\"true\",\"next_start\":201}");
    WxCpSmartDocBlocksResult result = docs.getBlockList(new WxCpSmartDocBlockListRequest()
      .setDocId("d").setPageId("p").setIds(singletonList("b")).setStart(0).setLimit(200));
    assertThat(result.getHasMore()).isTrue();
    assertThat(result.getNextStart()).isEqualTo(201);
    WxCpSmartDocBlock block = result.getBlocks().get(0);
    assertThat(block.getContent()).isEqualTo("x");
    assertThat(block.getProps().getTableProps().getCellPositions().get(0).getEndCell().getColumn()).isEqualTo(4);
  }
}
