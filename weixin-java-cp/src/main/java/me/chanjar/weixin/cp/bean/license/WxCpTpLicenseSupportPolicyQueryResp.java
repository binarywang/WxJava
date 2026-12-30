package me.chanjar.weixin.cp.bean.license;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.util.List;

/**
 * 民生优惠条件查询响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/96515">民生优惠条件查询</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WxCpTpLicenseSupportPolicyQueryResp extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 查询结果。0表示不符合减免条件；1表示符合减免条件.
   */
  @SerializedName("query_result")
  private Integer queryResult;

  /**
   * 不符合减免条件的原因对应的错误码列表.
   */
  @SerializedName("unsatisfied_reason")
  private List<Integer> unsatisfiedReason;

  /**
   * 从 JSON 解析结果.
   *
   * @param json 响应 JSON
   * @return 民生优惠条件查询结果
   */
  public static WxCpTpLicenseSupportPolicyQueryResp fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpLicenseSupportPolicyQueryResp.class);
  }
}
