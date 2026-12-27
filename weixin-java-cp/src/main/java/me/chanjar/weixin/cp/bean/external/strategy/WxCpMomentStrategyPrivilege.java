package me.chanjar.weixin.cp.bean.external.strategy;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 客户朋友圈规则组权限，未设置的字段不参与序列化。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpMomentStrategyPrivilege implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 查看成员发表的客户朋友圈。 */
  @SerializedName("view_moment_list")
  private Boolean viewMomentList;

  /** 允许成员发表客户朋友圈。 */
  @SerializedName("send_moment")
  private Boolean sendMoment;

  /** 配置封面和签名。 */
  @SerializedName("manage_moment_cover_and_sign")
  private Boolean manageMomentCoverAndSign;
}
