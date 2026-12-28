package me.chanjar.weixin.cp.bean.report;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 上报工单详情。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpGridReportDetail extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("order_info")
  private WxCpGridReportOrder orderInfo;
}
