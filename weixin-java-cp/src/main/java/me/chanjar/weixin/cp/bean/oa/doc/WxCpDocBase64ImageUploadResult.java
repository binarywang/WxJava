package me.chanjar.weixin.cp.bean.oa.doc;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 文档新版上传图片响应（/cgi-bin/wedoc/image_upload）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/99933">上传图片</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpDocBase64ImageUploadResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 图片 URL，可用于 document/batch_update 的 insert_image.image_id.
   */
  @SerializedName("url")
  private String url;

  /**
   * 图片高度（像素）.
   */
  @SerializedName("height")
  private Integer height;

  /**
   * 图片宽度（像素）.
   */
  @SerializedName("width")
  private Integer width;

  /**
   * 图片大小（字节）.
   */
  @SerializedName("size")
  private Long size;

  /**
   * 从 JSON 字符串反序列化.
   *
   * @param json JSON 字符串
   * @return 响应对象
   */
  public static WxCpDocBase64ImageUploadResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpDocBase64ImageUploadResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
