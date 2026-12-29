package cn.binarywang.wx.miniapp.bean.cityservice;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 城市服务消息通路发消息响应。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/basic/api_cityservice_sendmsgdata.html">消息通路发消息</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class WxMaCityServiceSendMsgDataResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 需跳转至该 url 替代原有服务结果页面；未传 result_page_style_id 时返回为空。 */
  @SerializedName("result_page_url")
  private String resultPageUrl;
}
