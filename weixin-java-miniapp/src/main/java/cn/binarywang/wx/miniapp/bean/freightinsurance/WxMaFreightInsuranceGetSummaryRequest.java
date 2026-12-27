package cn.binarywang.wx.miniapp.bean.freightinsurance;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 拉取理赔摘要请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaFreightInsuranceGetSummaryRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填，秒级时间戳。 */
  @SerializedName("begin_time")
  private Long beginTime;

  /** 必填，秒级时间戳。 */
  @SerializedName("end_time")
  private Long endTime;
}
