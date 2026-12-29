package me.chanjar.weixin.mp.bean.nontax;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 微信非税缴费-缴费支付下单返回结果.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/nontaxpay/api_nontaxunifiedorder.html">缴费支付下单</a>
 * <br>注：当前微信官方服务号文档页面展示的返回参数与“查询应收信息”一致，未额外公开其他下单返回字段，本结果类严格按官方文档当前已公开字段映射。
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class WxMpNontaxUnifiedOrderResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 返回码
   */
  @SerializedName("errcode")
  private Integer errcode;

  /**
   * 返回码描述
   */
  @SerializedName("errmsg")
  private String errmsg;

  /**
   * 用户姓名（敏感信息）
   */
  @SerializedName("user_name")
  private String userName;

  /**
   * 总金额，单位为分
   */
  @SerializedName("fee")
  private Long fee;

  /**
   * 缴费子项目详情
   */
  @SerializedName("items")
  private List<WxMpNontaxFeeItem> items;

  /**
   * 缴费通知书编号
   */
  @SerializedName("payment_notice_no")
  private String paymentNoticeNo;

  /**
   * 执收单位编码
   */
  @SerializedName("department_code")
  private String departmentCode;

  /**
   * 执收单位名称
   */
  @SerializedName("department_name")
  private String departmentName;

  /**
   * 通知书类型
   */
  @SerializedName("payment_notice_type")
  private Integer paymentNoticeType;

  /**
   * 行政区划代码
   */
  @SerializedName("region_code")
  private String regionCode;

  /**
   * 缴费通知书创建时间（时间戳，单位为秒）
   */
  @SerializedName("payment_notice_create_time")
  private Long paymentNoticeCreateTime;

  /**
   * 限缴日期，格式 YYYYMMDD
   */
  @SerializedName("payment_expire_date")
  private String paymentExpireDate;

  public static WxMpNontaxUnifiedOrderResult fromJson(String json) {
    return WxMpGsonBuilder.create().fromJson(json, WxMpNontaxUnifiedOrderResult.class);
  }
}
