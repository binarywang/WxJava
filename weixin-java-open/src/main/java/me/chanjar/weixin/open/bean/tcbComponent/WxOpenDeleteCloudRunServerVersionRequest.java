package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 微信开放平台删除微信云托管服务版本请求参数.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenDeleteCloudRunServerVersionRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 环境 ID（必填）. */
  @SerializedName("env_id")
  private String envId;

  /** 服务名称（必填）. */
  @SerializedName("server_name")
  private String serverName;

  /** 版本名称（必填）. */
  @SerializedName("version_name")
  private String versionName;

  /** 是否删除服务，仅最后一个版本时生效（可选）. */
  @SerializedName("is_delete_server")
  private Boolean isDeleteServer;

  /** 是否删除镜像，仅删除服务时生效（可选）. */
  @SerializedName("is_delete_image")
  private Boolean isDeleteImage;
}
