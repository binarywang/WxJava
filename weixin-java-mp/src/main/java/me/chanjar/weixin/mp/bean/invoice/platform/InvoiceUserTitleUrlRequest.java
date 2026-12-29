package me.chanjar.weixin.mp.bean.invoice.platform;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.bean.ToJson;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;

import java.io.Serializable;

/**
 * 极速开发票-录入抬头到用户微信请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/invoice/name/api_invoicebizgetusertitleurl.html">录入抬头到用户微信</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceUserTitleUrlRequest implements ToJson, Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 发票抬头，user_fill 为 0 时必填
   */
  @SerializedName("title")
  private String title;

  /**
   * 联系方式，必须是数字或“-”（选填）
   */
  @SerializedName("phone")
  private String phone;

  /**
   * 税号，必须是 15-20 位数字或者英文字母（选填）
   */
  @SerializedName("tax_no")
  private String taxNo;

  /**
   * 地址（选填）
   */
  @SerializedName("addr")
  private String addr;

  /**
   * 银行类型（选填）
   */
  @SerializedName("bank_type")
  private String bankType;

  /**
   * 银行号码（选填）
   */
  @SerializedName("bank_no")
  private String bankNo;

  /**
   * 0: 企业设置的抬头，1: 用户自己填写抬头（选填）
   */
  @SerializedName("user_fill")
  private Integer userFill;

  /**
   * 开票码（选填）
   */
  @SerializedName("out_title_id")
  private String outTitleId;

  @Override
  public String toJson() {
    return WxGsonBuilder.create().toJson(this);
  }
}
