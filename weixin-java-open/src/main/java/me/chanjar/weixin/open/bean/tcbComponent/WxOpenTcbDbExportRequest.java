package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 微信开放平台批量代云开发数据库导出请求参数.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenTcbDbExportRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 云环境 ID（必填）. */
  @SerializedName("env")
  private String env;

  /** 导出文件路径，文件会导出到公共云存储中（必填）. */
  @SerializedName("file_path")
  private String filePath;

  /** 导出文件类型：1 表示 JSON，2 表示 CSV（必填）. */
  @SerializedName("file_type")
  private Integer fileType;

  /** 导出条件查询语句（必填）. */
  @SerializedName("query")
  private String query;

  @Override
  public String toString() {
    return "WxOpenTcbDbExportRequest(env=" + env + ", filePath=" + filePath
      + ", fileType=" + fileType + ")";
  }
}
