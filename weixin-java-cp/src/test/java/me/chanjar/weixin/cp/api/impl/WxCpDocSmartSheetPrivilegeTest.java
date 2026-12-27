package me.chanjar.weixin.cp.api.impl;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.common.util.json.GsonParser;
import me.chanjar.weixin.cp.api.WxCpService;
import me.chanjar.weixin.cp.bean.oa.doc.*;
import me.chanjar.weixin.cp.config.WxCpConfigStorage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.Arrays;

import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class WxCpDocSmartSheetPrivilegeTest {
  private static final String ROOT = "https://api.test/cgi-bin/wedoc/smartsheet/content_priv/";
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

  @Test
  public void readsFieldAndRecordPermissions() throws WxErrorException {
    expect("get_sheet_priv", "{\"docid\":\"d\",\"type\":1}",
      "{\"errcode\":0,\"rule_list\":[{\"type\":1,\"priv_list\":[{\"sheet_id\":\"s\",\"priv\":2,"
        + "\"can_insert_record\":false,\"can_delete_record\":true,\"can_create_modify_delete_view\":true,"
        + "\"field_priv\":{\"field_range_type\":2,\"field_rule_list\":[{\"field_id\":\"f\","
        + "\"field_type\":\"FIELD_TYPE_TEXT\",\"can_edit\":false}],\"field_default_rule\":{\"can_view\":true}},"
        + "\"record_priv\":{\"record_range_type\":2,\"other_priv\":1,\"record_rule_list\":[{\"field_id\":\"f2\","
        + "\"field_type\":\"FIELD_TYPE_SELECT\",\"oper_type\":2,\"value\":[\"option\"]}]}}]}]}");
    WxCpDocSmartSheetRuleList rules = docs.smartSheetGetSheetPrivilege("d", 1, null);
    WxCpDocSmartSheetPrivilege sheet = rules.getRuleList().get(0).getPrivList().get(0);
    assertThat(sheet.getSheetId()).isEqualTo("s");
    assertThat(sheet.getPriv()).isEqualTo("2");
    assertThat(sheet.getCanInsertRecord()).isFalse();
    assertThat(sheet.getCanDeleteRecord()).isTrue();
    assertThat(sheet.getCanCreateModifyDeleteView()).isTrue();
    assertThat(sheet.getFieldPriv().getFieldRuleList().get(0).getCanEdit()).isFalse();
    assertThat(sheet.getFieldPriv().getFieldDefaultRule().getCanView()).isTrue();
    assertThat(sheet.getRecordPriv().getRecordRuleList().get(0).getValue()).containsExactly("option");
    assertThat(sheet.getRecordPriv().getOtherPriv()).isEqualTo(1);
  }

  @Test
  public void queriesExtraRulesWithNumericIds() throws WxErrorException {
    expect("get_sheet_priv", "{\"docid\":\"d\",\"type\":2,\"rule_id_list\":[4294967295]}",
      "{\"errcode\":0,\"rule_list\":[{\"type\":2,\"rule_id\":4294967295,\"name\":\"team\","
        + "\"priv_list\":[{\"sheet_id\":\"s\",\"priv\":\"4\"}]}]}");
    WxCpDocSmartSheetRuleList.Rule rule = docs.smartSheetGetSheetPrivilege("d", 2, singletonList(4294967295L))
      .getRuleList().get(0);
    assertThat(rule.getRuleId()).isEqualTo(4294967295L);
    assertThat(rule.getName()).isEqualTo("team");
    assertThat(rule.getPrivList().get(0).getPriv()).isEqualTo("4");
  }

  @Test
  public void updatesFieldsAndCreatorRuleWithoutDefaultFieldRule() throws WxErrorException {
    expect("update_sheet_priv", "{\"docid\":\"d\",\"type\":2,\"rule_id\":3,\"name\":\"team\",\"priv_list\":[{"
      + "\"sheet_id\":\"s\",\"priv\":\"2\",\"can_insert_record\":false,\"clear\":false,"
      + "\"field_priv\":{\"field_range_type\":2,\"field_rule_list\":[{\"field_id\":\"f\","
      + "\"field_type\":\"FIELD_TYPE_TEXT\",\"can_edit\":false,\"can_view\":true,\"can_insert\":true}]},"
      + "\"record_priv\":{\"record_range_type\":3,\"other_priv\":2,"
      + "\"record_rule_list\":[{\"field_id\":\"CREATED_USER\",\"oper_type\":1}]}}]}", "{\"errcode\":0}");
    WxCpDocSmartSheetPrivilege.FieldRule field = new WxCpDocSmartSheetPrivilege.FieldRule()
      .setFieldId("f").setFieldType("FIELD_TYPE_TEXT").setCanEdit(false).setCanView(true).setCanInsert(true);
    WxCpDocSmartSheetPrivilege.RecordRule creator = new WxCpDocSmartSheetPrivilege.RecordRule()
      .setFieldId("CREATED_USER").setOperType(1);
    WxCpDocSmartSheetPrivilege permission = new WxCpDocSmartSheetPrivilege().setSheetId("s").setPriv("2")
      .setCanInsertRecord(false).setClear(false)
      .setFieldPriv(new WxCpDocSmartSheetPrivilege.FieldPrivilege()
        .setFieldRangeType(2).setFieldRuleList(singletonList(field)))
      .setRecordPriv(new WxCpDocSmartSheetPrivilege.RecordPrivilege()
        .setRecordRangeType(3).setOtherPriv(2).setRecordRuleList(singletonList(creator)));
    WxCpDocSmartSheetPrivilegeRequest request = new WxCpDocSmartSheetPrivilegeRequest()
      .setDocId("d").setType(2).setRuleId(3L).setName("team").setPrivList(singletonList(permission));
    assertThat(docs.smartSheetUpdateSheetPrivilege(request).success()).isTrue();
  }

  @Test
  public void createsNamedRuleAndReturnsItsId() throws WxErrorException {
    expect("create_rule", "{\"docid\":\"d\",\"name\":\"项目组\"}", "{\"errcode\":0,\"rule_id\":4000000000}");
    assertThat(docs.smartSheetCreatePrivilegeRule("d", "项目组").getRuleId()).isEqualTo(4000000000L);
  }

  @Test
  public void changesBothMemberRanges() throws WxErrorException {
    expect("mod_rule_member", "{\"docid\":\"d\",\"rule_id\":3,\"add_member_range\":{\"userid_list\":[\"one\"]},"
      + "\"del_member_range\":{\"userid_list\":[\"two\"]}}", "{\"errcode\":0}");
    assertThat(docs.smartSheetModifyPrivilegeRuleMembers("d", 3L, singletonList("one"), singletonList("two"))
      .success()).isTrue();
  }

  @Test
  public void omitsUnusedMemberRange() throws WxErrorException {
    expect("mod_rule_member", "{\"docid\":\"d\",\"rule_id\":3,\"del_member_range\":{\"userid_list\":[\"two\"]}}",
      "{\"errcode\":0}");
    assertThat(docs.smartSheetModifyPrivilegeRuleMembers("d", 3L, null, singletonList("two")).success()).isTrue();
  }

  @Test
  public void removesRulesByNumericIdList() throws WxErrorException {
    expect("delete_rule", "{\"docid\":\"d\",\"rule_id_list\":[3,4294967295]}", "{\"errcode\":0}");
    assertThat(docs.smartSheetDeletePrivilegeRules("d", Arrays.asList(3L, 4294967295L)).success()).isTrue();
  }

  @Test(expectedExceptions = IllegalArgumentException.class)
  public void rejectsMissingIdsBeforeSending() throws WxErrorException {
    docs.smartSheetDeletePrivilegeRules("d", null);
  }
}
