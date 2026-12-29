package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

/**
 * 微信开放平台批量代云开发数据库导入或导出任务返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxOpenTcbDbMigrationJobResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 导入或导出任务 ID.
   */
  @SerializedName("job_id")
  private Long jobId;
}
