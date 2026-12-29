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
 * 微信开放平台批量代云开发更新云函数配置请求参数.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenTcbUpdateScfConfigRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 环境 ID（必填）. */
  @SerializedName("env")
  private String env;

  /** 函数名（必填）. */
  @SerializedName("functionname")
  private String functionName;

  /** 内存大小（可选）. */
  @SerializedName("memorysize")
  private Integer memorySize;

  /** 超时时间，单位：秒（可选）. */
  @SerializedName("timeout")
  private Integer timeout;

  /** 环境变量列表（可选）. */
  @SerializedName("environment_variables")
  private List<EnvironmentVariable> environmentVariables;

  /** 公网访问配置（可选）. */
  @SerializedName("public_net_config")
  private PublicNetConfig publicNetConfig;

  /** 私有网络配置（可选）. */
  @SerializedName("vpc_config")
  private VpcConfig vpcConfig;

  @Override
  public String toString() {
    return "WxOpenTcbUpdateScfConfigRequest(env=" + env + ", functionName=" + functionName
      + ", memorySize=" + memorySize + ", timeout=" + timeout + ")";
  }

  /**
   * 环境变量配置项.
   */
  @Getter
  @Setter
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class EnvironmentVariable implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 变量名称（必填）. */
    @SerializedName("key")
    private String key;

    /** 变量值（必填）. */
    @SerializedName("value")
    private String value;

    @Override
    public String toString() {
      return "EnvironmentVariable(key=" + key + ")";
    }
  }

  /**
   * 公网访问配置.
   */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class PublicNetConfig implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 是否开启公网访问能力：DISABLE / ENABLE. */
    @SerializedName("public_net_status")
    private String publicNetStatus;

    /** EIP 开启状态：DISABLE / ENABLE. */
    @SerializedName("eip_status")
    private String eipStatus;
  }

  /**
   * 私有网络配置.
   */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class VpcConfig implements Serializable {
    private static final long serialVersionUID = 1L;

    /** VPC ID. */
    @SerializedName("vpcid")
    private String vpcId;

    /** 子网 ID. */
    @SerializedName("subnetid")
    private String subnetId;
  }
}
