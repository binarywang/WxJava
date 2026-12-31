package me.chanjar.weixin.cp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * tmp_external_userid 转换结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/98741">tmp_external_userid的转换</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"results", "invalidTmpExternalUserIdList"})
public class WxCpTpConvertTmpExternalUserIdResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 转换成功的结果列表.
   */
  @SerializedName("results")
  private List<Results> results;

  /**
   * 转换成功条目.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"tmpExternalUserId", "externalUserId", "corpId", "userId"})
  public static class Results implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("tmp_external_userid")
    private String tmpExternalUserId;

    @SerializedName("external_userid")
    private String externalUserId;

    @SerializedName("corpid")
    private String corpId;

    @SerializedName("userid")
    private String userId;
  }

  /**
   * 无法转换的 tmp_external_userid 列表.
   */
  @SerializedName("invalid_tmp_external_userid_list")
  private List<String> invalidTmpExternalUserIdList;

  public static WxCpTpConvertTmpExternalUserIdResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpConvertTmpExternalUserIdResult.class);
  }
}
