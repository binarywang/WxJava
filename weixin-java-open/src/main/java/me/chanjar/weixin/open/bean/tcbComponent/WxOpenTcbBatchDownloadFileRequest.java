package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 微信开放平台批量代云开发获取下载文件链接请求参数.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenTcbBatchDownloadFileRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 云环境 ID（必填）. */
  @SerializedName("env")
  private String env;

  /** 文件列表（必填）. */
  @SerializedName("file_list")
  private List<FileDownloadItem> fileList;

  /**
   * 待下载文件请求项.
   */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class FileDownloadItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 文件 ID（必填）. */
    @SerializedName("fileid")
    private String fileId;

    /** 下载链接有效期，单位秒（必填）. */
    @SerializedName("max_age")
    private Long maxAge;
  }
}
