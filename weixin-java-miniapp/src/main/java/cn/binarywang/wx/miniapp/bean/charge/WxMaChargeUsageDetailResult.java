package cn.binarywang.wx.miniapp.bean.charge;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 小程序购买资源包的用量情况响应。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/charge/api_getusagedetail.html">查询购买资源包的用量情况</a>
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaChargeUsageDetailResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 累计用量（64位数字字符串），用于资源包类商品。 */
  @SerializedName("effectiveUse")
  private String effectiveUse;

  /** 资源总量（64位数字字符串），用于资源包类商品（已废弃）。 */
  @SerializedName("effectiveAll")
  private String effectiveAll;

  /** 资源可用总量（64位数字字符串），用于资源包类商品。 */
  @SerializedName("all")
  private String all;

  /** 订阅开始时间戳（单位：秒），用于订阅类商品。 */
  @SerializedName("startServiceTime")
  private Long startServiceTime;

  /** 订阅结束时间戳（单位：秒），用于订阅类商品。 */
  @SerializedName("endServiceTime")
  private Long endServiceTime;

  /** 用量详情列表总数。 */
  @SerializedName("total")
  private Integer total;

  /** 用量详情列表。 */
  @SerializedName("detailList")
  private List<UsageDetail> detailList;

  /** 资源包用量详情条目。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class UsageDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 资源包 ID。 */
    @SerializedName("pkgId")
    private String pkgId;

    /** 资源包状态：1-生效中，2-未生效，3-已失效。 */
    @SerializedName("status")
    private Integer status;

    /** 额度有效期开始时间戳（单位：秒）。 */
    @SerializedName("startTime")
    private Long startTime;

    /** 额度有效期结束时间戳（单位：秒）。 */
    @SerializedName("endTime")
    private Long endTime;

    /** 额度容量（64位数字字符串）。 */
    @SerializedName("all")
    private String all;

    /** 使用额度（64位数字字符串）。 */
    @SerializedName("used")
    private String used;

    /** 额度来源的商品 SPU ID（64位数字字符串）。 */
    @SerializedName("spuId")
    private String spuId;

    /** 额度来源的商品 SKU ID（64位数字字符串）。 */
    @SerializedName("skuId")
    private String skuId;

    /** 额度来源：1-体验额度，2-付费购买，3-服务商分配，4/5-其他。 */
    @SerializedName("source")
    private Integer source;
  }
}
