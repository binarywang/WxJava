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
 * 获取成员授权列表响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/94513">获取成员授权列表</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "memberAuthList")
public class WxCpTpMemberAuthListResp extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName("member_auth_list")
  private List<MemberAuth> memberAuthList;

  public static WxCpTpMemberAuthListResp fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpMemberAuthListResp.class);
  }

  /**
   * 成员授权项.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "openUserId")
  public static class MemberAuth implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("open_userid")
    private String openUserId;
  }
}
