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
 * 创建多企业新购任务响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/98892">下单购买多企业账号</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WxCpTpLicenseUnionOrderCreateJobResp extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 多企业新购任务id.
   */
  @SerializedName("jobid")
  private String jobId;

  /**
   * 不合法的新购信息列表.
   */
  @SerializedName("invalid_list")
  private List<InvalidInfo> invalidList;

  /**
   * 从 JSON 解析结果.
   *
   * @param json 响应 JSON
   * @return 创建任务响应
   */
  public static WxCpTpLicenseUnionOrderCreateJobResp fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpLicenseUnionOrderCreateJobResp.class);
  }

  /**
   * 不合法的新购信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class InvalidInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("corpid")
    private String corpId;

    @SerializedName("errcode")
    private Long errcode;

    @SerializedName("errmsg")
    private String errmsg;
  }
}
