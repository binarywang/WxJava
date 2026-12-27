package cn.binarywang.wx.miniapp.bean.express.request;

import cn.binarywang.wx.miniapp.bean.delivery.WaybillGoodsInfo;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 更新物流消息组件物品信息的请求。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaExpressUpdateFollowWaybillGoodsRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 订阅物流消息时获得的查询 ID。 */
  @SerializedName("waybill_token")
  private String waybillToken;
  /** 用户 OpenID，官方请求示例包含此字段。 */
  private String openid;
  /** 商品列表。 */
  @SerializedName("goods_info")
  private WaybillGoodsInfo goodsInfo;
}
