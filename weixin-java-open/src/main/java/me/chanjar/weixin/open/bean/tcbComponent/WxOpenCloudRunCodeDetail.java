package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 微信云托管代码仓库拉取详情.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenCloudRunCodeDetail implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 仓库名称对象.
   */
  @SerializedName("name")
  private RepoName name;

  /**
   * 仓库 URL.
   */
  @SerializedName("url")
  private String url;

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class RepoName implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * repo 名称.
     */
    @SerializedName("name")
    private String name;

    /**
     * repo 完整全名.
     */
    @SerializedName("full_name")
    private String fullName;
  }
}
