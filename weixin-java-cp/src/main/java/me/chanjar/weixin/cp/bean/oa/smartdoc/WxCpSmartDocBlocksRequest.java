package me.chanjar.weixin.cp.bean.oa.smartdoc;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 添加或更新内容块。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSmartDocBlocksRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("docid")
  private String docId;

  @SerializedName("page_id")
  private String pageId;

  @SerializedName("blocks")
  private List<WxCpSmartDocBlock> blocks;
}
