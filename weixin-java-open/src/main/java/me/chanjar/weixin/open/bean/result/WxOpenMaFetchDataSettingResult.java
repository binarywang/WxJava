package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 数据预拉取和周期性更新配置。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxOpenMaFetchDataSettingResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /** 是否开启预拉取。 */
  @SerializedName("is_pre_fetch_open")
  private Boolean isPreFetchOpen;

  /** 0开发者服务器，1云函数。 */
  @SerializedName("pre_fetch_type")
  private Integer preFetchType;

  /** 下载地址。 */
  @SerializedName("pre_fetch_url")
  private String preFetchUrl;

  /** 环境ID。 */
  @SerializedName("pre_env")
  private String preEnv;

  /** 函数名。 */
  @SerializedName("pre_function_name")
  private String preFunctionName;

  /** 是否开启周期性更新。 */
  @SerializedName("is_period_fetch_open")
  private Boolean isPeriodFetchOpen;

  /** 0开发者服务器，1云函数。 */
  @SerializedName("period_fetch_type")
  private Integer periodFetchType;

  /** 下载地址。 */
  @SerializedName("period_fetch_url")
  private String periodFetchUrl;

  /** 环境ID。 */
  @SerializedName("period_env")
  private String periodEnv;

  /** 函数名。 */
  @SerializedName("period_function_name")
  private String periodFunctionName;
}
