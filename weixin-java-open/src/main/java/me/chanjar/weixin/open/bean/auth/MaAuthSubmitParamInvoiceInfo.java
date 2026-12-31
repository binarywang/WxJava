package me.chanjar.weixin.open.bean.auth;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;
import org.springframework.lang.Nullable;

import java.io.Serializable;

/**
 * 发票信息
 *
 * @author <a href="https://www.sacoc.cn">广州跨界</a>
 * created on 2024/01/11
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
@ToString(exclude = {"electronic", "vat"})
public class MaAuthSubmitParamInvoiceInfo implements Serializable {
  private static final long serialVersionUID = 2910293847561029384L;

  /**
   * 发票类型 1不开发票 2电子发票 3增值税专票，服务商代缴时只能为1，即不开发票
   */
  @NotNull
  @SerializedName("invoice_type")
  private Integer invoiceType;

  /**
   * 发票类型=2时必填 电子发票开票信息
   */
  @Nullable
  private MaAuthSubmitParamInvoiceElectronic electronic;

  /**
   * 发票类型=3时必填 增值税专票开票信息
   */
  @Nullable
  private MaAuthSubmitParamInvoiceVat vat;

  /**
   * 发票抬头，发票类型!=1时必填 需要和认证主体名称一样
   */
  @Nullable
  @SerializedName("invoice_title")
  private String invoiceTitle;
}
