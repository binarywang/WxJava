package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 微信云托管 CFS/NFS 挂载信息.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenCloudRunMountVolumeInfo implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 资源名.
   */
  @SerializedName("name")
  private String name;

  /**
   * 挂载路径.
   */
  @SerializedName("mount_path")
  private String mountPath;

  /**
   * 是否只读.
   */
  @SerializedName("read_only")
  private Boolean readOnly;

  /**
   * NFS 挂载信息列表.
   */
  @SerializedName("nfs_volumes")
  private List<NfsVolume> nfsVolumes;

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class NfsVolume implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * NFS 挂载 Server.
     */
    @SerializedName("server")
    private String server;

    /**
     * Server 路径.
     */
    @SerializedName("path")
    private String path;

    /**
     * 是否只读.
     */
    @SerializedName("read_only")
    private Boolean readOnly;

    /**
     * secret 名称.
     */
    @SerializedName("secret_name")
    private String secretName;

    /**
     * 临时目录开关.
     */
    @SerializedName("enable_empty_dir_volume")
    private Boolean enableEmptyDirVolume;
  }
}
