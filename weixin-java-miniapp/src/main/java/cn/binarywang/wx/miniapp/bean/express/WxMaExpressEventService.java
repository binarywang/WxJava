package cn.binarywang.wx.miniapp.bean.express;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;

/**
 * 物流助手下单事件服务类型（add_waybill）.
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/Request_an_order_event.html">请求下单事件</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
public class WxMaExpressEventService implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 服务类型 ID. */
  @SerializedName("ServiceType")
  @WxXmlAlias("ServiceType")
  private Integer serviceType;

  /** 服务名称. */
  @SerializedName("ServiceName")
  @WxXmlAlias("ServiceName")
  @WxXmlCData
  private String serviceName;
}
