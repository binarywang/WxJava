package com.github.binarywang.wxpay.bean.brandcard;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 商家名片全量配置，重复提交会覆盖历史配置。 */
@Getter
@Setter
@Accessors(chain = true)
public class BrandCardConfig implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 由数字、字母或下划线组成，最多128位。 */
  @SerializedName("business_code")
  private String businessCode;

  @SerializedName("brand_id")
  private String brandId;

  /** 名片头部小程序。 */
  @SerializedName("brand_mini_program_info")
  private MiniProgram brandMiniProgramInfo;

  /** 品牌客服，必填。 */
  @SerializedName("brand_customer_service")
  private CustomerService brandCustomerService;

  /** 留空或按展示顺序填写2至15项，最多3个分类，每类最多5项。 */
  @SerializedName("service_list")
  private List<ServiceItem> serviceList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class MiniProgram implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("appid")
    private String appid;

    @SerializedName("default_jump_path")
    private String defaultJumpPath;

    @SerializedName("button_text")
    private String buttonText;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class CustomerService implements Serializable {
    private static final long serialVersionUID = 1L;

    /** MINI_PROGRAM、WECOM、CUSTOMIZE_WEB、CUSTOMIZE_MP或SERVICE_PHONE。 */
    @SerializedName("customer_service_type")
    private String customerServiceType;

    /** 电话客服必填。 */
    @SerializedName("customer_service_phone")
    private String customerServicePhone;

    /** 企业微信或自建客服必填。 */
    @SerializedName("customer_service_path")
    private String customerServicePath;

    /** 小程序官方客服或小程序自建客服必填。 */
    @SerializedName("appid")
    private String appid;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class ServiceItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("service_classify_name")
    private String serviceClassifyName;

    @SerializedName("service_name")
    private String serviceName;

    /** JUMP_MINI_PROGRAM或JUMP_WEB_PAGE。 */
    @SerializedName("service_jump_type")
    private String serviceJumpType;

    /** 小程序路径或HTTPS网页地址。 */
    @SerializedName("service_jump_path")
    private String serviceJumpPath;

    /** 小程序跳转必填。 */
    @SerializedName("appid")
    private String appid;
  }
}
