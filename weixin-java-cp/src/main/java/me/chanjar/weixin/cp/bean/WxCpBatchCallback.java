package me.chanjar.weixin.cp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 异步批量导入接口回调信息配置.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/90980">增量更新成员</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString(exclude = {"url", "token", "encodingAesKey"})
public class WxCpBatchCallback implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 企业应用接收企业微信推送请求的访问协议和地址，支持http或https协议.
   */
  @SerializedName("url")
  private String url;

  /**
   * 用于生成签名.
   */
  @SerializedName("token")
  private String token;

  /**
   * 用于消息体的加密，是AES密钥的Base64编码.
   */
  @SerializedName("encodingaeskey")
  private String encodingAesKey;
}
