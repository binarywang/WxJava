package me.chanjar.weixin.cp.bean;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 群聊
 *
 * @author gaigeshen
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"owner", "users"})
public class WxCpChat implements Serializable {
  private static final long serialVersionUID = -4301684507150486556L;

  private String id;
  private String name;
  private String owner;
  private List<String> users;
  /**
   * 群聊类型，0表示普通群聊，1表示课程群聊.
   */
  private Integer chatType;

}
