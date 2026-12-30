package me.chanjar.weixin.cp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 获取企业ID迁移状态响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/96518">代开发应用安全性升级</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WxCpTpOpenidMigrationResp extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * ID 迁移状态列表.
   */
  @SerializedName("migration_info")
  private List<MigrationInfo> migrationInfo;

  public static WxCpTpOpenidMigrationResp fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpOpenidMigrationResp.class);
  }

  /**
   * 单类 ID 迁移状态.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class MigrationInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * id类型：1-corpid/userid，3-external_userid.
     */
    @SerializedName("openid_type")
    private Integer openidType;

    /**
     * id回收状态：0-未升级，1-已升级.
     */
    @SerializedName("status")
    private Integer status;
  }
}
