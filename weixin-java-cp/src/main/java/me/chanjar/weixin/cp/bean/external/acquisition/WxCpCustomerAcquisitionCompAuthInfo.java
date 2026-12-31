package me.chanjar.weixin.cp.bean.external.acquisition;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 获客助手组件授权信息响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/99610">获取组件授权信息</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "price")
public class WxCpCustomerAcquisitionCompAuthInfo extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 使用扣除方式。0为扣企业的，1为扣服务商的.
   */
  @SerializedName("pay_mode")
  private Integer payMode;

  /**
   * 当扣款方式为服务商代付(pay_mode=1)时，代付单价，单位为分.
   */
  @SerializedName("price")
  private Long price;

  /**
   * 链接授权方式。0为企业选择链接进行授权，1为关联应用创建的链接.
   */
  @SerializedName("link_auth_mode")
  private Integer linkAuthMode;

  /**
   * 当link_auth_mode为1时，返回对应的关联应用信息列表.
   */
  @SerializedName("auth_apps")
  private List<AuthApp> authApps;

  public static WxCpCustomerAcquisitionCompAuthInfo fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpCustomerAcquisitionCompAuthInfo.class);
  }

  /**
   * 关联应用信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class AuthApp implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("agentid")
    private Integer agentId;
  }
}
