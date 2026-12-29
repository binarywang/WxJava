package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 微信开放平台批量代云开发获取静态网站文件列表请求参数.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenTcbStaticFileListRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 环境 ID（必填）. */
  @SerializedName("env")
  private String env;

  /** 前缀匹配，用来规定返回的文件前缀地址（选填）. */
  @SerializedName("prefix")
  private String prefix;

  /** 定界符（选填）. */
  @SerializedName("delimiter")
  private String delimiter;

  /** 起始标记（选填）. */
  @SerializedName("marker")
  private String marker;
}
