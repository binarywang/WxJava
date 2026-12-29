package com.binarywang.wxjava.store.bean.category;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * 获取类目下商品发布规则响应.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/store/shop/API/category-rule/api_getcategoryproductrule.html">获取类目下商品发布规则</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class CategoryProductRuleResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  /**
   * 类目信息
   */
  @JsonProperty("info")
  private CategoryInfo info;

  /**
   * 产品属性规则列表
   */
  @JsonProperty("product_attr_list")
  private List<AttrRuleItem> productAttrList;

  /**
   * 销售属性规则列表
   */
  @JsonProperty("sale_attr_list")
  private List<AttrRuleItem> saleAttrList;

  /**
   * 资质信息规则列表
   */
  @JsonProperty("product_qua_list")
  private List<QualificationRuleItem> productQuaList;

  /**
   * 价格下限，单位分，商品售价不可低于此价格
   */
  @JsonProperty("floor_price")
  private Long floorPrice;

  /**
   * 尺码表配置要求
   */
  @JsonProperty("size_chart")
  private SizeChartRule sizeChart;

  /**
   * 商品编辑要求
   */
  @JsonProperty("product_requirement")
  private ProductRequirement productRequirement;

  /**
   * 额外服务列表
   */
  @JsonProperty("extra_service_list")
  private List<ExtraServiceRule> extraServiceList;

  /**
   * 是否必填 sku 条形码
   */
  @JsonProperty("is_need_bar_code")
  private Boolean isNeedBarCode;

  /**
   * 预售规则
   */
  @JsonProperty("presale_rule")
  private PresaleRule presaleRule;

  /**
   * 品牌信息，传入 brand_id 时返回
   */
  @JsonProperty("brand_info")
  private BrandInfo brandInfo;

  /**
   * 当前类目是否为定向类目
   */
  @JsonProperty("is_directed_category")
  private Boolean isDirectedCategory;

  /**
   * 类目可售品牌范围
   */
  @JsonProperty("restricted_brand_list")
  private List<RestrictedBrand> restrictedBrandList;

  /**
   * 可按属性 ID 写入的新属性列表，仅灰度类目返回
   */
  @JsonProperty("new_attr_list")
  private List<NewAttrRule> newAttrList;

  /**
   * 类目基本信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class CategoryInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("cat_id")
    private String catId;

    @JsonProperty("name")
    private String name;
  }

  /**
   * 属性规则项.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class AttrRuleItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("name")
    private String name;

    @JsonProperty("type")
    private String type;

    @JsonProperty("value")
    private String value;

    @JsonProperty("hint")
    private String hint;

    @JsonProperty("append_allowed")
    private Boolean appendAllowed;

    @JsonProperty("type_v2")
    private String typeV2;

    @JsonProperty("required_rule")
    private RequiredRule requiredRule;

    @JsonProperty("attr_id")
    private Long attrId;
  }

  /**
   * 资质规则项.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class QualificationRuleItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("id")
    private Long id;

    @JsonProperty("tips")
    private String tips;

    @JsonProperty("name")
    private String name;

    @JsonProperty("required_rule")
    private RequiredRule requiredRule;
  }

  /**
   * 填写规则.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class RequiredRule implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 规则类型：1 必填，2 选填，3 条件必填
     */
    @JsonProperty("rule_type")
    private Integer ruleType;

    @JsonProperty("or_combinators")
    private List<OrCombinator> orCombinators;
  }

  /**
   * 或条件组合器.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class OrCombinator implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("and_combinators")
    private List<AndCombinator> andCombinators;
  }

  /**
   * 且条件组合器.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class AndCombinator implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("combine_type")
    private Integer combineType;

    @JsonProperty("text_conditions")
    private List<TextCondition> textConditions;
  }

  /**
   * 文本检查条件.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class TextCondition implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 检查字段：1 商品参数 key，2 商品参数 value，3 商品标题
     */
    @JsonProperty("check_field")
    private Integer checkField;

    /**
     * 操作类型：1 包含，2 不含，3 正则
     */
    @JsonProperty("oper_type")
    private Integer operType;

    @JsonProperty("keywords")
    private List<String> keywords;
  }

  /**
   * 尺码表规则.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class SizeChartRule implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("is_support")
    private Boolean isSupport;

    @JsonProperty("item_list")
    private List<SizeChartItem> itemList;
  }

  /**
   * 尺码表项配置.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class SizeChartItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("name")
    private String name;

    @JsonProperty("unit")
    private String unit;

    @JsonProperty("type")
    private String type;

    @JsonProperty("is_required")
    private Boolean isRequired;

    @JsonProperty("format")
    private String format;

    @JsonProperty("limit")
    private String limit;
  }

  /**
   * 商品编辑要求.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class ProductRequirement implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("product_title_requirement")
    private String productTitleRequirement;

    @JsonProperty("product_img_requirement")
    private String productImgRequirement;

    @JsonProperty("product_desc_requirement")
    private String productDescRequirement;

    @JsonProperty("title_rule")
    private TitleRule titleRule;
  }

  /**
   * 结构化标题发品规则.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class TitleRule implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("param_list")
    private List<TitleRuleParam> paramList;
  }

  /**
   * 标题发品规则参数项.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class TitleRuleParam implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("attr_id")
    private String attrId;

    @JsonProperty("attr_name")
    private String attrName;

    @JsonProperty("position")
    private Integer position;
  }

  /**
   * 额外服务规则.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class ExtraServiceRule implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("extra_service_name")
    private String extraServiceName;

    @JsonProperty("extra_service_type")
    private String extraServiceType;

    @JsonProperty("extra_service_value")
    private String extraServiceValue;
  }

  /**
   * 预售规则.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class PresaleRule implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("presale_switch")
    private Boolean presaleSwitch;

    @JsonProperty("delivery_after_presale")
    private DeliveryAfterPresale deliveryAfterPresale;

    @JsonProperty("delivery_after_pay")
    private DeliveryAfterPay deliveryAfterPay;

    @JsonProperty("product_price_threshold")
    private String productPriceThreshold;
  }

  /**
   * 预售结束后发货规则.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class DeliveryAfterPresale implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("presale_cycle_span")
    private Integer presaleCycleSpan;

    @JsonProperty("min_delay_day")
    private Integer minDelayDay;

    @JsonProperty("max_delay_day")
    private Integer maxDelayDay;
  }

  /**
   * 付款后发货规则.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class DeliveryAfterPay implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("min_delay_day")
    private Integer minDelayDay;

    @JsonProperty("max_delay_day")
    private Integer maxDelayDay;
  }

  /**
   * 品牌信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class BrandInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("brand_id")
    private String brandId;

    @JsonProperty("ch_name")
    private String chName;

    @JsonProperty("en_name")
    private String enName;

    @JsonProperty("is_in_category_brand_pool")
    private Boolean isInCategoryBrandPool;

    @JsonProperty("is_brand_authorized")
    private Boolean isBrandAuthorized;
  }

  /**
   * 类目可售品牌范围项.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class RestrictedBrand implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("brand_id")
    private String brandId;

    @JsonProperty("ch_name")
    private String chName;

    @JsonProperty("en_name")
    private String enName;
  }

  /**
   * 新属性规则.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class NewAttrRule implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("attr_id")
    private Long attrId;

    @JsonProperty("name")
    private String name;

    @JsonProperty("attr_type")
    private Integer attrType;

    @JsonProperty("is_required")
    private Integer isRequired;

    @JsonProperty("input_format")
    private Integer inputFormat;

    @JsonProperty("allow_custom_value")
    private Integer allowCustomValue;

    @JsonProperty("preset_value_list")
    private List<PresetValue> presetValueList;
  }

  /**
   * 新属性预设值项.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  public static class PresetValue implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("id")
    private Long id;

    @JsonProperty("name")
    private String name;
  }
}
