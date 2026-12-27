package me.chanjar.weixin.cp.bean.oa.doc;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/** 智能表格字段编组请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpDocSmartSheetFieldGroupRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 文档ID */
  @SerializedName("docid")
  private String docId;

  /** 子表ID */
  @SerializedName("sheet_id")
  private String sheetId;

  /** 更新时必填 */
  @SerializedName("field_group_id")
  private String fieldGroupId;

  /** 添加时必填，同一子表内不可重名 */
  @SerializedName("name")
  private String name;

  /** 编组内容，最多150个字段 */
  @SerializedName("children")
  private List<WxCpDocSmartSheetFieldGroup.Child> children;

  /** 待删除的编组ID列表 */
  @SerializedName("field_group_ids")
  private List<String> fieldGroupIds;

  /** 查询偏移量，初始为0 */
  @SerializedName("offset")
  private Long offset;

  /** 每页数量 */
  @SerializedName("limit")
  private Integer limit;

  /**
   * 序列化请求。
   *
   * @return 请求 JSON
   */
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
