package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

/**
 * 微信开放平台批量代云开发数据库导入或导出状态查询结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public class WxOpenTcbDbMigrationStateResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 导出或导入状态（例如 success、fail、migrating）.
   */
  @SerializedName("status")
  private String status;

  /**
   * 成功记录数.
   */
  @SerializedName("record_success")
  private Long recordSuccess;

  /**
   * 失败记录数.
   */
  @SerializedName("record_fail")
  private Long recordFail;

  /**
   * 错误信息.
   */
  @SerializedName("error_msg")
  private String errorMsg;

  /**
   * 导出文件临时下载地址.
   */
  @SerializedName("file_url")
  private String fileUrl;

  @Override
  public String toString() {
    return "WxOpenTcbDbMigrationStateResult(errcode=" + getErrcode()
      + ", errmsg=" + getErrmsg()
      + ", status=" + status
      + ", recordSuccess=" + recordSuccess
      + ", recordFail=" + recordFail
      + ", errorMsg=" + errorMsg + ")";
  }
}
