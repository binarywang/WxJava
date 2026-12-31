package cn.binarywang.wx.miniapp.bean.delivery;

import cn.binarywang.wx.miniapp.bean.delivery.base.WxMaDeliveryBaseRequest;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.math.BigDecimal;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 微信小程序即时配送 添加小费接口 请求参数.
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/immediate-delivery/deliver-by-business/api_addtips.html">添加小费</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Accessors(chain = true)
public class AddTipRequest extends WxMaDeliveryBaseRequest implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * 配送单id.
   * <pre>
   * 是否必填：是
   * </pre>
   */
  @SerializedName("waybill_id")
  private String waybillId;

  /**
   * 小费金额(单位：元) 各家配送公司最大值不同.
   * <pre>
   * 是否必填：是
   * </pre>
   */
  @SerializedName("tips")
  private BigDecimal tips;

  /**
   * 备注.
   * <pre>
   * 是否必填：是
   * </pre>
   */
  @SerializedName("remark")
  private String remark;
}
