package me.chanjar.weixin.cp.bean.oa.smartdoc;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 智能文档内容块。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSmartDocBlock implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 更新时必填。 */
  @SerializedName("id")
  private String id;

  /** 添加时必填，例如BLOCK_TYPE_TEXT。 */
  @SerializedName("type")
  private String type;

  /** 内容块文本。 */
  @SerializedName("title")
  private String title;

  /** 部分更新和查询示例使用此字段。 */
  @SerializedName("content")
  private String content;

  @SerializedName("parent_id")
  private String parentId;

  @SerializedName("after_id")
  private String afterId;

  @SerializedName("children")
  private List<String> children;

  @SerializedName("props")
  private WxCpSmartDocBlockProps props;
}
