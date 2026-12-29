package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

/**
 * 微信开放平台批量代云开发获取上传文件链接返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public class WxOpenTcbUploadFileResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 上传 URL.
   */
  @SerializedName("url")
  private String url;

  /**
   * COS 安全 Token（对应请求头 x-cos-security-token）.
   */
  @SerializedName("token")
  private String token;

  /**
   * COS 签名授权信息（对应表单字段 Signature）.
   */
  @SerializedName("authorization")
  private String authorization;

  /**
   * 云文件 ID.
   */
  @SerializedName("file_id")
  private String fileId;

  /**
   * COS 文件 ID（对应表单字段 x-cos-meta-fileid）.
   */
  @SerializedName("cos_file_id")
  private String cosFileId;

  @Override
  public String toString() {
    return "WxOpenTcbUploadFileResult(errcode=" + getErrcode()
      + ", errmsg=" + getErrmsg()
      + ", fileId=" + fileId + ")";
  }
}
