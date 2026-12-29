package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

import java.io.Serializable;
import java.util.List;

/**
 * 微信开放平台批量代云开发获取下载文件链接返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public class WxOpenTcbBatchDownloadFileResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 文件下载链接列表.
   */
  @SerializedName("file_list")
  private List<FileDownloadInfo> fileList;

  @Override
  public String toString() {
    return "WxOpenTcbBatchDownloadFileResult(errcode=" + getErrcode()
      + ", errmsg=" + getErrmsg()
      + ", fileListSize=" + (fileList == null ? 0 : fileList.size()) + ")";
  }

  /**
   * 单个文件下载链接信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  public static class FileDownloadInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 文件 ID.
     */
    @SerializedName("fileid")
    private String fileId;

    /**
     * 下载 URL.
     */
    @SerializedName("download_url")
    private String downloadUrl;

    /**
     * 状态码.
     */
    @SerializedName("status")
    private Integer status;

    /**
     * 错误信息.
     */
    @SerializedName("errmsg")
    private String errmsg;

    @Override
    public String toString() {
      return "FileDownloadInfo(fileId=" + fileId
        + ", status=" + status
        + ", errmsg=" + errmsg + ")";
    }
  }
}
