package me.chanjar.weixin.open.bean.auth;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;
import org.springframework.lang.Nullable;

import java.io.Serializable;

/**
 * 发票 - 电子发票
 *
 * @author <a href="https://www.sacoc.cn">广州跨界</a>
 * created on 2024/01/11
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
@ToString(exclude = {"id"})
public class MaAuthSubmitParamInvoiceElectronic implements Serializable {
  private static final long serialVersionUID = -3019283746102938471L;

  /**
   * 纳税识别号（15位、17、18或20位）
   */
  @NotNull
  private String id;

  /**
   * 发票备注（选填）
   */
  @Nullable
  private String desc;
}
