package com.binarywang.wxjava.store.bean.kf;

import com.binarywang.wxjava.store.bean.base.WxStoreBaseResponse;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 工单分类及回复选项。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TicketClassConfigResponse extends WxStoreBaseResponse {
  private static final long serialVersionUID = 1L;

  @JsonProperty("mch_reply_options")
  private ReplyOptions mchReplyOptions;

  @Data
  public static class ReplyOptions implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("conf_list")
    private List<TicketClass> confList;
  }

  @Data
  public static class TicketClass implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("ticket_class_type")
    private Integer ticketClassType;

    @JsonProperty("ticket_class_name")
    private String ticketClassName;

    @JsonProperty("option_list")
    private List<ReplyOption> optionList;
  }

  @Data
  public static class ReplyOption implements Serializable {
    private static final long serialVersionUID = 1L;

    @JsonProperty("option_id")
    private Integer optionId;

    @JsonProperty("option_name")
    private String optionName;

    @JsonProperty("is_must_description")
    private Boolean isMustDescription;

    @JsonProperty("is_must_urls")
    private Boolean isMustUrls;

    @JsonProperty("is_must_confer_time")
    private Boolean isMustConferTime;
  }
}
