package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

import java.io.Serializable;
import java.util.List;

/**
 * 微信开放平台批量代云开发获取静态网站文件列表返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxOpenTcbStaticFileListResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 文件信息列表.
   */
  @SerializedName("contents")
  private List<FileItem> contents;

  /**
   * 返回内容是否被截断.
   */
  @SerializedName("is_truncated")
  private Boolean isTruncated;

  /**
   * 静态网站文件信息项.
   */
  @Data
  public static class FileItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 文件名称.
     */
    @SerializedName("key")
    private String key;

    /**
     * 上次修改时间.
     */
    @SerializedName("last_modified")
    private String lastModified;

    /**
     * 文件的 MD5.
     */
    @SerializedName("md5")
    private String md5;

    /**
     * 文件大小（字节，字符串形式）.
     */
    @SerializedName("size")
    private String size;
  }
}
