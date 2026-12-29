package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 微信开放平台创建微信云托管服务版本请求参数.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenCreateCloudRunServerVersionRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 环境 ID（必填）. */
  @SerializedName("env_id")
  private String envId;

  /** 上传方式枚举：package/repository/image/jar/war（必填）. */
  @SerializedName("upload_type")
  private String uploadType;

  /** 流量占比（必填）. */
  @SerializedName("flow_ratio")
  private Integer flowRatio;

  /** CPU 大小，单位：核（必填）. */
  @SerializedName("cpu")
  private Double cpu;

  /** 内存大小，单位：G（必填）. */
  @SerializedName("mem")
  private Double mem;

  /** 最小副本数，最小值 0（必填）. */
  @SerializedName("min_num")
  private Integer minNum;

  /** 最大副本数，最大值 50（必填）. */
  @SerializedName("max_num")
  private Integer maxNum;

  /** 策略类型，例如 cpu（必填）. */
  @SerializedName("policy_type")
  private String policyType;

  /** 策略阈值（必填）. */
  @SerializedName("policy_threshold")
  private Integer policyThreshold;

  /** 服务端口（必填）. */
  @SerializedName("container_port")
  private Integer containerPort;

  /** 服务名称（可选）. */
  @SerializedName("server_name")
  private String serverName;

  /** 仓库类型：coding/gitlab/github（可选）. */
  @SerializedName("repository_type")
  private String repositoryType;

  /** Dockerfile 地址（可选）. */
  @SerializedName("dockerfile_path")
  private String dockerfilePath;

  /** 构建目录（可选）. */
  @SerializedName("build_dir")
  private String buildDir;

  /** 环境变量 JSON 字符串（可选）. */
  @SerializedName("env_params")
  private String envParams;

  /** 仓库地址（可选）. */
  @SerializedName("repository")
  private String repository;

  /** 分支（可选）. */
  @SerializedName("branch")
  private String branch;

  /** 版本备注（可选）. */
  @SerializedName("version_remark")
  private String versionRemark;

  /** 代码包名称（可选）. */
  @SerializedName("package_name")
  private String packageName;

  /** 代码包版本（可选）. */
  @SerializedName("package_version")
  private String packageVersion;

  /** 镜像详情（可选）. */
  @SerializedName("image_info")
  private WxOpenCloudRunImageInfo imageInfo;

  /** 代码仓库拉取详情（可选）. */
  @SerializedName("code_detail")
  private WxOpenCloudRunCodeDetail codeDetail;

  /** 私有镜像秘钥信息（可选）. */
  @SerializedName("image_secret_info")
  private ImageSecretInfo imageSecretInfo;

  /** 私有镜像认证名称（可选）. */
  @SerializedName("image_pull_secret")
  private String imagePullSecret;

  /** 用户自定义采集日志路径（可选）. */
  @SerializedName("custom_logs")
  private String customLogs;

  /** 健康检查延迟启动时间，单位：秒（可选）. */
  @SerializedName("initial_delay_seconds")
  private Integer initialDelaySeconds;

  /** CFS 挂载信息（可选）. */
  @SerializedName("mount_volume_info")
  private List<WxOpenCloudRunMountVolumeInfo> mountVolumeInfo;

  /** 访问类型，4 代表只能微信链路访问（可选）. */
  @SerializedName("access_type")
  private Integer accessType;

  /** ES 信息（可选）. */
  @SerializedName("es_info")
  private WxOpenCloudRunEsInfo esInfo;

  /** 是否使用统一域名（可选）. */
  @SerializedName("enable_union")
  private Boolean enableUnion;

  /** 服务路径（可选）. */
  @SerializedName("server_path")
  private String serverPath;

  /** Sidecar 容器描述列表（可选）. */
  @SerializedName("sidecar_specs")
  private List<SidecarSpec> sidecarSpecs;

  /** 安全特性（可选）. */
  @SerializedName("security")
  private Security security;

  /** 服务磁盘挂载（可选）. */
  @SerializedName("service_volumes")
  private List<ServiceVolume> serviceVolumes;

  /** 数据卷挂载参数（可选）. */
  @SerializedName("service_volume_mounts")
  private List<ServiceVolumeMount> serviceVolumeMounts;

  /** 是否有 Dockerfile：0-default has, 1-has, 2-has not（可选）. */
  @SerializedName("has_dockerfile")
  private Integer hasDockerfile;

  /** 基础镜像（可选）. */
  @SerializedName("base_image")
  private String baseImage;

  /** 容器启动入口命令（可选）. */
  @SerializedName("entry_point")
  private String entryPoint;

  /** 仓库语言（可选）. */
  @SerializedName("repo_language")
  private String repoLanguage;

  /** 文件名（可选）. */
  @SerializedName("upload_filename")
  private String uploadFilename;

  /** 自动扩缩容策略组（可选）. */
  @SerializedName("policy_detail")
  private List<WxOpenCloudRunPolicyDetail> policyDetail;

  /** 是否创建 JnsGw：0-未传默认创建, 1-创建, 2-不创建（可选）. */
  @SerializedName("is_create_jns_gw")
  private Integer isCreateJnsGw;

  @Override
  public String toString() {
    return "WxOpenCreateCloudRunServerVersionRequest(envId=" + envId + ", serverName=" + serverName
      + ", uploadType=" + uploadType + ")";
  }

  /**
   * 私有镜像秘钥信息.
   */
  @Getter
  @Setter
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class ImageSecretInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("registry_server")
    private String registryServer;

    @SerializedName("user_name")
    private String userName;

    @SerializedName("password")
    private String password;

    @SerializedName("email")
    private String email;

    @Override
    public String toString() {
      return "ImageSecretInfo(registryServer=" + registryServer + ")";
    }
  }

  /**
   * Sidecar 容器描述.
   */
  @Getter
  @Setter
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class SidecarSpec implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("container_image")
    private String containerImage;

    @SerializedName("container_port")
    private Integer containerPort;

    @SerializedName("container_name")
    private String containerName;

    @SerializedName("env_var")
    private String envVar;

    @SerializedName("initial_delay_seconds")
    private Integer initialDelaySeconds;

    @SerializedName("cpu")
    private Double cpu;

    @SerializedName("mem")
    private Double mem;

    @SerializedName("security")
    private Security security;

    @SerializedName("volume_mount_infos")
    private List<WxOpenCloudRunMountVolumeInfo> volumeMountInfos;

    @Override
    public String toString() {
      return "SidecarSpec(containerName=" + containerName + ", containerImage=" + containerImage + ")";
    }
  }

  /**
   * 容器安全特性.
   */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class Security implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("capabilities")
    private Capabilities capabilities;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Accessors(chain = true)
    public static class Capabilities implements Serializable {
      private static final long serialVersionUID = 1L;

      @SerializedName("add")
      private List<String> add;

      @SerializedName("drop")
      private List<String> drop;
    }
  }

  /**
   * 服务磁盘挂载.
   */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class ServiceVolume implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("name")
    private String name;

    @SerializedName("nfs")
    private WxOpenCloudRunMountVolumeInfo.NfsVolume nfs;

    @SerializedName("secret_name")
    private String secretName;

    @SerializedName("enable_empty_dir_volume")
    private Boolean enableEmptyDirVolume;

    @SerializedName("empty_dir")
    private EmptyDir emptyDir;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Accessors(chain = true)
    public static class EmptyDir implements Serializable {
      private static final long serialVersionUID = 1L;

      @SerializedName("enable_empty_dir_volume")
      private Boolean enableEmptyDirVolume;

      @SerializedName("medium")
      private String medium;

      @SerializedName("size_limit")
      private String sizeLimit;
    }
  }

  /**
   * 数据卷挂载参数.
   */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class ServiceVolumeMount implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("name")
    private String name;

    @SerializedName("mount_path")
    private String mountPath;

    @SerializedName("read_only")
    private Boolean readOnly;

    @SerializedName("sub_path")
    private String subPath;

    @SerializedName("mount_propagation")
    private String mountPropagation;
  }
}
