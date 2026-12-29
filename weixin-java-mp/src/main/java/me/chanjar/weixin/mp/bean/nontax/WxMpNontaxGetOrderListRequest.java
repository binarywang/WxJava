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
 * 微信非税缴费-获取缴费订单列表请求参数.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/nontaxpay/api_nontaxgetorderlist.html">获取缴费订单列表</a>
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
public class WxMpNontaxGetOrderListRequest implements ToJson, Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 公众号 appid；未传时尝试从配置自动填充
   */
  @SerializedName("appid")
  private String appid;

  /**
   * 行政区划代码（必填）
   */
  @SerializedName("region_code")
  private String regionCode;

  /**
   * 执收单位编码（必填）
   */
  @SerializedName("department_code")
  private String departmentCode;

  /**
   * 缴费通知书编号（选填）
   */
  @SerializedName("payment_notice_no")
  private String paymentNoticeNo;

  @Override
  public String toJson() {
    return WxMpGsonBuilder.create().toJson(this);
  }
}
