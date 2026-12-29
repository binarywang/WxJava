package cn.binarywang.wx.miniapp.bean.cloud;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 云开发查询短信记录请求（2 个月内的短信记录）。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cloudbase/others/api_describesmsrecords.html">查询短信记录</a>
 * <br>说明：HTTPS 请求示例使用 {@code PostData} 包装，SDK 出站时自动按官方示例封装为 {@code {"PostData": ...}}。
 */
@Getter
@Setter
@EqualsAndHashCode
@Accessors(chain = true)
public class WxCloudDescribeSmsRecordsRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 环境 ID（传 null 时默认使用配置中的云环境 ID）。 */
  @SerializedName("EnvId")
  private String envId;

  /** 开始日期，例如：2021-01-01。 */
  @SerializedName("StartDate")
  private String startDate;

  /** 结束日期，例如：2021-01-07。 */
  @SerializedName("EndDate")
  private String endDate;

  /** 电话号码。 */
  @SerializedName("Mobile")
  private String mobile;

  /** 查询 ID。 */
  @SerializedName("QueryId")
  private String queryId;

  /** 页码（从 1 开始）。 */
  @SerializedName("PageNumber")
  private Integer pageNumber;

  /** 每页条目数。 */
  @SerializedName("PageSize")
  private Integer pageSize;
}
