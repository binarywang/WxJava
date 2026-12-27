package me.chanjar.weixin.channel.bean.voucher;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import lombok.Data;
import lombok.ToString;

/** 团购优惠的公共商品字段。 */
@Data
@ToString(onlyExplicitlyIncluded = true)
public class LocalProductFields implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 商家维护的外部商品 ID。 */
  @JsonProperty("out_product_id")
  private String outProductId;
  /** 券类型，1 代金券、2 兑换券、3 次卡。创建后不能修改。 */
  @JsonProperty("product_type")
  private Integer productType;
  /** 商品名称，3 至 60 个字符。 */
  @JsonProperty("product_name")
  private String productName;
  /** 三级类目 ID。 */
  @JsonProperty("category_id")
  private String categoryId;
  /** 店铺生效的品牌资质 ID。 */
  @JsonProperty("brand_id")
  private String brandId;
  /** 微信上传图片接口返回的主图链接。 */
  @JsonProperty("head_imgs")
  private List<String> headImgs;
  /** 核销跳转的小程序页面。 */
  @JsonProperty("verify_page")
  private VerifyPage verifyPage;
  /** 1 支持到店核销（默认），0 不支持，填 0 时须提供核销页面。 */
  @JsonProperty("verify_at_storenumber")
  private Integer verifyAtStore;
  /** 券码来源，1 平台生成、2 商家预存。创建后不能修改。 */
  @JsonProperty("code_source_type")
  private Integer codeSourceType;
  /** 商品属性；复杂属性使用 JSON 字符串作为值。 */
  @JsonProperty("attr_kv_map")
  private Map<String, String> attrKvMap;

  /** 用于核销跳转的小程序。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class VerifyPage implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 小程序 AppID。 */
    @JsonProperty("appid")
    private String appId;
    /** 核销页面路径。 */
    private String path;
  }

  /** 商品附加资质及其凭证图片。 */
  @Data
  @ToString(onlyExplicitlyIncluded = true)
  public static class Qualification<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 类目信息中的商品资质 ID，创建使用数值，更新使用字符串。 */
    @JsonProperty("qua_id")
    private T quaId;
    /** 资质图片链接，每个资质最多 10 张。 */
    @JsonProperty("qua_url")
    private List<String> quaUrls;
  }
}
