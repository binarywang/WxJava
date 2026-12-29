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
 * 微信开放平台批量创建云函数请求参数.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenTcbBatchUploadScfRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 函数名称（必填）.
   */
  @SerializedName("functionname")
  private String functionName;

  /**
   * 环境 ID 列表（必填）.
   */
  @SerializedName("envs")
  private List<String> envs;

  /**
   * 包含函数代码文件的 zip 内容 base64 编码，最大支持 20M（必填）.
   */
  @SerializedName("zipfile")
  private String zipFile;

  /**
   * VPC 唯一标识（可选）.
   */
  @SerializedName("vpcid")
  private String vpcId;

  /**
   * 子网 ID（可选）.
   */
  @SerializedName("subnetid")
  private String subnetId;

  @Override
  public String toString() {
    return "WxOpenTcbBatchUploadScfRequest(functionName=" + functionName
      + ", envCount=" + (envs == null ? 0 : envs.size()) + ")";
  }
}
