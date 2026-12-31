package me.chanjar.weixin.cp.bean.order;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;

/**
 * 数据与智能专区高级接口下单购买请求参数.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/101395">下单购买</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"customCorpId", "buyerUserId"})
@Accessors(chain = true)
public class WxCpTpAdvancedApiCreateOrderRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 购买的高级接口类型：1-会话内容数据接口，2-文件内容存档接口.
   */
  @SerializedName("advanced_api_type")
  private Integer advancedApiType;

  /**
   * 客户企业 ID.
   */
  @SerializedName("custom_corpid")
  private String customCorpId;

  /**
   * 下单人 userid（服务商企业内成员明文 userid）.
   */
  @SerializedName("buyer_userid")
  private String buyerUserId;

  /**
   * 订单类型：0-新购，1-增购，2-续期，3-升级.
   */
  @SerializedName("order_type")
  private Integer orderType;

  /**
   * 会话内容数据接口订单信息（advanced_api_type=1 时必填）.
   */
  @SerializedName("chat_archive_api")
  private ChatArchiveApi chatArchiveApi;

  /**
   * 文件内容存档接口订单信息（advanced_api_type=2 时必填）.
   */
  @SerializedName("doc_archive_api")
  private DocArchiveApi docArchiveApi;

  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 会话内容数据接口订单详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @Accessors(chain = true)
  public static class ChatArchiveApi implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("edition")
    private Integer edition;

    @SerializedName("old_edition")
    private Integer oldEdition;

    @SerializedName("purchase_count")
    private Integer purchaseCount;

    @SerializedName("take_effect_time")
    private Long takeEffectTime;

    @SerializedName("old_edition_info")
    private EditionInfo oldEditionInfo;

    @SerializedName("target_edition_info")
    private EditionInfo targetEditionInfo;
  }

  /**
   * 文件内容存档接口订单详情.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @Accessors(chain = true)
  public static class DocArchiveApi implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("purchase_count")
    private Integer purchaseCount;

    @SerializedName("take_effect_time")
    private Long takeEffectTime;
  }

  /**
   * 版本起止时间信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  @Accessors(chain = true)
  public static class EditionInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("begin_time")
    private Long beginTime;

    @SerializedName("end_time")
    private Long endTime;
  }
}
