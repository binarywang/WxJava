package me.chanjar.weixin.open.bean.tcb;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

import java.io.Serializable;
import java.util.List;

/**
 * 微信开放平台代授权小程序云开发获取授权绑定的商户号列表返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public class WxOpenMaTcbWxPayListResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 商户号列表.
   */
  @SerializedName("list")
  private List<MerchantInfo> list;

  @Override
  public String toString() {
    return "WxOpenMaTcbWxPayListResult(errcode=" + getErrcode()
      + ", errmsg=" + getErrmsg()
      + ", listSize=" + (list == null ? 0 : list.size()) + ")";
  }

  /**
   * 绑定的商户号信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  public static class MerchantInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 商户 ID.
     */
    @SerializedName("merchant_code")
    private String merchantCode;

    /**
     * 商户名称.
     */
    @SerializedName("merchant_name")
    private String merchantName;

    /**
     * 主体名称.
     */
    @SerializedName("company_name")
    private String companyName;

    /**
     * 绑定关系状态（RELATION_UNBINDED、RELATION_WAIT_CONFIRM_WXTPL、RELATION_BINDED）.
     */
    @SerializedName("mch_relation_state")
    private String mchRelationState;

    /**
     * JSAPI 授权状态（AUTH_UNAUTHORIZED、AUTH_WAIT_CONFIRM_WXTPL、AUTH_AUTHORIZED、AUTH_WAIT_CONFIRM_PCWEB）.
     */
    @SerializedName("jsapi_auth_state")
    private String jsapiAuthState;

    /**
     * 退款授权状态（AUTH_UNAUTHORIZED、AUTH_WAIT_CONFIRM_WXTPL、AUTH_AUTHORIZED、AUTH_WAIT_CONFIRM_PCWEB）.
     */
    @SerializedName("refund_auth_state")
    private String refundAuthState;

    @Override
    public String toString() {
      return "MerchantInfo(mchRelationState=" + mchRelationState
        + ", jsapiAuthState=" + jsapiAuthState
        + ", refundAuthState=" + refundAuthState + ")";
    }
  }
}
