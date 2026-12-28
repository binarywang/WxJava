package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 用户专属参会链接。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingCustomerLinks extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("meeting_short_url_customer_data_list")
  private List<Link> meetingShortUrlCustomerDataList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Link implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 创建链接时指定的用户专属字段。 */
    @SerializedName("customer_data")
    private String customerData;

    /** 用户专属参会链接。 */
    @SerializedName("meeting_short_url")
    private String meetingShortUrl;
  }
}
