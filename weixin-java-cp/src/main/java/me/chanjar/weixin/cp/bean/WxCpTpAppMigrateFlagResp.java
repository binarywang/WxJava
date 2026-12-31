package me.chanjar.weixin.cp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 读取历史已授权代开发应用成员敏感信息迁移状态响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/97104">代开发应用安全性升级</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class WxCpTpAppMigrateFlagResp extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 迁移状态：0-未迁移；1-迁移完成.
   */
  @SerializedName("app_migrate_flag")
  private Integer appMigrateFlag;

  /**
   * 从 JSON 字符串解析.
   *
   * @param json 响应 JSON
   * @return 迁移状态响应
   */
  public static WxCpTpAppMigrateFlagResp fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpAppMigrateFlagResp.class);
  }
}
