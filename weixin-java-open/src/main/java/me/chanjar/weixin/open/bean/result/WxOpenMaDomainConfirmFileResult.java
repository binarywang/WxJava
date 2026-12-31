package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;

/**
 * 业务域名校验文件
 *
 * @author <a href="https://github.com/vostro2013">vostro2013</a>
 * @date 2023/06/06
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = {"fileContent"})
public class WxOpenMaDomainConfirmFileResult extends WxOpenResult {
  private static final long serialVersionUID = -4920184726109482711L;
  /**
   * 文件名
   */
  @SerializedName("file_name")
  private String fileName;

  /**
   * 文件内容
   */
  @SerializedName("file_content")
  private String fileContent;

  public static WxOpenMaDomainConfirmFileResult fromJson(String json) {
    return WxGsonBuilder.create().fromJson(json, WxOpenMaDomainConfirmFileResult.class);
  }
}
