package com.binarywang.wxjava.store.bean.brand;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 商标授权信息
 *
 * @author <a href="https://github.com/lixize">Zeyes</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"grantCertifications", "brandOwnerIdPhotos", "grantInfoLv1", "grantInfoLv2",
  "grantInfoLv3", "contactInfoList"})
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BrandGrantDetail implements Serializable {

  private static final long serialVersionUID = 3537812707384823606L;

  /** 品牌销售授权书的file_id, 授权品牌必填, 限制最多传9张, 需要先调用“资质上传”接口上传资质图片 */
  @JsonProperty("grant_certifications")
  private List<String> grantCertifications;

  /** 授权级数, 授权品牌必填, 取值1-3 */
  @JsonProperty("grant_level")
  private Integer grantLevel;

  /** 授权有效期, 开始时间, 长期有效可不填 */
  @JsonProperty("start_time")
  private Long startTime;

  /** 授权有效期, 结束时间, 长期有效可不填 */
  @JsonProperty("end_time")
  private Long endTime;

  /** 是否长期有效 */
  @JsonProperty("is_permanent")
  private boolean permanent;

  /** 品牌权利人证件照的file_id, 限制最多传2张, 需要先调用“资质上传”接口上传资质图片 */
  @JsonProperty("brand_owner_id_photos")
  private List<String> brandOwnerIdPhotos;

  /** 是否使用分级授权书结构，大于 0 即使用 */
  @JsonProperty("use_split_grant_info")
  private Integer useSplitGrantInfo;

  /** 一级授权信息 */
  @JsonProperty("grant_info_lv1")
  private GrantLevelInfo grantInfoLv1;

  /** 二级授权信息 */
  @JsonProperty("grant_info_lv2")
  private GrantLevelInfo grantInfoLv2;

  /** 三级授权信息 */
  @JsonProperty("grant_info_lv3")
  private GrantLevelInfo grantInfoLv3;

  /** 联系方式列表 */
  @JsonProperty("contact_info_list")
  private List<ContactInfo> contactInfoList;

  /**
   * 分级授权书结构。
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "grantCertifications")
  @NoArgsConstructor
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public static class GrantLevelInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 品牌销售授权书 file_id 列表 */
    @JsonProperty("grant_certifications")
    private List<String> grantCertifications;

    /** 授权有效期开始时间 */
    @JsonProperty("start_time")
    private Long startTime;

    /** 授权有效期结束时间 */
    @JsonProperty("end_time")
    private Long endTime;

    /** 是否长期有效 */
    @JsonProperty("is_permanent")
    private Boolean permanent;
  }

  /**
   * 联系方式信息。
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "value")
  @NoArgsConstructor
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public static class ContactInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 联系方式类型，如联系电话 */
    @JsonProperty("key")
    private String key;

    /** 联系方式内容 */
    @JsonProperty("value")
    private String value;
  }

}
