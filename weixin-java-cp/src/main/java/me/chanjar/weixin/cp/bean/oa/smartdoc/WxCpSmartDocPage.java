package me.chanjar.weixin.cp.bean.oa.smartdoc;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 智能文档页面。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSmartDocPage implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 更新时必填。 */
  @SerializedName("page_id")
  private String pageId;

  @SerializedName("title")
  private String title;

  /** 根页面的父页面ID为空。 */
  @SerializedName("parent_id")
  private String parentId;

  /** 排序参照页面，添加时空串表示最前，更新时空串表示最后。 */
  @SerializedName("after_id")
  private String afterId;

  /** 1默认，2纸张，3全宽。 */
  @SerializedName("layout_mode")
  private Integer layoutMode;
}
