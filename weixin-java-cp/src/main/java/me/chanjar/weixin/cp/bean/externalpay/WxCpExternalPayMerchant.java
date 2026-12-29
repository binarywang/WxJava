package me.chanjar.weixin.cp.bean.externalpay;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 绑定商户号及其使用范围。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpExternalPayMerchant extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("mch_id")
  private String mchId;

  @SerializedName("merchant_name")
  private String merchantName;

  /** 1申请中，2已绑定，3已撤销。 */
  @SerializedName("bind_status")
  private Integer bindStatus;

  /** 仅已绑定时返回。 */
  @SerializedName("allow_use_scope")
  private Scope allowUseScope;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Scope implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 成员ID。 */
    @SerializedName("user")
    private List<String> user;

    /** 部门ID。 */
    @SerializedName("partyid")
    private List<Long> partyId;

    /** 标签ID。 */
    @SerializedName("tagid")
    private List<Long> tagId;
  }
}
