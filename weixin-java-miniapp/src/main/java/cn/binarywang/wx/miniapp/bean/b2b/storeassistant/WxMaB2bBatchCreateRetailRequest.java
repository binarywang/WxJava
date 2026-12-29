package cn.binarywang.wx.miniapp.bean.b2b.storeassistant;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * B2b 门店助手预录入门店信息请求。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/store_assistant/api_batchcreateretail.html">预录入门店信息</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Accessors(chain = true)
public class WxMaB2bBatchCreateRetailRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 门店信息列表，每次调用最多可导入 100 个门店（必填）。 */
  @SerializedName("retail_info_list")
  private List<RetailInfo> retailInfoList;

  /** 预录入门店信息条目。 */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Accessors(chain = true)
  public static class RetailInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 手机号（必填）。 */
    @SerializedName("mobile_phone")
    private String mobilePhone;

    /** 门店名称，长度限制 1-100 个字符，一个中文字等于 2 个字符（必填）。 */
    @SerializedName("retail_name")
    private String retailName;

    /** 一级门店类型（可选）："杂货店"、"便利店"、"超市"、"餐饮店"、"母婴店"、"烟酒店"、"其他"。 */
    @SerializedName("retail_type")
    private String retailType;

    /** 二级门店类型（一级类型为 "其他" 时必填）。 */
    @SerializedName("sub_retail_type")
    private String subRetailType;

    /** 门店地址，省（必填）。 */
    @SerializedName("address_province")
    private String addressProvince;

    /** 门店地址，市（必填）。 */
    @SerializedName("address_city")
    private String addressCity;

    /** 门店地址，区县（必填）。 */
    @SerializedName("address_region")
    private String addressRegion;

    /** 门店地址，街道详细地址（必填）。 */
    @SerializedName("address_street")
    private String addressStreet;

    /** 营业执照注册号（可选）。 */
    @SerializedName("registration_number")
    private String registrationNumber;

    /** 企业名称（可选）。 */
    @SerializedName("biz_name")
    private String bizName;

    /** 法人姓名（可选）。 */
    @SerializedName("corporation_name")
    private String corporationName;

    /** 纬度（可选）。 */
    @SerializedName("latitude")
    private BigDecimal latitude;

    /** 经度（可选）。 */
    @SerializedName("longitude")
    private BigDecimal longitude;

    /** 一级主营商品（可选）。 */
    @SerializedName("business_type")
    private List<String> businessType;

    /** 二级主营商品（一级主营商品包含 "其他" 时必填）。 */
    @SerializedName("other_business_type")
    private String otherBusinessType;
  }
}
