package com.binarywang.wxjava.store.bean.vip;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * 微信小店-会员功能 - 用户详情
 *
 * @author <a href="https://github.com/asushiye">asushiye</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"openId", "unionId", "userInfo"})
@NoArgsConstructor
public class VipInfo implements Serializable {
  private static final long serialVersionUID = -215590991862774701L;

  /** 视频号openid */
  @JsonProperty("openid")
  protected String openId;

  /** 视频号union_id */
  @JsonProperty("union_id")
  @JsonAlias("unionid")
  protected String unionId;

  /** 用户信息 */
  @JsonProperty("user_info")
  protected UserInfo userInfo;

  /** 用户等级信息 */
  @JsonProperty("user_grade_info")
  protected UserGradeInfo userGradeInfo;

}
