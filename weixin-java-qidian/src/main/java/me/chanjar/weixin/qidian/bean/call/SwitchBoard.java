package me.chanjar.weixin.qidian.bean.call;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 企点总机号详情.
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"switchboard"})
public class SwitchBoard {
  private String switchboard;
  private String createTime;
  private Boolean callinStatus;
  private Boolean calloutStatus;
  private String spName;
  private String cityName;
}
