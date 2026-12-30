package me.chanjar.weixin.cp.bean.license.order;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 获取订单支付结果响应.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/99415">使用余额支付订单</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WxCpTpLicensePayJobResultResp extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 支付任务结果。1：支付成功，2：支付任务执行中，3：支付失败.
   */
  @SerializedName("status")
  private Integer status;

  /**
   * 支付结果的信息（仅在支付失败时返回）.
   */
  @SerializedName("pay_job_result")
  private PayJobResult payJobResult;

  /**
   * 从 JSON 解析结果.
   *
   * @param json 响应 JSON
   * @return 余额支付任务结果
   */
  public static WxCpTpLicensePayJobResultResp fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpLicensePayJobResultResp.class);
  }

  /**
   * 支付失败结果详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class PayJobResult implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("errcode")
    private Long errcode;

    @SerializedName("errmsg")
    private String errmsg;

    @SerializedName("fail_corp_list")
    private List<FailCorp> failCorpList;
  }

  /**
   * 支付失败企业详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class FailCorp implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("corpid")
    private String corpId;

    @SerializedName("errcode")
    private Long errcode;

    @SerializedName("errmsg")
    private String errmsg;
  }
}
