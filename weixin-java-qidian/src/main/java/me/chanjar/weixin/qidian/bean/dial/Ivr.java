package me.chanjar.weixin.qidian.bean.dial;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * IVR 节点信息.
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString
public class Ivr {
  private String ivr_id;
  private String ivr_name;
}
