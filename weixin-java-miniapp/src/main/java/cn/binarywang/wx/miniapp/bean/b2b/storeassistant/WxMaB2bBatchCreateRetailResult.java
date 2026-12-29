package cn.binarywang.wx.miniapp.bean.b2b.storeassistant;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * B2b 门店助手预录入门店信息响应。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/store_assistant/api_batchcreateretail.html">预录入门店信息</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class WxMaB2bBatchCreateRetailResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 成功数。 */
  @SerializedName("num_success")
  private Integer numSuccess;

  /** 失败数。 */
  @SerializedName("num_failure")
  private Integer numFailure;

  /** 失败记录列表。 */
  @SerializedName("failure_record_list")
  private List<FailureRecord> failureRecordList;

  /** 预录入失败记录。 */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Accessors(chain = true)
  public static class FailureRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 手机号。 */
    @SerializedName("mobile_phone")
    private String mobilePhone;

    /** 营业执照注册号。 */
    @SerializedName("registration_number")
    private String registrationNumber;

    /**
     * 失败错误码：2-无效的手机号，3-无效的门店类型，4-地址解析失败，
     * 5-手机号已被录入门店信息，6-无效的门店名称，7-无效的主营商品。
     */
    @SerializedName("failure_code")
    private Integer failureCode;
  }
}
