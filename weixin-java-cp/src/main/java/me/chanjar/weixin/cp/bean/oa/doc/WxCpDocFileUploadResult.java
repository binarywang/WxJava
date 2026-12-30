package me.chanjar.weixin.cp.bean.oa.doc;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 文档上传文件与分块上传完成响应（/cgi-bin/wedoc/file_upload、/cgi-bin/wedoc/file_upload_finish）.
 * <p>官方文档:
 * <a href="https://developer.work.weixin.qq.com/document/path/101870">上传文件</a> /
 * <a href="https://developer.work.weixin.qq.com/document/path/101871">文件分块上传</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpDocFileUploadResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 上传后的文件访问 URL.
   */
  @SerializedName("file_url")
  private String fileUrl;

  /**
   * 从 JSON 字符串反序列化.
   *
   * @param json JSON 字符串
   * @return 响应对象
   */
  public static WxCpDocFileUploadResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpDocFileUploadResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
