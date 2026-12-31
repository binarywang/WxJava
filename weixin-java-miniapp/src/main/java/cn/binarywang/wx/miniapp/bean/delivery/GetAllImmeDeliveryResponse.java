package cn.binarywang.wx.miniapp.bean.delivery;

import cn.binarywang.wx.miniapp.bean.delivery.base.WxMaDeliveryBaseResponse;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 微信小程序即时配送 获取已支持的配送公司列表 响应参数.
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/immediate-delivery/deliver-by-business/api_getallimmedelivery.html">获取已支持的配送公司列表</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Accessors(chain = true)
public class GetAllImmeDeliveryResponse extends WxMaDeliveryBaseResponse implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * 配送公司列表.
   */
  @SerializedName("list")
  private List<DeliveryCompany> list;

  /**
   * 配送公司信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @Accessors(chain = true)
  public static class DeliveryCompany implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 配送公司Id.
     */
    @SerializedName("delivery_id")
    private String deliveryId;

    /**
     * 配送公司名称.
     */
    @SerializedName("delivery_name")
    private String deliveryName;
  }
}
