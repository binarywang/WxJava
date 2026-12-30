package me.chanjar.weixin.cp.bean.oa.wedrive;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 微盘分块上传初始化请求（/cgi-bin/wedrive/file_upload_init）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/98004">文件分块上传</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpWeDriveFileUploadInitRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 空间 spaceid，与 fatherid 配合使用（与 selected_ticket 二选一必填其一）.
   */
  @SerializedName("spaceid")
  private String spaceId;

  /**
   * 当前目录的 fileid，根目录时为空间 spaceid（与 selected_ticket 二选一必填其一）.
   */
  @SerializedName("fatherid")
  private String fatherId;

  /**
   * 微盘和文件选择器 jsapi 返回的 selected_ticket（与 spaceid/fatherid 二选一必填其一）.
   */
  @SerializedName("selected_ticket")
  private String selectedTicket;

  /**
   * 文件名.
   */
  @SerializedName("file_name")
  private String fileName;

  /**
   * 文件大小（字节），最大支持 20G.
   */
  @SerializedName("size")
  private Long size;

  /**
   * 文件各分块的 cumulative SHA-1 摘要数组，每块大小固定为 2MB（最后一块不超过 2MB）.
   */
  @SerializedName("block_sha")
  private List<String> blockSha;

  /**
   * 文件创建完成时是否跳过推送微盘动态卡片，默认 false.
   */
  @SerializedName("skip_push_card")
  private Boolean skipPushCard;

  /**
   * 序列化为 JSON 字符串.
   *
   * @return JSON 字符串
   */
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
