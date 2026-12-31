package me.chanjar.weixin.cp.bean.oa.wedrive;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;

/**
 * 上传文件请求.
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"selectedTicket", "fileBase64Content"})
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxCpFileUploadRequest implements Serializable {
  private static final long serialVersionUID = -4960239393895754138L;

  /**
   * 保留原 4 参构造重载，确保向后兼容.
   */
  public WxCpFileUploadRequest(String spaceId, String fatherId, String fileName, String fileBase64Content) {
    this.spaceId = spaceId;
    this.fatherId = fatherId;
    this.fileName = fileName;
    this.fileBase64Content = fileBase64Content;
  }

  @SerializedName("spaceid")
  private String spaceId;

  @SerializedName("fatherid")
  private String fatherId;

  @SerializedName("selected_ticket")
  private String selectedTicket;

  @SerializedName("file_name")
  private String fileName;

  @SerializedName("file_base64_content")
  private String fileBase64Content;

  /**
   * From json wx cp file upload request.
   *
   * @param json the json
   * @return the wx cp file upload request
   */
  public static WxCpFileUploadRequest fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpFileUploadRequest.class);
  }

  /**
   * To json string.
   *
   * @return the string
   */
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

}
