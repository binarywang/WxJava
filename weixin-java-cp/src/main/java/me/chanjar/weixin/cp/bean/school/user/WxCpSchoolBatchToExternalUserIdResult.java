package me.chanjar.weixin.cp.bean.school.user;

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
 * 手机号转外部联系人ID响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/92506">手机号转外部联系人ID</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"successList", "failList"})
public class WxCpSchoolBatchToExternalUserIdResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 转换成功列表.
   */
  @SerializedName("success_list")
  private List<SuccessItem> successList;

  /**
   * 转换失败列表.
   */
  @SerializedName("fail_list")
  private List<FailItem> failList;

  public static WxCpSchoolBatchToExternalUserIdResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpSchoolBatchToExternalUserIdResult.class);
  }

  /**
   * 转换成功项.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"mobile", "externalUserId"})
  public static class SuccessItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("mobile")
    private String mobile;

    @SerializedName("external_userid")
    private String externalUserId;
  }

  /**
   * 转换失败项.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "mobile")
  public static class FailItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("errcode")
    private Long errcode;

    @SerializedName("errmsg")
    private String errmsg;

    @SerializedName("mobile")
    private String mobile;
  }
}
