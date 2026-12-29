package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

import java.io.Serializable;
import java.util.List;

/**
 * 微信开放平台批量代云开发查看静态网站状态返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxOpenTcbDescribeStaticStoreResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 静态网站状态列表（兼容官方文档说明中的 data 与返回示例中的 Data）.
   */
  @SerializedName(value = "data", alternate = {"Data"})
  private List<StaticStoreInfo> data;

  /**
   * 静态网站状态信息.
   */
  @Data
  public static class StaticStoreInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 环境 ID.
     */
    @SerializedName("env")
    private String env;

    /**
     * 静态域名.
     */
    @SerializedName("domain")
    private String domain;

    /**
     * COS 存储桶.
     */
    @SerializedName("bucket")
    private String bucket;

    /**
     * 所在区域（官方接口字段拼写为 regoin）.
     */
    @SerializedName("regoin")
    private String regoin;

    /**
     * 静态网站状态（例如 online）.
     */
    @SerializedName("status")
    private String status;
  }
}
