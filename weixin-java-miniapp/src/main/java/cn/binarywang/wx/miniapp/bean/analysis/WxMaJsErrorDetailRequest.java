package cn.binarywang.wx.miniapp.bean.analysis;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** JavaScript 错误详情查询。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaJsErrorDetailRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 起始日期，yyyy-MM-dd。 */
  @SerializedName("startTime")
  private String startTime;

  /** 结束日期，yyyy-MM-dd。 */
  @SerializedName("endTime")
  private String endTime;

  @SerializedName("errorMsgMd5")
  private String errorMsgMd5;

  @SerializedName("errorStackMd5")
  private String errorStackMd5;

  /** 小程序版本，0表示全部。 */
  @SerializedName("appVersion")
  private String appVersion;

  /** 基础库版本，0表示全部。 */
  @SerializedName("sdkVersion")
  private String sdkVersion;

  /** 0全部、1安卓、2苹果、3其他。 */
  @SerializedName("osName")
  private String osName;

  /** 客户端版本，0表示全部。 */
  @SerializedName("clientVersion")
  private String clientVersion;

  @SerializedName("openid")
  private String openId;

  @SerializedName("offset")
  private Integer offset;

  @SerializedName("limit")
  private Integer limit;

  /** 0升序、1降序。 */
  @SerializedName("desc")
  private String desc;
}
