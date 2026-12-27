package me.chanjar.weixin.channel.bean.voucher;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import me.chanjar.weixin.channel.bean.base.WxChannelBaseResponse;

/** 团购优惠的线上和草稿详情。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LocalProductDetailResponse extends WxChannelBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 仅在请求线上数据且商品曾经上架时返回。 */
  @JsonProperty("online_data")
  private ProductDetail onlineData;
  /** 仅在请求草稿数据时返回。 */
  @JsonProperty("draft_data")
  private ProductDetail draftData;

  /** 商品详情。 */
  @Data
  @EqualsAndHashCode(callSuper = true)
  @ToString(onlyExplicitlyIncluded = true)
  public static class ProductDetail extends LocalProductFields {
    private static final long serialVersionUID = 1L;

    @JsonProperty("product_id")
    private String productId;
    @JsonProperty("draft_status")
    private Integer draftStatus;
    @JsonProperty("online_status")
    private Integer onlineStatus;
    @JsonProperty("audit_result")
    private AuditResult auditResult;
    @JsonProperty("product_qua_infos")
    private List<Qualification<String>> productQuaInfos;
    private List<SkuDetail> skus;
  }

  /** 售卖单元详情。 */
  @Data
  @EqualsAndHashCode(callSuper = true)
  public static class SkuDetail extends LocalProductSku {
    private static final long serialVersionUID = 1L;

    @JsonProperty("stock_num")
    private Long stockNum;
  }

  /** 商品审核结果。 */
  @Data
  public static class AuditResult implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 1 等待审核，2 审核失败，3 审核成功。 */
    @JsonProperty("audit_status")
    private Integer auditStatus;
    @ToString.Exclude
    @JsonProperty("audit_reason")
    private String auditReason;
  }
}
