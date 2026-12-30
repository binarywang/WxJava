package me.chanjar.weixin.cp.bean.license;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 充值账户余额查询响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/100137">充值账户余额查询</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WxCpTpLicenseAccountBalanceResp extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 充值账户余额，单位为分.
   */
  @SerializedName("balance")
  private Long balance;

  /**
   * 从 JSON 解析结果.
   *
   * @param json 响应 JSON
   * @return 充值账户余额结果
   */
  public static WxCpTpLicenseAccountBalanceResp fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpLicenseAccountBalanceResp.class);
  }
}
