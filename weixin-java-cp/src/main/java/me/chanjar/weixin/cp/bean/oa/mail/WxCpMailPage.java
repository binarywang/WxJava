package me.chanjar.weixin.cp.bean.oa.mail;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

import java.io.Serializable;
import java.util.List;

/** 应用收件箱邮件分页。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMailPage extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** 下次请求的游标。 */
  @SerializedName("next_cursor")
  private String nextCursor;

  /** 1表示还有更多邮件，0表示已结束。 */
  @SerializedName("has_more")
  private Integer hasMore;

  @SerializedName("mail_list")
  private List<Mail> mailList;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Mail implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("mail_id")
    private String mailId;
  }
}
