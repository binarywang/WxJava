package me.chanjar.weixin.cp.bean.chatdata;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 获取文件内容存档授权信息响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/101488">获取文件内容存档授权信息</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "authScope")
public class WxCpDocDataAuthInfoResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 授权状态：1-试用中，2-试用已结束.
   */
  @SerializedName("status")
  private Integer status;

  /**
   * 授权存档范围.
   */
  @SerializedName("auth_scope")
  private WxCpChatDataCorpAuthInfoResult.AuthScope authScope;

  @SerializedName("begin_time")
  private Long beginTime;

  @SerializedName("end_time")
  private Long endTime;

  @SerializedName("auth_user_count")
  private Integer authUserCount;

  public static WxCpDocDataAuthInfoResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpDocDataAuthInfoResult.class);
  }
}
