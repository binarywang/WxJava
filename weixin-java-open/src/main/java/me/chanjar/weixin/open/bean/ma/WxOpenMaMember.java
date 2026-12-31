package me.chanjar.weixin.open.bean.ma;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * 微信开放平台小程序成员对象
 *
 * @author yqx
 * created on  2018/9/12
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"userstr"})
public class WxOpenMaMember implements Serializable {
  private static final long serialVersionUID = -8074746458732945011L;

  /**
   * 人员对应的唯一字符串
   */
  private String userstr;
}
