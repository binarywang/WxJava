package me.chanjar.weixin.mp.bean.marketcode;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 原始码及对应的激活信息。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMpMarketCodeInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 原始码，保留前导零。 */
  @SerializedName("code")
  private String code;

  /** 外部单号。 */
  @SerializedName("isv_application_id")
  private String isvApplicationId;

  /** 申请单号。 */
  @SerializedName("application_id")
  private Long applicationId;

  /** 起始位置，包含。 */
  @SerializedName("code_start")
  private Long codeStart;

  /** 结束位置，包含。 */
  @SerializedName("code_end")
  private Long codeEnd;

  /** 活动名称。 */
  @SerializedName("activity_name")
  private String activityName;

  /** 商品品牌。 */
  @SerializedName("product_brand")
  private String productBrand;

  /** 商品标题。 */
  @SerializedName("product_title")
  private String productTitle;

  /** EAN商品条码。 */
  @SerializedName("product_code")
  private String productCode;

  /** 扫码跳转的小程序AppID。 */
  @SerializedName("wxa_appid")
  private String wxaAppid;

  /** 小程序页面路径。 */
  @SerializedName("wxa_path")
  private String wxaPath;

  /** 0正式版，1开发版，2体验版。 */
  @SerializedName("wxa_type")
  private Integer wxaType;
}
