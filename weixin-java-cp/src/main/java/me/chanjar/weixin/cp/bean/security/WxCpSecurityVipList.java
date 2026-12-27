package me.chanjar.weixin.cp.bean.security;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.util.List;

/** 安全管理高级功能账号列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSecurityVipList extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("has_more")
  private Boolean hasMore;

  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName("userid_list")
  private List<String> userIdList;
}
