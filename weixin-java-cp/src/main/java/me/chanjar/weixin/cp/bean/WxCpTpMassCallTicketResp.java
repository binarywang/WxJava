package me.chanjar.weixin.cp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 获取接口大批量调用凭据响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/96168">获取接口大批量调用凭据</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "massCallTicket")
public class WxCpTpMassCallTicketResp extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 大批量调用凭据.
   */
  @SerializedName("mass_call_ticket")
  private String massCallTicket;

  public static WxCpTpMassCallTicketResp fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpMassCallTicketResp.class);
  }
}
