package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpOaWeDocService;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.oa.doc.*;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class WxCpDocSmartSheetFieldGroupTest {
  private static final String ROOT = "https://api.test/cgi-bin/wedoc/smartsheet/";
  private WxCpService cp;
  private WxCpOaWeDocServiceImpl docs;

  @BeforeMethod
  public void init() {
    cp = mock(WxCpService.class);
    WxCpConfigStorage config = mock(WxCpConfigStorage.class);
    when(cp.getWxCpConfigStorage()).thenReturn(config);
    when(config.getApiUrl(anyString())).thenAnswer(call -> "https://api.test" + call.getArgument(0));
    docs = new WxCpOaWeDocServiceImpl(cp);
  }

  private void expect(String path, String body, String result) throws WxErrorException {
    when(cp.post(eq(ROOT + path), anyString())).thenAnswer(call -> {
      assertThat(GsonParser.parse(call.<String>getArgument(1))).isEqualTo(GsonParser.parse(body));
      return result;
    });
  }

  private WxCpDocSmartSheetFieldGroupRequest request() {
    return new WxCpDocSmartSheetFieldGroupRequest().setDocId("d").setSheetId("s");
  }

  @Test
  public void add() throws WxErrorException {
    expect("add_field_group", "{\"docid\":\"d\",\"sheet_id\":\"s\",\"name\":\"组一\",\"children\":[{\"field_id\":\"f\"}]}",
      "{\"errcode\":0,\"field_group\":{\"field_group_id\":\"g\",\"children\":[{\"field_id\":\"f\"}]}}");
    WxCpDocSmartSheetFieldGroup group = docs.smartSheetAddFieldGroup(request().setName("组一")
      .setChildren(singletonList(new WxCpDocSmartSheetFieldGroup.Child().setFieldId("f")))).getFieldGroup();
    assertThat(group.getFieldGroupId()).isEqualTo("g");
    assertThat(group.getChildren().get(0).getFieldId()).isEqualTo("f");
  }

  @Test
  public void renameWithoutChangingChildren() throws WxErrorException {
    expect("update_field_group", "{\"docid\":\"d\",\"sheet_id\":\"s\",\"field_group_id\":\"g\",\"name\":\"组二\"}",
      "{\"errcode\":0,\"field_group\":{\"field_group_id\":\"g\",\"name\":\"组二\"}}");
    WxCpDocSmartSheetFieldGroupResult result =
      docs.smartSheetUpdateFieldGroup(request().setFieldGroupId("g").setName("组二"));
    assertThat(result.getFieldGroup().getName()).isEqualTo("组二");
  }

  @Test
  public void list() throws WxErrorException {
    expect("get_field_groups", "{\"docid\":\"d\",\"sheet_id\":\"s\",\"offset\":0,\"limit\":1}",
      "{\"errcode\":0,\"field_groups\":[{\"field_group_id\":\"g\"}],\"total\":2,\"has_more\":true,\"next\":1}");
    WxCpDocSmartSheetFieldGroupResult result = docs.smartSheetGetFieldGroups(request().setOffset(0L).setLimit(1));
    assertThat(result.getFieldGroups().get(0).getFieldGroupId()).isEqualTo("g");
    assertThat(result.getTotal()).isEqualTo(2L);
    assertThat(result.getHasMore()).isTrue();
    assertThat(result.getNext()).isEqualTo(1L);
  }

  @Test
  public void delete() throws WxErrorException {
    expect("delete_field_groups", "{\"docid\":\"d\",\"sheet_id\":\"s\",\"field_group_ids\":[\"g1\",\"g2\"]}",
      "{\"errcode\":0}");
    assertThat(docs.smartSheetDeleteFieldGroups(request()
      .setFieldGroupIds(java.util.Arrays.asList("g1", "g2"))).success()).isTrue();
  }

  @Test
  public void keepsFieldGroupsOptionalForCustomImplementations() throws Exception {
    assertThat(WxCpOaWeDocService.class.getMethod(
      "smartSheetAddFieldGroup", WxCpDocSmartSheetFieldGroupRequest.class).isDefault()).isTrue();
    assertThat(WxCpOaWeDocService.class.getMethod(
      "smartSheetDeleteFieldGroups", WxCpDocSmartSheetFieldGroupRequest.class).isDefault()).isTrue();
    assertThat(WxCpOaWeDocService.class.getMethod(
      "smartSheetUpdateFieldGroup", WxCpDocSmartSheetFieldGroupRequest.class).isDefault()).isTrue();
    assertThat(WxCpOaWeDocService.class.getMethod(
      "smartSheetGetFieldGroups", WxCpDocSmartSheetFieldGroupRequest.class).isDefault()).isTrue();
  }
}
