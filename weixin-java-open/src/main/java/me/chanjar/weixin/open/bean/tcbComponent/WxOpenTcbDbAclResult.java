package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

/**
 * 微信开放平台批量代云开发获取数据库操作权限返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public class WxOpenTcbDbAclResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 权限说明标签（READONLY、PRIVATE、ADMINWRITE、ADMINONLY、CUSTOM）.
   */
  @SerializedName("acl_tag")
  private String aclTag;

  /**
   * 自定义权限规则 JSON 字符串.
   */
  @SerializedName("rule")
  private String rule;

  @Override
  public String toString() {
    return "WxOpenTcbDbAclResult(errcode=" + getErrcode()
      + ", errmsg=" + getErrmsg()
      + ", aclTag=" + aclTag + ")";
  }
}
