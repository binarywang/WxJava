package cn.binarywang.wx.miniapp.bean.analysis;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 小程序耗时数据查询。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaPerformanceRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 1启动总耗时、2下载耗时、3初次渲染耗时。 */
  @SerializedName("cost_time_type")
  private Integer costTimeType;

  /** 起始时间戳（秒）。 */
  @SerializedName("default_start_time")
  private Long defaultStartTime;

  /** 结束时间戳（秒）。 */
  @SerializedName("default_end_time")
  private Long defaultEndTime;

  /** 平台。 */
  @SerializedName("device")
  private String device;

  /** 是否下载代码包，仅启动总耗时生效。 */
  @SerializedName("is_download_code")
  private String isDownloadCode;

  /** 访问来源，启动和下载耗时生效。 */
  @SerializedName("scene")
  private String scene;

  /** 网络环境，仅下载耗时生效。 */
  @SerializedName("networktype")
  private String networkType;
}
