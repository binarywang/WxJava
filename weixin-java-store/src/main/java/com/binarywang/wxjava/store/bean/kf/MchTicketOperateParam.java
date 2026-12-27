package com.binarywang.wxjava.store.bean.kf;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Data;

/** 商户处理工单，补充说明和协商时间按回复选项要求填写。 */
@Data
public class MchTicketOperateParam implements Serializable {
  private static final long serialVersionUID = 1L;

  @JsonProperty("ticket_id")
  private String ticketId;

  /** 分类配置中的选项ID */
  @JsonProperty("reply_option")
  private Integer replyOption;

  @JsonProperty("description")
  private String description;

  /** 协商时间（秒级时间戳） */
  @JsonProperty("confer_time")
  private Long conferTime;
}
