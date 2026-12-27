package cn.binarywang.wx.miniapp.bean.xpay;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;
import com.google.gson.annotations.SerializedName;
import lombok.Data;

import java.io.Serializable;

/**
 * xpay_goods_deliver_notify 推送中的微信支付信息。
 */
@Data
public class WxMaXPayWeChatPayInfo implements Serializable {
  private static final long serialVersionUID = 7495157056049312108L;

  @SerializedName("MchOrderNo")
  @WxXmlAlias("MchOrderNo")
  @WxXmlCData
  private String mchOrderNo;
}
