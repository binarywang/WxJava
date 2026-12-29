package me.chanjar.weixin.open.bean.tcb;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

import java.io.Serializable;
import java.util.List;

/**
 * 微信开放平台代授权小程序获取云环境信息返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxOpenMaTcbEnvInfoResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 环境信息列表.
   */
  @SerializedName("info_list")
  private List<EnvInfo> infoList;

  /**
   * 单个云环境详情.
   */
  @Data
  public static class EnvInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 环境 ID.
     */
    @SerializedName("env")
    private String env;

    /**
     * 环境别名.
     */
    @SerializedName("alias")
    private String alias;

    /**
     * 开通时间.
     */
    @SerializedName("create_time")
    private String createTime;

    /**
     * 最后修改时间.
     */
    @SerializedName("update_time")
    private String updateTime;

    /**
     * 环境状态（例如 NORMAL）.
     */
    @SerializedName("status")
    private String status;

    /**
     * 产品套餐 ID.
     */
    @SerializedName("package_id")
    private String packageId;

    /**
     * 产品套餐中文名.
     */
    @SerializedName("package_name")
    private String packageName;
  }
}
