package me.chanjar.weixin.cp.bean.report;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.util.List;

/** 网格变更结果，请同时检查无效成员列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpGridResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 添加成功时返回的网格ID。 */
  @SerializedName("grid_id")
  private String gridId;

  /** 不合法的成员userid。 */
  @SerializedName("invalid_userids")
  private List<String> invalidUserIds;
}
