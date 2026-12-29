package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 微信云托管服务镜像信息.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenCloudRunImageInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 镜像仓库名称.
   */
  @SerializedName("repository_name")
  private String repositoryName;

  /**
   * 是否公有.
   */
  @SerializedName("is_public")
  private Boolean isPublic;

  /**
   * 镜像 tag 名称.
   */
  @SerializedName("tag_name")
  private String tagName;

  /**
   * 镜像 server.
   */
  @SerializedName("server_addr")
  private String serverAddr;

  /**
   * 镜像拉取地址.
   */
  @SerializedName("image_url")
  private String imageUrl;
}
