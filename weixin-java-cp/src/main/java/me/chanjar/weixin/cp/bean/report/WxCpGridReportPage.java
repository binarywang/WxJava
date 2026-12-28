package me.chanjar.weixin.cp.bean.report;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.util.List;

/** 上报工单列表。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpGridReportPage extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 空字符串表示最后一页。 */
  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName("order_list")
  private List<WxCpGridReportOrder> orderList;
}
