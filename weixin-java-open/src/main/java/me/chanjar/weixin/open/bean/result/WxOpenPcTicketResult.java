package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;

/**
 * 微信开放平台网站应用 PC OpenSDK 调用票据返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxOpenPcTicketResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 获取到的一次性接口调用票据（5 分钟内有效，仅可调用一次网站应用接口）.
   */
  @SerializedName("ticket")
  private String ticket;

  /**
   * @return 响应成功且包含非空 ticket
   */
  @Override
  public boolean isSuccess() {
    return (errcode == null || super.isSuccess()) && StringUtils.isNotBlank(ticket);
  }

  @Override
  public String toString() {
    return "WxOpenPcTicketResult(success=" + isSuccess() + ")";
  }
}
