package cn.binarywang.wx.miniapp.bean.shop.request.shipping;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 小程序品牌申请资料。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaFamousBrandApplication implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 申请类型。1 为知名品牌，2 为已接入小店商品组件。 */
  @SerializedName("apply_for")
  private Integer applyFor;

  /** 知名品牌申请时必填的品牌资料。 */
  @SerializedName("audit_info")
  private WxMaFamousBrandAuditInfo auditInfo;
}
