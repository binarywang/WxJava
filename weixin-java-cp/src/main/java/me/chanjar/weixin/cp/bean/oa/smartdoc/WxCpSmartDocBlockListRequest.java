package me.chanjar.weixin.cp.bean.oa.smartdoc;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 查询指定页面的内容块。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSmartDocBlockListRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("docid")
  private String docId;

  @SerializedName("page_id")
  private String pageId;

  /** 可选，限定查询的内容块。 */
  @SerializedName("ids")
  private List<String> ids;

  /** 起始位置，最小为0。 */
  @SerializedName("start")
  private Integer start;

  /** 每批最多200条，默认200条。 */
  @SerializedName("limit")
  private Integer limit;
}
