package cn.binarywang.wx.miniapp.bean.b2b.storeassistant;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * B2b 门店助手门店信息查询响应。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/B2b/store_assistant/api_getretailinfo.html">门店信息查询</a>
 * <br>说明：官方文档返回体字段表列出顶层字段，返回示例使用 {@code info} 数组；SDK 同时兼容两种结构，
 * 可通过 {@link #getInfo()} 获取门店详情列表或直接访问顶层字段。
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class WxMaB2bGetRetailInfoResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 返回示例中的门店信息列表。 */
  @SerializedName("info")
  private List<RetailDetail> info;

  /** 手机号。 */
  @SerializedName("mobile_phone")
  private String mobilePhone;

  /** 一级门店类型。 */
  @SerializedName("retail_type")
  private String retailType;

  /** 二级门店类型。 */
  @SerializedName("sub_retail_type")
  private String subRetailType;

  /** 门店地址。 */
  @SerializedName("retail_address")
  private String retailAddress;

  /** 门店名称。 */
  @SerializedName("retail_name")
  private String retailName;

  /** 营业执照注册号。 */
  @SerializedName("identification")
  private String identification;

  /** 企业名称。 */
  @SerializedName("principal")
  private String principal;

  /** 法人姓名。 */
  @SerializedName("legal_person_name")
  private String legalPersonName;

  /** 门店管理员/员工 openid。 */
  @SerializedName("openid")
  private String openid;

  /** 角色：1-管理员，2-员工。 */
  @SerializedName("role")
  private String role;

  /** 认证状态：1-已完成认证。 */
  @SerializedName("status")
  private Integer status;

  /** 认证时间戳。 */
  @SerializedName("auth_time")
  private Long authTime;

  /** 授权时间戳。 */
  @SerializedName("grant_time")
  private Long grantTime;

  /** 经度。 */
  @SerializedName("longitude")
  private BigDecimal longitude;

  /** 纬度。 */
  @SerializedName("latitude")
  private BigDecimal latitude;

  /** 一级主营商品。 */
  @SerializedName("business_type")
  private List<String> businessType;

  /** 二级主营商品。 */
  @SerializedName("other_business_type")
  private String otherBusinessType;

  /** 员工列表（包含管理员）。 */
  @SerializedName("staff_list")
  private List<Staff> staffList;

  /** 若网关仅返回顶层字段或仅返回 info 列表，互相补齐便捷读取。 */
  public WxMaB2bGetRetailInfoResult normalize() {
    if ((this.info == null || this.info.isEmpty())
        && (this.mobilePhone != null || this.openid != null || this.retailName != null)) {
      RetailDetail detail =
          new RetailDetail()
              .setMobilePhone(this.mobilePhone)
              .setRetailType(this.retailType)
              .setSubRetailType(this.subRetailType)
              .setRetailAddress(this.retailAddress)
              .setRetailName(this.retailName)
              .setIdentification(this.identification)
              .setPrincipal(this.principal)
              .setLegalPersonName(this.legalPersonName)
              .setOpenid(this.openid)
              .setRole(this.role)
              .setStatus(this.status)
              .setAuthTime(this.authTime)
              .setGrantTime(this.grantTime)
              .setLongitude(this.longitude)
              .setLatitude(this.latitude)
              .setBusinessType(this.businessType)
              .setOtherBusinessType(this.otherBusinessType)
              .setStaffList(this.staffList);
      this.info = Collections.singletonList(detail);
    } else if (this.info != null && !this.info.isEmpty() && this.retailName == null) {
      RetailDetail first = this.info.get(0);
      if (first != null) {
        this.mobilePhone = first.getMobilePhone();
        this.retailType = first.getRetailType();
        this.subRetailType = first.getSubRetailType();
        this.retailAddress = first.getRetailAddress();
        this.retailName = first.getRetailName();
        this.identification = first.getIdentification();
        this.principal = first.getPrincipal();
        this.legalPersonName = first.getLegalPersonName();
        this.openid = first.getOpenid();
        this.role = first.getRole();
        this.status = first.getStatus();
        this.authTime = first.getAuthTime();
        this.grantTime = first.getGrantTime();
        this.longitude = first.getLongitude();
        this.latitude = first.getLatitude();
        this.businessType = first.getBusinessType();
        this.otherBusinessType = first.getOtherBusinessType();
        this.staffList = first.getStaffList();
      }
    }
    return this;
  }

  /** 门店详情条目。 */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Accessors(chain = true)
  public static class RetailDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("mobile_phone")
    private String mobilePhone;

    @SerializedName("retail_type")
    private String retailType;

    @SerializedName("sub_retail_type")
    private String subRetailType;

    @SerializedName("retail_address")
    private String retailAddress;

    @SerializedName("retail_name")
    private String retailName;

    @SerializedName("identification")
    private String identification;

    @SerializedName("principal")
    private String principal;

    @SerializedName("legal_person_name")
    private String legalPersonName;

    @SerializedName("openid")
    private String openid;

    @SerializedName("role")
    private String role;

    @SerializedName("status")
    private Integer status;

    @SerializedName("auth_time")
    private Long authTime;

    @SerializedName("grant_time")
    private Long grantTime;

    @SerializedName("longitude")
    private BigDecimal longitude;

    @SerializedName("latitude")
    private BigDecimal latitude;

    @SerializedName("business_type")
    private List<String> businessType;

    @SerializedName("other_business_type")
    private String otherBusinessType;

    @SerializedName("staff_list")
    private List<Staff> staffList;
  }

  /** 门店员工信息。 */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Accessors(chain = true)
  public static class Staff implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 管理员/员工 openid。 */
    @SerializedName("openid")
    private String openid;

    /** 角色：1-管理员，2-员工。 */
    @SerializedName("role")
    private Integer role;

    /** 员工加入时间，管理员无该字段。 */
    @SerializedName("create_time")
    private Long createTime;
  }
}
