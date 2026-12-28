package me.chanjar.weixin.cp.bean.oa.meeting;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 会议背景图片。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMeetingBackgroundImage implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 图片内容MD5的十六进制表示。 */
  @SerializedName("image_md5")
  private String imageMd5;

  /** PNG图片地址。 */
  @SerializedName("image_url")
  private String imageUrl;
}
