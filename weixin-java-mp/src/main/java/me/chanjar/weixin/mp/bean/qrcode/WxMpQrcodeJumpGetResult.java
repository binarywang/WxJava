package me.chanjar.weixin.mp.bean.qrcode;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 获取已设置的二维码规则返回结果.
 * <p>
 * 官方文档：<a href="https://developers.weixin.qq.com/doc/service/api/qrcode/qrcodejump/api_qrcodejumpget.html">获取已设置的二维码规则</a>
 * </p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Builder
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class WxMpQrcodeJumpGetResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 错误码
   */
  @SerializedName("errcode")
  private Integer errcode;

  /**
   * 错误信息
   */
  @SerializedName("errmsg")
  private String errmsg;

  /**
   * 二维码规则详情列表
   */
  @SerializedName("rule_list")
  private List<RuleItem> ruleList;

  /**
   * 是否已经打开二维码跳转链接设置
   */
  @SerializedName("qrcodejump_open")
  private Integer qrcodejumpOpen;

  /**
   * 二维码规则数量
   */
  @SerializedName("list_size")
  private Integer listSize;

  /**
   * 本月还可发布的次数
   */
  @SerializedName("qrcodejump_pub_quota")
  private Integer qrcodejumpPubQuota;

  /**
   * 二维码规则总数据量，用于分页查询
   */
  @SerializedName("total_count")
  private Integer totalCount;

  public static WxMpQrcodeJumpGetResult fromJson(String json) {
    return WxMpGsonBuilder.create().fromJson(json, WxMpQrcodeJumpGetResult.class);
  }

  /**
   * 二维码规则详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Builder
  @Accessors(chain = true)
  @NoArgsConstructor
  @AllArgsConstructor
  public static class RuleItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 二维码规则
     */
    @SerializedName("prefix")
    private String prefix;

    /**
     * 小程序功能页面
     */
    @SerializedName("path")
    private String path;

    /**
     * 发布标志位：1 表示未发布，2 表示已发布
     */
    @SerializedName("state")
    private Integer state;

    /**
     * 测试范围（普通二维码规则返回）：1 开发版；2 体验版；3 正式版
     */
    @SerializedName("open_version")
    private Integer openVersion;

    /**
     * 测试链接（普通二维码规则返回），最多 5 个
     */
    @SerializedName("debug_url")
    private List<String> debugUrl;

    /**
     * 是否独占子规则（1 不占用，2 占用）
     */
    @SerializedName("permit_sub_rule")
    private Integer permitSubRule;
  }
}
