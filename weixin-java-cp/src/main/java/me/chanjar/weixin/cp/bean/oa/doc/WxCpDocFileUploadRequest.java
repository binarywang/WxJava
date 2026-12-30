package me.chanjar.weixin.cp.bean.oa.doc;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 文档上传文件请求（/cgi-bin/wedoc/file_upload）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101870">上传文件</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpDocFileUploadRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 文档的 docid（必填）.
   */
  @SerializedName("docid")
  private String docId;

  /**
   * 文件名称，长度不超过 255 字符（英文算 1 个字符，汉字算 2 个字符）（必填）.
   */
  @SerializedName("file_name")
  private String fileName;

  /**
   * 文件内容经过 Base64 编码后的字符串，原始文件大小不超过 10MB（必填）.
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
