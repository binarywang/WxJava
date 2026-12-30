package me.chanjar.weixin.cp.bean.oa.wedrive;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 微盘分块上传分片请求（/cgi-bin/wedrive/file_upload_part）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/98004">文件分块上传</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpWeDriveFileUploadPartRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 文件上传凭证，由 file_upload_init 接口返回.
   */
  @SerializedName("upload_key")
  private String uploadKey;

  /**
   * 文件分块号，从 1 开始，对应 block_sha 中的顺序.
   */
  @SerializedName("index")
  private Integer index;

  /**
   * 当前分块内容经过 Base64 编码后的纯文本字符串（不含 data URI 前缀）.
   */
  @SerializedName("file_base64_content")
  private String fileBase64Content;

  /**
   * 序列化为 JSON 字符串.
   *
   * @return JSON 字符串
   */
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
