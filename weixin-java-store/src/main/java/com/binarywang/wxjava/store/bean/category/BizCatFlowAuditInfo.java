package com.binarywang.wxjava.store.bean.category;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * 店铺类目审核单/类目权限详情中的审核材料信息.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class BizCatFlowAuditInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 类目 id
   */
  @JsonProperty("level3")
  private Long level3;

  /**
   * 资质资料
   */
  @JsonProperty("certificate")
  private List<String> certificate;

  /**
   * 品牌列表
   */
  @JsonProperty("brand_list")
  private List<BrandItem> brandList;

  /**
   * 报备函
   */
  @JsonProperty("baobeihan")
  private List<String> baobeihan;

  /**
   * 经营证明
   */
  @JsonProperty("jingyingzhengming")
  private List<String> jingyingzhengming;

  /**
   * 经营平台
   */
  @JsonProperty("jingyingpingtai")
  private String jingyingpingtai;

  /**
   * 账号名称
   */
  @JsonProperty("zhanghaomingcheng")
  private String zhanghaomingcheng;

  /**
   * 入驻证明
   */
  @JsonProperty("ruzhuzhizhi")
  private List<String> ruzhuzhizhi;

  /**
   * 带货口碑
   */
  @JsonProperty("daihuokoubei")
  private List<String> daihuokoubei;

  /**
   * 经营流水
   */
  @JsonProperty("jingyingliushui")
  private List<String> jingyingliushui;

  /**
   * 补充材料
   */
  @JsonProperty("buchongcailiao")
  private List<String> buchongcailiao;

  /**
   * 证照信息
   */
  @JsonProperty("license_group_list")
  private List<LicenseGroup> licenseGroupList;

  /**
   * 承诺函
   */
  @JsonProperty("commitment_letter_list")
  private List<String> commitmentLetterList;

  /**
   * 账号链接
   */
  @JsonProperty("account_link")
  private String accountLink;

  /**
   * 是否为新版证照组申请流程
   */
  @JsonProperty("is_new_apply_cat")
  private Boolean isNewApplyCat;

  /**
   * 品牌项.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class BrandItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 品牌 id
     */
    @JsonProperty("brand_id")
    private Long brandId;
  }

  /**
   * 证照组信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class LicenseGroup implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 证照组 id
     */
    @JsonProperty("license_group_id")
    private Long licenseGroupId;

    /**
     * 证照详情
     */
    @JsonProperty("license")
    private LicenseDetail license;
  }

  /**
   * 证照详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class LicenseDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 证照 id
     */
    @JsonProperty("license_id")
    private Long licenseId;

    /**
     * 证照材料文件列表
     */
    @JsonProperty("file_id_list")
    private List<String> fileIdList;

    /**
     * 证照填写字段列表
     */
    @JsonProperty("license_field_list")
    private List<LicenseField> licenseFieldList;
  }

  /**
   * 证照填写字段.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class LicenseField implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 证照填写 key
     */
    @JsonProperty("key")
    private String key;

    /**
     * 证照填写 value
     */
    @JsonProperty("value")
    private String value;
  }
}
