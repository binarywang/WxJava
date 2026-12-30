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
 * 获取多企业新购订单提交结果响应.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/98892">下单购买多企业账号</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WxCpTpLicenseUnionOrderJobResultResp extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 订单创建结果。1：创建完成，2：创建中，3：创建失败.
   */
  @SerializedName("status")
  private Integer status;

  /**
   * 订单号（创建完成后返回）.
   */
  @SerializedName("order_id")
  private String orderId;

  /**
   * 下单失败的企业及原因.
   */
  @SerializedName("fail_list")
  private List<FailInfo> failList;

  /**
   * 从 JSON 解析结果.
   *
   * @param json 响应 JSON
   * @return 多企业订单提交结果
   */
  public static WxCpTpLicenseUnionOrderJobResultResp fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpLicenseUnionOrderJobResultResp.class);
  }

  /**
   * 下单失败企业信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class FailInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("corpid")
    private String corpId;

    @SerializedName("errcode")
    private Long errcode;

    @SerializedName("errmsg")
    private String errmsg;
  }
}
