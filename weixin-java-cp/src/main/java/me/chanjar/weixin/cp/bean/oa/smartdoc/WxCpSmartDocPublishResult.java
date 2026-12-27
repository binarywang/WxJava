package me.chanjar.weixin.cp.bean.oa.smartdoc;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 智能文档发布信息。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpSmartDocPublishResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("share_code")
  private String shareCode;

  @SerializedName("publish_url")
  private String publishUrl;

  @SerializedName("version")
  private Long version;

  /** 秒级时间戳。 */
  @SerializedName("publish_time")
  private Long publishTime;

  @SerializedName("publish_doc_title")
  private String publishDocTitle;
}
