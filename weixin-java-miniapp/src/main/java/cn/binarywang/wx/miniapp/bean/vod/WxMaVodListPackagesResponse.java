package cn.binarywang.wx.miniapp.bean.vod;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 查询流量包明细的响应。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaVodListPackagesResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 符合条件的流量包总数。 */
  @SerializedName("total_count")
  private Long totalCount;

  /** 流量包明细。 */
  @SerializedName("package_list")
  private List<PackageInfo> packageList;

  /** 流量包的使用情况。 */
  @Data
  public static class PackageInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 有效期起始时间戳。 */
    @SerializedName("start_time")
    private Long startTime;

    /** 有效期截止时间戳。 */
    @SerializedName("end_time")
    private Long endTime;

    /** 已消耗流量，单位为 MB。 */
    private BigDecimal used;

    /** 总流量，单位为 MB，1 GB 等于 1000 MB。 */
    private BigDecimal all;

    /** 订单号，微信也可能以 JSON 数字返回。 */
    @SerializedName("order_id")
    private String orderId;

    /** 流量包状态。 */
    private Integer status;

    /** 失效标记。 */
    @SerializedName("is_deleted")
    private Integer isDeleted;

    /** 流量包编号。 */
    @SerializedName("package_id")
    private String packageId;
  }
}
