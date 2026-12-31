package com.binarywang.wxjava.store.bean.vip;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author : zhenyun.su
 * @since : 2023/10/8
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"openId", "remark"})
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@AllArgsConstructor
public class VipScoreParam implements Serializable {
  private static final long serialVersionUID = -4122983978977407168L;
  @JsonProperty("openid")
  private String openId;

  @JsonProperty("score")
  private String score;

  @JsonProperty("remark")
  private String remark;

  @JsonProperty("request_id")
  private String requestId;
}
