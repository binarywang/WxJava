package me.chanjar.weixin.cp.bean.report;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 新增网格事件分类结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpGridCategoryResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("category_id")
  private String categoryId;
}
