package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

import java.io.Serializable;
import java.util.List;

/**
 * 微信开放平台批量代云开发删除云存储文件返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxOpenTcbBatchDeleteFileResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 删除结果列表.
   */
  @SerializedName("delete_list")
  private List<DeleteFileItem> deleteList;

  /**
   * 单个文件删除状态信息.
   */
  @Data
  public static class DeleteFileItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 文件 ID.
     */
    @SerializedName("fileid")
    private String fileId;

    /**
     * 状态码（0 表示成功）.
     */
    @SerializedName("status")
    private Integer status;

    /**
     * 该文件错误信息.
     */
    @SerializedName("errmsg")
    private String errmsg;
  }
}
