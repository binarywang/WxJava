package me.chanjar.weixin.cp.bean.oa.smartdoc;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 智能文档中的数据表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSmartDocSheet implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 更新时必填。 */
  @SerializedName("block_id")
  private String blockId;

  @SerializedName("title")
  private String title;

  /** 仅支持数据表的块ID，更新时空字符串移到最后。 */
  @SerializedName("after_id")
  private String afterId;
}
