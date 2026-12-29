package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 微信开放平台滚动更新微信云托管服务版本请求参数.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenRollUpdateCloudRunServerVersionRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 环境 ID（必填）. */
  @SerializedName("env_id")
  private String envId;

  /** 要替换的版本名称，可以为 latest（必填）. */
  @SerializedName("version_name")
  private String versionName;

  /** 上传方式枚举：package/repository/image（可选）. */
  @SerializedName("upload_type")
  private String uploadType;

  /** 仓库类型：coding/gitlab/github（可选）. */
  @SerializedName("repository_type")
  private String repositoryType;

  /** 流量占比（可选）. */
  @SerializedName("flow_ratio")
  private Integer flowRatio;

  /** Dockerfile 地址（可选）. */
  @SerializedName("dockerfile_path")
  private String dockerfilePath;

  /** 构建目录（可选）. */
  @SerializedName("build_dir")
  private String buildDir;

  /** CPU 大小，单位：核（可选）. */
  @SerializedName("cpu")
  private Double cpu;

  /** 内存大小，单位：G（可选）. */
  @SerializedName("mem")
  private Double mem;

  /** 最小副本数，最小值 0（可选）. */
  @SerializedName("min_num")
  private Integer minNum;

  /** 最大副本数（可选）. */
  @SerializedName("max_num")
  private Integer maxNum;

  /** 策略类型（可选）. */
  @SerializedName("policy_type")
  private String policyType;

  /** 策略阈值（可选，按官方文档参数表类型为 string）. */
  @SerializedName("policy_threshold")
  private String policyThreshold;

  /** 环境变量 JSON 字符串（可选）. */
  @SerializedName("env_params")
  private String envParams;

  /** 容器端口（可选）. */
  @SerializedName("container_port")
  private Integer containerPort;

  /** 服务名称（可选）. */
  @SerializedName("server_name")
  private String serverName;

  /** 仓库地址（可选）. */
  @SerializedName("repository")
  private String repository;

  /** 分支（可选）. */
  @SerializedName("branch")
  private String branch;

  /** 版本备注（可选）. */
  @SerializedName("version_remark")
  private String versionRemark;

  /** 代码包名字（可选）. */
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

  /** 是否回放流量（可选）. */
  @SerializedName("is_rebuild")
  private Boolean isRebuild;

  /** 健康检查延迟启动时间，单位：秒（可选）. */
  @SerializedName("initial_delay_seconds")
  private Integer initialDelaySeconds;

  /** CFS 挂载信息（可选）. */
  @SerializedName("mount_volume_info")
  private List<WxOpenCloudRunMountVolumeInfo> mountVolumeInfo;

  /** 是否回滚（可选）. */
  @SerializedName("rollback")
  private Boolean rollback;

  /** 版本历史名（可选）. */
  @SerializedName("snapshot_name")
  private String snapshotName;

  /** 自定义采集日志路径（可选）. */
  @SerializedName("custom_logs")
  private String customLogs;

  /** 是否启用统一域名（可选）. */
  @SerializedName("enable_union")
  private Boolean enableUnion;

  /** 服务路径（只会第一次生效，可选）. */
  @SerializedName("server_path")
  private String serverPath;

  /** 是否更新 CLS（可选）. */
  @SerializedName("is_update_cls")
  private Boolean isUpdateCls;

  /** 自动扩缩容策略组（可选）. */
  @SerializedName("policy_detail")
  private List<WxOpenCloudRunPolicyDetail> policyDetail;

  @Override
  public String toString() {
    return "WxOpenRollUpdateCloudRunServerVersionRequest(envId=" + envId + ", versionName=" + versionName
      + ", serverName=" + serverName + ")";
  }
}
