package me.chanjar.weixin.cp.bean.chatdata;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 成员会话组件敏感信息隐藏配置（100139）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/100139">会话组件敏感信息隐藏设置</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpChatDataHideSensitiveInfoConfig implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 是否隐藏手机号，未设置时默认 false.
   */
  @SerializedName("hide_mobile")
  private Boolean hideMobile;

  /**
   * 是否隐藏身份证号，未设置时默认 false.
   */
  @SerializedName("hide_idcard")
  private Boolean hideIdcard;

  /**
   * 是否隐藏银行卡号，未设置时默认 false.
   */
  @SerializedName("hide_bankno")
  private Boolean hideBankno;
}
