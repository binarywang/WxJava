package cn.binarywang.wx.miniapp.bean.cityservice;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 城市服务消息通路发消息请求。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/basic/api_cityservice_sendmsgdata.html">消息通路发消息</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Accessors(chain = true)
public class WxMaCityServiceSendMsgDataRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 用户唯一标识（openid）。 */
  @SerializedName("openid")
  private String openid;

  /** 城市服务分配给公众号的模板 id。 */
  @SerializedName("biz_template_id")
  private String bizTemplateId;

  /** 结果页样式 id，含结果页必填。 */
  @SerializedName("result_page_style_id")
  private String resultPageStyleId;

  /** 办事记录样式 id，含办事记录必填。 */
  @SerializedName("deal_msg_style_id")
  private String dealMsgStyleId;

  /** 页卡样式 id，含页卡必填。 */
  @SerializedName("card_style_id")
  private String cardStyleId;

  /** 订单号，同一订单号的办事记录会合并。 */
  @SerializedName("order_no")
  private String orderNo;

  /** 跳转链接，用于服务通知、结果页、待办提醒，含结果页必填。 */
  @SerializedName("url")
  private String url;

  /** 模板 JSON 数据对象（可传入 Map、JsonObject 或自定义结构，字段值可使用 {@link TemplateDataItem}）。 */
  @SerializedName("data")
  private Object data;

  /** 模板数据项。 */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Accessors(chain = true)
  public static class TemplateDataItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 字段值。 */
    @SerializedName("value")
    private String value;

    /** 颜色（只对服务通知有效）。 */
    @SerializedName("color")
    private String color;
  }
}
