package me.chanjar.weixin.cp.bean.chatdata;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 上传临时文件到数据专区响应（/cgi-bin/chatdata/upload_media）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/100174">上传临时文件到专区</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpChatDataUploadMediaResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 文件类型，目前仅支持 file.
   */
  @SerializedName("type")
  private String type;

  /**
   * 文件上传后获取的唯一标识，3 天内有效.
   */
  @SerializedName("media_id")
  private String mediaId;

  /**
   * 文件上传时间戳.
   */
  @SerializedName("created_at")
  private String createdAt;

  public static WxCpChatDataUploadMediaResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpChatDataUploadMediaResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
