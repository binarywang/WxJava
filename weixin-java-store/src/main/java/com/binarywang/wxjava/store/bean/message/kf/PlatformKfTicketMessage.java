package com.binarywang.wxjava.store.bean.message.kf;

import com.binarywang.wxjava.store.message.WxStoreMessage;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 客诉工单通知消息（ec_platform_kf_create_mch_ticket / ec_platform_kf_ticket_timeout）.
 * <p>
 * 官方文档：
 * <ul>
 *   <li><a href="https://developers.weixin.qq.com/doc/store/shop/notify/platformkf/ec_platform_kf_create_mch_ticket.html">工单创建通知</a></li>
 *   <li><a href="https://developers.weixin.qq.com/doc/store/shop/notify/platformkf/ec_platform_kf_ticket_timeout.html">工单超时通知</a></li>
 * </ul>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JacksonXmlRootElement(localName = "xml")
public class PlatformKfTicketMessage extends WxStoreMessage {
  private static final long serialVersionUID = 1L;

  /**
   * 工单请求数据主体
   */
  @JsonProperty("request_data")
  @JacksonXmlProperty(localName = "request_data")
  private TicketRequestData requestData;

  @Override
  public String toString() {
    return "PlatformKfTicketMessage(msgType=" + getMsgType() + ", event=" + getEvent() + ")";
  }

  /**
   * 工单请求数据
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @EqualsAndHashCode
  public static class TicketRequestData implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 工单 ID
     */
    @JsonProperty("ticket_id")
    @JacksonXmlProperty(localName = "ticket_id")
    private String ticketId;
  }
}
