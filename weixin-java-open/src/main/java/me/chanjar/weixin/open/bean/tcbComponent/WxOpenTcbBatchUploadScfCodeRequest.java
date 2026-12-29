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
 * 微信开放平台批量代云开发更新云函数代码请求参数.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenTcbBatchUploadScfCodeRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 函数名（必填）. */
  @SerializedName("functionname")
  private String functionName;

  /** 环境 ID 列表（必填）. */
  @SerializedName("envs")
  private List<String> envs;

  /** 包含函数代码文件的 zip 文件 base64 编码字符串，最大支持 20M（必填）. */
  @SerializedName("zipfile")
  private String zipFile;

  @Override
  public String toString() {
    return "WxOpenTcbBatchUploadScfCodeRequest(functionName=" + functionName
      + ", envs=" + envs + ")";
  }
}
