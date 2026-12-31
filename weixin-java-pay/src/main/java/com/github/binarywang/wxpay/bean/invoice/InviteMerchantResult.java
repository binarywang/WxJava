package com.github.binarywang.wxpay.bean.invoice;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;
/**
 * 服务商邀请商户查询结果。
 *
 * @see <a href="https://pay.weixin.qq.com/doc/v3/partner/4015941524">获取邀请开通的商户信息</a>
 */
@Data public class InviteMerchantResult implements Serializable {
  private static final long serialVersionUID = 1L;
  @SerializedName("total_count") private Integer totalCount;
  private Integer offset;
  private Integer limit;
  @SerializedName("links") private Links links;
  @SerializedName("mch_invite_result_list") private List<Merchant> mchInviteResultList;
  @Data public static class Links implements Serializable {
    private static final long serialVersionUID = 1L;
    private String next;
    private String prev;
    private String self;
  }
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"taxId"})
  public static class Merchant implements Serializable {
    private static final long serialVersionUID = 1L;
    @SerializedName("sub_mchid") private String subMchid;
    @SerializedName("mch_invite_status") private String mchInviteStatus;
    @SerializedName("ep_name") private String epName;
    @SerializedName("tax_id") private String taxId;
    @SerializedName("invite_code") private String inviteCode;
    @SerializedName("operate_time") private String operateTime;
    @SerializedName("invite_failed_code") private String inviteFailedCode;
    @SerializedName("invite_failed_reason") private String inviteFailedReason;
  }
}
