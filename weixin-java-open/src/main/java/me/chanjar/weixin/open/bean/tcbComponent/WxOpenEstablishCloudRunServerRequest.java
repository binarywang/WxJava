package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 微信开放平台创建微信云托管服务请求参数.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenEstablishCloudRunServerRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 环境 ID（必填）.
   */
  @SerializedName("env_id")
  private String envId;

  /**
   * 服务名称（必填）.
   */
  @SerializedName("service_name")
  private String serviceName;

  /**
   * 是否开通外网访问（必填）.
   */
  @SerializedName("is_public")
  private Boolean isPublic;

  /**
   * 镜像仓库（可选）.
   */
  @SerializedName("image_repo")
  private String imageRepo;

  /**
   * 服务描述（可选）.
   */
  @SerializedName("remark")
  private String remark;

  /**
   * ES 信息（可选）.
   */
  @SerializedName("es_info")
  private WxOpenCloudRunEsInfo esInfo;

  /**
   * 日志类型：es/cls（可选）.
   */
  @SerializedName("log_type")
  private String logType;

  /**
   * VPC 信息（可选）.
   */
  @SerializedName("vpc_info")
  private WxOpenCloudRunVpcInfo vpcInfo;

  /**
   * 公网访问开关 0/1（可选）.
   */
  @SerializedName("public_access")
  private Integer publicAccess;

  @Override
  public String toString() {
    return "WxOpenEstablishCloudRunServerRequest(envId=" + envId + ", serviceName=" + serviceName
      + ", isPublic=" + isPublic + ")";
  }
}
