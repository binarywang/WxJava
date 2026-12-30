package me.chanjar.weixin.cp.bean.oa.doc;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 文档分块上传初始化响应（/cgi-bin/wedoc/file_upload_init）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101871">文件分块上传</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpDocFileUploadInitResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 是否命中秒传；命中时直接返回 file_url，无需再调用分片上传与完成接口.
   */
  @SerializedName("hit_exist")
  private Boolean hitExist;

  /**
   * 分块上传凭证，未命中秒传时返回.
   */
  @SerializedName("upload_key")
  private String uploadKey;

  /**
   * 文件访问 URL，命中秒传时返回.
   */
  @SerializedName("file_url")
  private String fileUrl;

  /**
   * 从 JSON 字符串反序列化.
   *
   * @param json JSON 字符串
   * @return 响应对象
   */
  public static WxCpDocFileUploadInitResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpDocFileUploadInitResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
