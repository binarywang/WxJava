package me.chanjar.weixin.cp.bean.oa.doc;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 文档分块上传初始化请求（/cgi-bin/wedoc/file_upload_init）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101871">文件分块上传</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpDocFileUploadInitRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 文档的 docid（必填）.
   */
  @SerializedName("docid")
  private String docId;

  /**
   * 文件名称（必填）.
   */
  @SerializedName("file_name")
  private String fileName;

  /**
   * 文件大小（字节）（必填）.
   */
  @SerializedName("size")
  private Long size;

  /**
   * 文件各分块的 cumulative SHA-1 摘要列表（必填）.
   */
  @SerializedName("block_sha")
  private List<String> blockSha;

  /**
   * 序列化为 JSON 字符串.
   *
   * @return JSON 字符串
   */
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
