package me.chanjar.weixin.cp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 异步通讯录id转译请求参数.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/91846">异步通讯录id转译</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString
@Accessors(chain = true)
public class WxCpTpContactIdTranslateRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 授权企业corpid.
   */
  @SerializedName("auth_corpid")
  private String authCorpId;

  /**
   * 需要转译的文件media_id列表，不超过20个文件.
   */
  @SerializedName("media_id_list")
  private List<String> mediaIdList;

  /**
   * 转译完打包的文件名（不带后缀）.
   */
  @SerializedName("output_file_name")
  private String outputFileName;

  /**
   * 输出文件格式（目前仅支持pdf）.
   */
  @SerializedName("output_file_format")
  private String outputFileFormat;

  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
