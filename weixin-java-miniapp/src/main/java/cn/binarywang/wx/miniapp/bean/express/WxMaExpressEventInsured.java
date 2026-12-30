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
 * 物流助手下单事件保价信息（add_waybill）.
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/Request_an_order_event.html">请求下单事件</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
public class WxMaExpressEventInsured implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 是否保价：0-不保价，1-保价. */
  @SerializedName("UseInsured")
  @WxXmlAlias("UseInsured")
  private Integer useInsured;

  /** 保价金额，单位分. */
  @SerializedName("InsuredValue")
  @WxXmlAlias("InsuredValue")
  private Long insuredValue;
}
