package me.chanjar.weixin.cp.bean.oa.wedrive;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 微盘分块上传初始化响应（/cgi-bin/wedrive/file_upload_init）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/98004">文件分块上传</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpWeDriveFileUploadInitResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 是否命中秒传；若为 true 则直接返回 fileid，无需继续调用分片上传与完成接口.
   */
  @SerializedName("hit_exist")
  private Boolean hitExist;

  /**
   * 文件上传凭证，未命中秒传时返回，供分块上传与完成接口使用.
   */
  @SerializedName("upload_key")
  private String uploadKey;

  /**
   * 文件 ID，命中秒传时返回.
   */
  @SerializedName("fileid")
  private String fileId;

  /**
   * 从 JSON 字符串反序列化.
   *
   * @param json JSON 字符串
   * @return 响应对象
   */
  public static WxCpWeDriveFileUploadInitResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpWeDriveFileUploadInitResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
