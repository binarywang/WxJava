package cn.binarywang.wx.miniapp.bean.shop.request.shipping;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/** 知名品牌申请的审核材料。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaFamousBrandAuditInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 小店品牌名称。 */
  @SerializedName("brand_name")
  private String brandName;

  /** 品牌类型，按微信品牌类型枚举填写。 */
  @SerializedName("brand_type")
  private Integer brandType;

  /** 品牌类型为 4 时填写所属电商平台。 */
  @SerializedName("flagship_in_which_ec_platform")
  private String flagshipInWhichEcPlatform;

  /** 品牌类型为 4 时填写旗舰店佐证图片的临时素材 ID。 */
  @SerializedName("ec_platform_proof_list")
  private List<String> ecPlatformProofList;

  /** 其他补充说明图片的临时素材 ID。 */
  @SerializedName("other_material_list")
  private List<String> otherMaterialList;

  /** 品牌类型为 7 时填驰名或著名商标的佐证图片临时素材 ID。 */
  @SerializedName("authority_certified_proof_list")
  private List<String> authorityCertifiedProofList;
}
