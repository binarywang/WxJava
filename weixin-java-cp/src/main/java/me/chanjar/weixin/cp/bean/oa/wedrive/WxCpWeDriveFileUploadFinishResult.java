package me.chanjar.weixin.cp.bean.oa.wedrive;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 微盘分块上传完成响应（/cgi-bin/wedrive/file_upload_finish）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/98004">文件分块上传</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpWeDriveFileUploadFinishResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 上传完成后的文件 fileid.
   */
  @SerializedName("fileid")
  private String fileId;

  /**
   * 从 JSON 字符串反序列化.
   *
   * @param json JSON 字符串
   * @return 响应对象
   */
  public static WxCpWeDriveFileUploadFinishResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpWeDriveFileUploadFinishResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
