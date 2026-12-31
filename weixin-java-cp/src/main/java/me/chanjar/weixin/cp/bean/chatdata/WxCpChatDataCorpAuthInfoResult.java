package me.chanjar.weixin.cp.bean.chatdata;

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
 * 获取数据与智能专区授权信息响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/100244">获取数据与智能专区授权信息</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "authEditionList")
public class WxCpChatDataCorpAuthInfoResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 企业授权的会话版本列表.
   */
  @SerializedName("auth_edition_list")
  private List<AuthEdition> authEditionList;

  public static WxCpChatDataCorpAuthInfoResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpChatDataCorpAuthInfoResult.class);
  }

  /**
   * 授权会话版本信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "authScope")
  public static class AuthEdition implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("edition")
    private Integer edition;

    @SerializedName("auth_scope")
    private AuthScope authScope;

    @SerializedName("status")
    private Integer status;

    @SerializedName("begin_time")
    private Long beginTime;

    @SerializedName("end_time")
    private Long endTime;

    @SerializedName("msg_duration_days")
    private Integer msgDurationDays;

    @SerializedName("auth_user_count")
    private Integer authUserCount;
  }

  /**
   * 授权存档范围.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"useridList", "departmentIdList", "tagIdList"})
  public static class AuthScope implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("userid_list")
    private List<String> useridList;

    @SerializedName("department_id_list")
    private List<Long> departmentIdList;

    @SerializedName("tag_id_list")
    private List<Long> tagIdList;
  }
}
