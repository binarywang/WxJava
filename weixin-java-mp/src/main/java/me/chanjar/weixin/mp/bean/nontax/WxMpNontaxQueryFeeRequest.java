package me.chanjar.weixin.mp.bean.nontax;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.bean.ToJson;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;

import java.io.Serializable;

/**
 * 微信非税缴费-查询应收信息请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/nontaxpay/api_nontaxqueryfee.html">查询应收信息</a>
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
public class WxMpNontaxQueryFeeRequest implements ToJson, Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 公众号 appid；未传时尝试从配置自动填充
   */
  @SerializedName("appid")
  private String appid;

  /**
   * 服务 id（必填）
   */
  @SerializedName("service_id")
  private Long serviceId;

  /**
   * 银行 id（由微信非税平台分配的全局唯一 id），不指定时在已配置的银行列表中随机选择（选填）
   */
  @SerializedName("bank_id")
  private String bankId;

  /**
   * 缴费通知书编号（必填）
   */
  @SerializedName("payment_notice_no")
  private String paymentNoticeNo;

  /**
   * 执收单位编码（必填）
   */
  @SerializedName("department_code")
  private String departmentCode;

  /**
   * 通知书类型，1：普通通知书类型；2：处罚通知书类型（选填）
   */
  @SerializedName("payment_notice_type")
  private Integer paymentNoticeType;

  /**
   * 行政区划代码（必填）
   */
  @SerializedName("region_code")
  private String regionCode;

  @Override
  public String toJson() {
    return WxMpGsonBuilder.create().toJson(this);
  }
}
