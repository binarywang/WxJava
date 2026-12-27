package com.binarywang.wxjava.store.bean.league.product;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/** 商品推广带货者分页结果。 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(onlyExplicitlyIncluded = true)
public class PromotionTalentListResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 总数。 */
  @JsonProperty("total_num")
  private Long totalNum;
  /** 是否还有下一页。 */
  @JsonProperty("continue_flag")
  private Boolean continueFlag;
  private List<PromotionTalent> list;

  /** 带货者的推广关系。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class PromotionTalent implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("base_talent_info")
    private TalentInfo baseTalentInfo;
    @JsonProperty("commission_info")
    private CommissionInfo commissionInfo;
    /** 1 推广中，4 已移除，10 已拉黑。 */
    @JsonProperty("talent_relation_status")
    private Integer talentRelationStatus;
  }

  /** 带货者基础资料。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class TalentInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nickname;
    @JsonProperty("head_img")
    private String headImg;
    @JsonProperty("talent_appid")
    private String talentAppId;
  }

  /** 带货者的佣金信息。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class CommissionInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("promotion_plan_id")
    private Long promotionPlanId;
    @JsonProperty("promotion_plan_type")
    private Integer promotionPlanType;
    /** 推广佣金率，1000000 表示 100%。 */
    private Integer ratio;
  }
}
