package com.github.binarywang.wxpay.bean.paygift;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 支付有礼存量活动，详情和分页列表共用。 */
@Getter
@Setter
@Accessors(chain = true)
public class PayGiftActivity implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("activity_id")
  private String activityId;

  @SerializedName("activity_type")
  private String activityType;

  @SerializedName("activity_base_info")
  private PayGiftBaseInfo activityBaseInfo;

  @SerializedName("award_send_rule")
  private PayGiftAwardRule awardSendRule;

  @SerializedName("advanced_setting")
  private PayGiftAdvancedSetting advancedSetting;

  @SerializedName("activity_status")
  private String activityStatus;

  @SerializedName("creator_merchant_id")
  private String creatorMerchantId;

  @SerializedName("belong_merchant_id")
  private String belongMerchantId;

  /** 详情中的暂停时间。 */
  @SerializedName("pause_time")
  private String pauseTime;

  /** 详情中的恢复时间。 */
  @SerializedName("recovery_time")
  private String recoveryTime;

  @SerializedName("create_time")
  private String createTime;

  @SerializedName("update_time")
  private String updateTime;
}
