package me.chanjar.weixin.cp.bean.license.account;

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
 * 分配激活码给下游/下级企业响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/96059">分配激活码给下游/下级企业</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "shareResult")
public class WxCpTpLicenseBatchShareActiveCodeResp extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 分配结果，仅分配失败的会返回.
   */
  @SerializedName("share_result")
  private List<ShareResult> shareResult;

  /**
   * 从 JSON 解析结果.
   *
   * @param json 响应 JSON
   * @return 分配激活码结果
   */
  public static WxCpTpLicenseBatchShareActiveCodeResp fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpLicenseBatchShareActiveCodeResp.class);
  }

  /**
   * 单条激活码分配失败信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "activeCode")
  public static class ShareResult implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 分配的激活码.
     */
    @SerializedName("active_code")
    private String activeCode;

    /**
     * 错误码说明.
     */
    @SerializedName("errcode")
    private Long errcode;

    /**
     * 错误描述.
     */
    @SerializedName("errmsg")
    private String errmsg;
  }
}
