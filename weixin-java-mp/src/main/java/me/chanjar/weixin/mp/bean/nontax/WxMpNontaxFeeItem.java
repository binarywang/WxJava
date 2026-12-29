package me.chanjar.weixin.mp.bean.nontax;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 微信非税缴费-缴费子项目详情.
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
public class WxMpNontaxFeeItem implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 项目号，如 1，2，3（必填）
   */
  @SerializedName("no")
  private Integer no;

  /**
   * 项目编码（必填）
   */
  @SerializedName("item_id")
  private String itemId;

  /**
   * 项目名称（必填）
   */
  @SerializedName("item_name")
  private String itemName;

  /**
   * 滞纳金，单位为分（选填）
   */
  @SerializedName("overdue")
  private Long overdue;

  /**
   * 加罚金额，单位为分（选填）
   */
  @SerializedName("penalty")
  private Long penalty;

  /**
   * 金额（包含滞纳金和加罚金额），单位为分（必填）
   */
  @SerializedName("fee")
  private Long fee;
}
