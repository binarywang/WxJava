package cn.binarywang.wx.miniapp.bean.analysis;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** JavaScript 错误列表查询。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaJsErrorListRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 起始日期，yyyy-MM-dd。 */
  @SerializedName("startTime")
  private String startTime;

  /** 结束日期，yyyy-MM-dd。 */
  @SerializedName("endTime")
  private String endTime;

  /** 0全部、1业务代码、2插件、3系统框架。 */
  @SerializedName("errType")
  private String errType;

  /** 小程序版本，0表示全部。 */
  @SerializedName("appVersion")
  private String appVersion;

  @SerializedName("openid")
  private String openId;

  @SerializedName("keyword")
  private String keyword;

  /** uv或pv。 */
  @SerializedName("orderby")
  private String orderBy;

  /** 1降序、2升序。 */
  @SerializedName("desc")
  private String desc;

  @SerializedName("offset")
  private Integer offset;

  /** 最大30。 */
  @SerializedName("limit")
  private Integer limit;
}
