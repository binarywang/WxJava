package me.chanjar.weixin.cp.bean.license;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * 接口许可账号购买时长.
 *
 * @author Totoro  created on  2022-6-27 11:22:53
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxCpTpLicenseAccountDuration implements Serializable {
  private static final long serialVersionUID = 7960912263908286975L;

  /**
   * 购买的月数，每个月按照31天计算.
   */
  @SerializedName("months")
  private Integer months;

  /**
   * 购买的天数.
   */
  @SerializedName("days")
  private Integer days;

  /**
   * 兼容原有单参构造器.
   *
   * @param months 购买月数
   */
  public WxCpTpLicenseAccountDuration(Integer months) {
    this.months = months;
  }
}
