package me.chanjar.weixin.cp.bean.hr;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 人事助手-更新员工花名册信息请求.
 * 官方文档：https://developer.work.weixin.qq.com/document/path/99133
 *
 * @author WxJava
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString(exclude = {"userid", "updateItems", "insertItems"})
public class WxCpHrUpdateStaffInfoRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 需要更新花名册信息的员工的 userid.
   */
  @SerializedName("userid")
  private String userid;

  /**
   * 需要更新、增加或清空单个字段的内容.
   */
  @SerializedName("update_items")
  private List<FieldUpdateItem> updateItems;

  /**
   * 可重复字段组中需要整组删除的字段组.
   */
  @SerializedName("remove_items")
  private List<GroupRemoveItem> removeItems;

  /**
   * 可重复字段组中需要增加一组字段的字段组.
   */
  @SerializedName("insert_items")
  private List<GroupInsertItem> insertItems;

  /**
   * 序列化为 JSON.
   *
   * @return JSON 字符串
   */
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 单个字段更新/插入项.
   */
  @Getter
  @Setter
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @EqualsAndHashCode
  @ToString(exclude = {"valueString", "valueMobile"})
  public static class FieldUpdateItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 字段 ID.
     */
    @SerializedName("fieldid")
    private Integer fieldId;

    /**
     * 可重复组中的字段下标，非可重复组填 0.
     */
    @SerializedName("sub_idx")
    private Integer subIdx;

    /**
     * 字符串值.
     */
    @SerializedName("value_string")
    private String valueString;

    /**
     * 64 位非负整数值.
     */
    @SerializedName("value_uint64")
    private Long valueUint64;

    /**
     * 32 位非负整数值.
     */
    @SerializedName("value_uint32")
    private Long valueUint32;

    /**
     * 64 位整数值.
     */
    @SerializedName("value_int64")
    private Long valueInt64;

    /**
     * 电话号码值.
     */
    @SerializedName("value_mobile")
    private WxCpHrEmployeeFieldData.MobileValue valueMobile;
  }

  /**
   * 删除可重复字段组项.
   */
  @Getter
  @Setter
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @EqualsAndHashCode
  @ToString
  public static class GroupRemoveItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 需要删除的字段组类型：1-教育经历 2-工作经历 3-家庭成员 4-紧急联系人 5-合同信息.
     */
    @SerializedName("group_type")
    private Integer groupType;

    /**
     * 需要删除的是第几组字段.
     */
    @SerializedName("sub_idx")
    private Integer subIdx;
  }

  /**
   * 增加可重复字段组项.
   */
  @Getter
  @Setter
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @EqualsAndHashCode
  @ToString(exclude = "item")
  public static class GroupInsertItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 需要增加的字段组类型：1-教育经历 2-工作经历 3-家庭成员 4-紧急联系人 5-合同信息.
     */
    @SerializedName("group_type")
    private Integer groupType;

    /**
     * 需要增加的字段内容列表.
     */
    @SerializedName("item")
    private List<FieldUpdateItem> item;
  }
}
