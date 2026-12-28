package com.github.binarywang.wxpay.bean.paygift;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 支付有礼发放规则。 */
@Getter
@Setter
@Accessors(chain = true)
public class PayGiftAwardRule implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("full_send_rule")
  private FullSendRule fullSendRule;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class FullSendRule implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 最低交易金额，单位为分。 */
    @SerializedName("transaction_amount_minimum")
    private Long transactionAmountMinimum;

    @SerializedName("send_content")
    private String sendContent;

    @SerializedName("award_type")
    private String awardType;

    @SerializedName("award_list")
    private List<Award> awardList;

    @SerializedName("merchant_option")
    private String merchantOption;

    @SerializedName("merchant_id_list")
    private List<String> merchantIdList;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Award implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("stock_id")
    private String stockId;

    @SerializedName("original_image_url")
    private String originalImageUrl;

    @SerializedName("thumbnail_url")
    private String thumbnailUrl;
  }
}
