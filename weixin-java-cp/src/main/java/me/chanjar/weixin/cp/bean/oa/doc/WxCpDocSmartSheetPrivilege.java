package me.chanjar.weixin.cp.bean.oa.doc;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 子表内容权限。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpDocSmartSheetPrivilege implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 子表ID。 */
  @SerializedName("sheet_id")
  private String sheetId;

  /** 1全部权限，2可编辑，3仅浏览，4无权限。 */
  @SerializedName("priv")
  private String priv;

  /** 仅可编辑时有效。 */
  @SerializedName("can_insert_record")
  private Boolean canInsertRecord;

  /** 仅可编辑时有效。 */
  @SerializedName("can_delete_record")
  private Boolean canDeleteRecord;

  /** 是否可以管理视图。 */
  @SerializedName("can_create_modify_delete_view")
  private Boolean canCreateModifyDeleteView;

  @SerializedName("field_priv")
  private FieldPrivilege fieldPriv;

  /** priv为2或3时必填。 */
  @SerializedName("record_priv")
  private RecordPrivilege recordPriv;

  /** 清除设置并恢复默认权限。 */
  @SerializedName("clear")
  private Boolean clear;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class FieldPrivilege implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 1全部字段，2部分字段。 */
    @SerializedName("field_range_type")
    private Integer fieldRangeType;

    @SerializedName("field_rule_list")
    private List<FieldRule> fieldRuleList;

    /** 全员规则必填，成员额外规则不可指定。 */
    @SerializedName("field_default_rule")
    private DefaultRule fieldDefaultRule;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class FieldRule implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("field_id")
    private String fieldId;

    @SerializedName("field_type")
    private String fieldType;

    @SerializedName("can_edit")
    private Boolean canEdit;

    /** 是否允许首次提交。 */
    @SerializedName("can_insert")
    private Boolean canInsert;

    @SerializedName("can_view")
    private Boolean canView;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class DefaultRule implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("can_edit")
    private Boolean canEdit;

    @SerializedName("can_insert")
    private Boolean canInsert;

    @SerializedName("can_view")
    private Boolean canView;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class RecordPrivilege implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 1全部记录，2满足任一条件，3满足全部条件。 */
    @SerializedName("record_range_type")
    private Integer recordRangeType;

    @SerializedName("record_rule_list")
    private List<RecordRule> recordRuleList;

    /** 不满足条件时，1不可编辑，2不可查看。 */
    @SerializedName("other_priv")
    private Integer otherPriv;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class RecordRule implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 人员、单选、多选字段ID或CREATED_USER。 */
    @SerializedName("field_id")
    private String fieldId;

    /** 记录创建者不填，其余必填。 */
    @SerializedName("field_type")
    private String fieldType;

    /** 1包含自己，2包含，3不包含，4等于，5不等于，6为空，7非空。 */
    @SerializedName("oper_type")
    private Integer operType;

    /** 单选或多选的选项ID。 */
    @SerializedName("value")
    private List<String> value;
  }
}
