package me.chanjar.weixin.open.bean.auth;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 职业身份叶子信息
 *
 * @author <a href="https://www.sacoc.cn">广州跨界</a>
 * created on 2024/01/11
 */
@Data
@NoArgsConstructor
public class MaAuthQueryIdentityTreeResultIdentityLeaf implements Serializable {
  private static final long serialVersionUID = 3928374650192837422L;

  /**
   * 要求说明
   */
  private String requirement;
}
