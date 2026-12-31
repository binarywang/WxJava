package me.chanjar.weixin.cp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.util.List;

/**
 * 获取选人ticket对应的用户响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/94894">获取选人ticket对应的用户</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"operatorOpenUserId", "openUserIdList", "unauthOpenUserIdList"})
public class WxCpTpSelectedTicketUserResp extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 选人用户的open_userid.
   */
  @SerializedName("operator_open_userid")
  private String operatorOpenUserId;

  /**
   * 在应用可见范围内的open_userid列表.
   */
  @SerializedName("open_userid_list")
  private List<String> openUserIdList;

  /**
   * 不在应用可见范围内的open_userid列表.
   */
  @SerializedName("unauth_open_userid_list")
  private List<String> unauthOpenUserIdList;

  /**
   * 用户选择的总人数.
   */
  @SerializedName("total")
  private Integer total;

  public static WxCpTpSelectedTicketUserResp fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpSelectedTicketUserResp.class);
  }
}
