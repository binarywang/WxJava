package me.chanjar.weixin.cp.bean.oa.doc;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.util.List;

/** 智能表格字段编组结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpDocSmartSheetFieldGroupResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("field_group")
  private WxCpDocSmartSheetFieldGroup fieldGroup;

  @SerializedName("field_groups")
  private List<WxCpDocSmartSheetFieldGroup> fieldGroups;

  @SerializedName("total")
  private Long total;

  @SerializedName("has_more")
  private Boolean hasMore;

  /** 下一页偏移量 */
  @SerializedName("next")
  private Long next;

  /**
   * 解析微信响应。
   *
   * @param json 响应 JSON
   * @return 智能表格字段编组结果
   */
  public static WxCpDocSmartSheetFieldGroupResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpDocSmartSheetFieldGroupResult.class);
  }
}
