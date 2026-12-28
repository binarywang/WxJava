package me.chanjar.weixin.cp.bean.oa.mail;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;

/** 应用邮箱邮件原文。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMailContent extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /** EML原始内容，请勿记录到日志。 */
  @SerializedName("mail_data")
  private String mailData;
}
