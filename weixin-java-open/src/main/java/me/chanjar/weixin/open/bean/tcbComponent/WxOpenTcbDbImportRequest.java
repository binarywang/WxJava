package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 微信开放平台批量代云开发数据库导入请求参数.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenTcbDbImportRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 云环境 ID（必填）. */
  @SerializedName("env")
  private String env;

  /** 导入 collection 名（必填）. */
  @SerializedName("collection_name")
  private String collectionName;

  /** 导入文件路径，需先上传到同环境的存储中（必填）. */
  @SerializedName("file_path")
  private String filePath;

  /** 导入文件类型：1 表示 JSON，2 表示 CSV（必填）. */
  @SerializedName("file_type")
  private Integer fileType;

  /** 是否在遇到错误时停止导入（必填）. */
  @SerializedName("stop_on_error")
  private Boolean stopOnError;

  /** 冲突处理模式：1 表示 INSERT，2 表示 UPSERT（必填）. */
  @SerializedName("conflict_mode")
  private Integer conflictMode;
}
