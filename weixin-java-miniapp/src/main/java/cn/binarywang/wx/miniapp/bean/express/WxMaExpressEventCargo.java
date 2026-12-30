package cn.binarywang.wx.miniapp.bean.express;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;
import me.chanjar.weixin.common.util.xml.WxXmlImplicit;

/**
 * 物流助手下单事件包裹信息（add_waybill）.
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/express/provider/Request_an_order_event.html">请求下单事件</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
@Accessors(chain = true)
public class WxMaExpressEventCargo implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 货物总重量，单位千克(kg). */
  @SerializedName("Weight")
  @WxXmlAlias("Weight")
  private Double weight;

  /** 货物长度，单位厘米(cm). */
  @SerializedName("Space_X")
  @WxXmlAlias("Space_X")
  private Double spaceX;

  /** 货物宽度，单位厘米(cm). */
  @SerializedName("Space_Y")
  @WxXmlAlias("Space_Y")
  private Double spaceY;

  /** 货物高度，单位厘米(cm). */
  @SerializedName("Space_Z")
  @WxXmlAlias("Space_Z")
  private Double spaceZ;

  /** 货物数量. */
  @SerializedName("Count")
  @WxXmlAlias("Count")
  private Integer count;

  /** 货物明细列表. */
  @SerializedName("DetailList")
  @WxXmlAlias("DetailList")
  @WxXmlImplicit
  private List<CargoDetail> detailList;

  /** 包裹货物明细项. */
  @Getter
  @Setter
  @EqualsAndHashCode
  @NoArgsConstructor
  @Accessors(chain = true)
  public static class CargoDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 商品名称. */
    @SerializedName("Name")
    @WxXmlAlias("Name")
    @WxXmlCData
    private String name;

    /** 商品数量. */
    @SerializedName("Count")
    @WxXmlAlias("Count")
    private Integer count;
  }
}
