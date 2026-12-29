package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 微信开放平台批量代云开发修改数据库操作权限请求参数.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenTcbDbModifyAclRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 环境 ID（必填）. */
  @SerializedName("env")
  private String env;

  /** 集合名称（必填）. */
  @SerializedName("collection_name")
  private String collectionName;

  /** 权限说明标签：READONLY、PRIVATE、ADMINWRITE、ADMINONLY、CUSTOM（必填）. */
  @SerializedName("acl_tag")
  private String aclTag;

  /** 自定义权限规则 JSON 字符串（必填）. */
  @SerializedName("rule")
  private String rule;

  @Override
  public String toString() {
    return "WxOpenTcbDbModifyAclRequest(env=" + env
      + ", collectionName=" + collectionName
      + ", aclTag=" + aclTag + ")";
  }
}
