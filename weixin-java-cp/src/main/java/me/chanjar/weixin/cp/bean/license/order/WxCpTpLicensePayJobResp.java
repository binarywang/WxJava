package me.chanjar.weixin.cp.bean.license.order;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 提交余额支付订单任务响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/99415">使用余额支付订单</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WxCpTpLicensePayJobResp extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 支付任务的jobid.
   */
  @SerializedName("jobid")
  private String jobId;

  /**
   * 从 JSON 解析结果.
   *
   * @param json 响应 JSON
   * @return 余额支付任务响应
   */
  public static WxCpTpLicensePayJobResp fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpLicensePayJobResp.class);
  }
}
