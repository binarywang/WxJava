package me.chanjar.weixin.cp.bean.security;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/**
 * 获取可信设备列表返回结果。
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSecurityTrustDeviceListResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 设备信息列表。 */
  @SerializedName("device_list")
  private List<WxCpSecurityTrustDeviceInfo> deviceList;

  /** 分页游标，没有更多数据时返回空。 */
  @SerializedName("next_cursor")
  private String nextCursor;
}
