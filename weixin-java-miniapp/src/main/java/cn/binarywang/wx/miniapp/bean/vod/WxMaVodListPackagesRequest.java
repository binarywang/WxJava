package cn.binarywang.wx.miniapp.bean.vod;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 查询流量包明细的请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaVodListPackagesRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 状态筛选。0 为全部，1 为有效，2 为无效，3 为过期。 */
  private Integer status;

  /** 分页偏移。 */
  private Integer offset;

  /** 分页大小，最大 100。 */
  private Integer limit;

  /** 0 为通用流量（默认），1 为定向流量。 */
  @SerializedName("query_type")
  private Integer queryType;
}
