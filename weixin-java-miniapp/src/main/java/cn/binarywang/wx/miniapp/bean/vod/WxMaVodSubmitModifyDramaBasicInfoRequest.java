package cn.binarywang.wx.miniapp.bean.vod;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 修改剧目基本信息的审核请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaVodSubmitModifyDramaBasicInfoRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 剧目 ID。 */
  @SerializedName("drama_id")
  private Long dramaId;

  /** 剧目名称。 */
  private String name;

  /** 剧目简介，最多 200 个字符。 */
  private String description;

  /** 剧目海报临时素材 ID。 */
  @SerializedName("cover_material_id")
  private String coverMaterialId;

  /** 推荐语。 */
  private String recommendations;

  /** 推广海报临时素材 ID。 */
  @SerializedName("promotion_poster_material_id")
  private String promotionPosterMaterialId;

  /** 备用剧名。 */
  @SerializedName("alternate_name")
  private String alternateName;

  /** 演员信息。修改时传入完整列表。 */
  @SerializedName("actor_list")
  private ActorList actorList;

  /** 剧目资质类型。 */
  @SerializedName("qualification_type")
  private Integer qualificationType;

  /** 备案号，资质类型为 1 时必填。 */
  @SerializedName("registration_number")
  private String registrationNumber;

  /** 资质证明临时素材 ID，资质类型为 1 时必填。 */
  @SerializedName("qualification_certificate_material_id")
  private String qualificationCertificateMaterialId;

  /** 制作成本，单位为万元，资质类型为 2 时必填。 */
  @SerializedName("cost_of_production")
  private Integer costOfProduction;

  /** 成本配置比例情况报告临时素材 ID，资质类型为 2 时必填。 */
  @SerializedName("cost_commitment_letter_material_id")
  private String costCommitmentLetterMaterialId;

  /** 其他材料临时素材 ID。 */
  @SerializedName("other_material_material_id")
  private String otherMaterialMaterialId;

  /** 申请版权保护时需填写制作方。 */
  private String producer;

  /** 申请版权保护时的版权信息。 */
  private Copyright copyright;

  /** 完整演员列表。 */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class ActorList implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 演员列表。 */
    private List<Actor> actor;
  }

  /** 单个演员的资料。 */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Actor implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 演员姓名。 */
    private String name;

    /** 照片临时素材 ID。 */
    @SerializedName("photo_material_id")
    private String photoMaterialId;

    /** 饰演角色。 */
    private String role;

    /** 演员简介。 */
    private String profile;
  }

  /** 版权审核资料。 */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class Copyright implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 提审主体身份。1 为制作方，2 为授权播出方或版权方。 */
    @SerializedName("copyright_role")
    private Integer copyrightRole;

    /** 版权保护申请状态。0 为不申请，1 为申请。 */
    @SerializedName("apply_for_copyright_protection")
    private Integer applyForCopyrightProtection;

    /** 版权验证方式。1 为材料验证，2 为授权关系验证。 */
    @SerializedName("copyright_verification")
    private String copyrightVerification;

    /** 制作证明临时素材 ID 列表，最多 10 个。 */
    @SerializedName("proof_of_production")
    private List<String> proofOfProduction;

    /** 版权采买或播出授权证明临时素材 ID 列表，最多 4 个。 */
    @SerializedName("purchase_or_broadcast_authorization_certificate")
    private List<String> purchaseOrBroadcastAuthorizationCertificate;
  }
}
