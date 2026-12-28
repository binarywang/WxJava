package me.chanjar.weixin.cp.bean.oa.wedrive;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.util.List;

/** 微盘高级功能账号分页结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpWeDriveVipPage extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 是否还有下一页，以该字段判断是否继续拉取。 */
  @SerializedName("has_more")
  private Boolean hasMore;

  /** 下一页游标。 */
  @SerializedName("next_cursor")
  private String nextCursor;

  /** 应用可见范围内的账号成员ID。 */
  @SerializedName("userid_list")
  private List<String> userIdList;
}
