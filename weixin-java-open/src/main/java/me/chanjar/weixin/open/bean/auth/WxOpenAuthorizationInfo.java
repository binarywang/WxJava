package me.chanjar.weixin.open.bean.auth;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * @author <a href="https://github.com/007gzs">007</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"authorizerAccessToken", "authorizerRefreshToken"})
public class WxOpenAuthorizationInfo implements Serializable {
  private static final long serialVersionUID = -8713680081354754208L;

  private String authorizerAppid;
  private String authorizerAccessToken;
  private int expiresIn;
  private String authorizerRefreshToken;
  private List<Integer> funcInfo;
}
