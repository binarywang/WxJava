package cn.binarywang.wx.miniapp.bean.express;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;

/**
 * 物流助手-快递服务商事件物品详情（add_single_waybill / query_single_waybill_fee / query_single_waybill）.
 *
 * <p>文档：
 * <ul>
 *   <li><a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/shipping_capacity_order.html">运力下单</a></li>
 *   <li><a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/check_standard_shipping.html">通过收发件地址查询标准运费</a></li>
 *   <li><a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/query_waybill.html">查询运单</a></li>
 * </ul>
 * </p>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
public class WxMaExpressEventGoodDetail implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 货物总重量，单位千克(kg). */
  @SerializedName("Weight")
  @WxXmlAlias("Weight")
  private Double weight;

  /** 物品类型（0-文件类，1-电子产品类，2-办公用品/服装鞋帽箱包类，3-化妆品美容类，4-珠宝手表眼镜贵重饰品类，5-食品保健药品类，6-工艺品类，7-玩具乐器类，8-其他类）. */
  @SerializedName("Special")
  @WxXmlAlias("Special")
  private Integer special;
}
