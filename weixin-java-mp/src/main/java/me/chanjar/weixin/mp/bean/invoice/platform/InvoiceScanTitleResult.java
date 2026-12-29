package me.chanjar.weixin.mp.bean.invoice.platform;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;

import java.io.Serializable;

/**
 * 极速开发票-解析扫描的抬头二维码返回结果.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/invoice/name/api_invoicescantitle.html">解析扫描的抬头二维码</a>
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
public class InvoiceScanTitleResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 抬头类型：0-单位抬头，1-个人抬头
   */
  @SerializedName("title_type")
  private Integer titleType;

  /**
   * 发票抬头
   */
  @SerializedName("title")
  private String title;

  /**
   * 联系方式
   */
  @SerializedName("phone")
  private String phone;

  /**
   * 税号
   */
  @SerializedName("tax_no")
  private String taxNo;

  /**
   * 地址
   */
  @SerializedName("addr")
  private String addr;

  /**
   * 银行类型
   */
  @SerializedName("bank_type")
  private String bankType;

  /**
   * 银行号码
   */
  @SerializedName("bank_no")
  private String bankNo;

  public static InvoiceScanTitleResult fromJson(String json) {
    return WxGsonBuilder.create().fromJson(json, InvoiceScanTitleResult.class);
  }
}
