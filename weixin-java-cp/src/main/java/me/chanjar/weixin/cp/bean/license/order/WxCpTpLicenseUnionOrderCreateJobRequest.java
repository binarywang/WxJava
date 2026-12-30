package me.chanjar.weixin.cp.bean.license.order;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.license.WxCpTpLicenseAccountCount;
import me.chanjar.weixin.cp.bean.license.WxCpTpLicenseAccountDuration;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 创建多企业新购任务请求参数.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/98892">下单购买多企业账号</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString
@Accessors(chain = true)
public class WxCpTpLicenseUnionOrderCreateJobRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 企业新购信息列表，每次最多传10个.
   */
  @SerializedName("buy_list")
  private List<BuyInfo> buyList;

  /**
   * 多企业新购任务id（首次创建不传，追加传首次返回的jobid）.
   */
  @SerializedName("jobid")
  private String jobId;

  /**
   * 序列化为 JSON 字符串.
   *
   * @return JSON 字符串
   */
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 单个企业购买信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @Accessors(chain = true)
  public static class BuyInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 企业id.
     */
    @SerializedName("corpid")
    private String corpId;

    /**
     * 账号个数详情.
     */
    @SerializedName("account_count")
    private WxCpTpLicenseAccountCount accountCount;

    /**
     * 账号购买时长.
     */
    @SerializedName("account_duration")
    private WxCpTpLicenseAccountDuration accountDuration;

    /**
     * 是否开启自动激活，0：关闭，1：开启（默认开启）.
     */
    @SerializedName("auto_active_status")
    private Integer autoActiveStatus;
  }
}
