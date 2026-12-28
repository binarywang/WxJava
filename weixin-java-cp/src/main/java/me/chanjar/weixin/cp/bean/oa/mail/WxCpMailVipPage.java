package me.chanjar.weixin.cp.bean.oa.mail;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.util.List;

/** 已分配邮箱高级功能的可见成员。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMailVipPage extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 请按此标志决定是否继续翻页。 */
  @SerializedName("has_more")
  private Boolean hasMore;

  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName("userid_list")
  private List<String> userIdList;
}
