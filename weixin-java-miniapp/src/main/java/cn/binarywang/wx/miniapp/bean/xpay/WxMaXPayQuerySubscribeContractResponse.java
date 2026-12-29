package cn.binarywang.wx.miniapp.bean.xpay;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 查询虚拟支付订阅签约关系结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaXPayQuerySubscribeContractResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** SIGNED生效中、TERMINATED已解约、UNBINDUSER从未签约。 */
  @SerializedName("authorization_state")
  private String authorizationState;

  /** 苹果订阅信息（仅当请求 mode=apple 时返回）。 */
  @SerializedName("apple_subscription_info")
  private AppleSubscriptionInfo appleSubscriptionInfo;

  /** 苹果订阅状态信息。 */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class AppleSubscriptionInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 苹果原始交易 ID，同一 App Store 账号在同一订阅道具上唯一且保持不变。 */
    @SerializedName("original_transaction_id")
    private String originalTransactionId;

    /** 自动续费状态：1 开启 / 0 关闭。 */
    @SerializedName("auto_renew_status")
    private Integer autoRenewStatus;

    /** 自动续订订阅的最早起始时间（毫秒级 Unix 时间戳）。 */
    @SerializedName("recent_subscription_start_date")
    private Long recentSubscriptionStartDate;

    /** 下次续费到期时间（毫秒级 Unix 时间戳）。 */
    @SerializedName("renewal_date")
    private Long renewalDate;
  }
}
