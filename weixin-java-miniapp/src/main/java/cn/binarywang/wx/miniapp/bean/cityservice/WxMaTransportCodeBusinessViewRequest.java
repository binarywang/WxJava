package cn.binarywang.wx.miniapp.bean.cityservice;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 乘车码仿原生跳转请求。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/basic/api_transportcode_getbusinessview.html">仿原生跳转</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Accessors(chain = true)
public class WxMaTransportCodeBusinessViewRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 需要跳转的页面类型：
   * 0-新用户首页/欢迎页，1-乘车码页，2-已开通路线，3-个人中心，4-我的乘车记录，5-帮助，6-欠费记录。
   */
  @SerializedName("path_type")
  private Integer pathType;
}
