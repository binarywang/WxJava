package cn.binarywang.wx.miniapp.bean.xpay;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;
import com.google.gson.annotations.SerializedName;
import lombok.Data;

import java.io.Serializable;

/**
 * xpay_goods_deliver_notify 推送中的道具信息。
 */
@Data
public class WxMaXPayGoodsInfo implements Serializable {
  private static final long serialVersionUID = 7495157056049312108L;

  @SerializedName("ProductId")
  @WxXmlAlias("ProductId")
  @WxXmlCData
  private String productId;

  @SerializedName("Quantity")
  @WxXmlAlias("Quantity")
  private Integer quantity;
}
