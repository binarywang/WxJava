package me.chanjar.weixin.cp.bean.oa.smartdoc;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.util.List;

/** 智能文档内容块列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSmartDocBlocksResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("blocks")
  private List<WxCpSmartDocBlock> blocks;

  /** 是否还有下一批。 */
  @SerializedName("has_more")
  private Boolean hasMore;

  /** 下一批的起始位置。 */
  @SerializedName("next_start")
  private Integer nextStart;
}
