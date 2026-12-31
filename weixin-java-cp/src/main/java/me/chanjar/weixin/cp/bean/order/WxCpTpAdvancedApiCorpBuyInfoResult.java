package me.chanjar.weixin.cp.bean.order;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 数据与智能专区获取企业已购信息响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/101400">获取企业已购信息</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"chatArchiveApiBuyInfo", "docArchiveApiBuyInfo"})
public class WxCpTpAdvancedApiCorpBuyInfoResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("chat_archive_api_buy_info")
  private ChatArchiveApiBuyInfo chatArchiveApiBuyInfo;

  @SerializedName(value = "doc_archive_api_buy_info", alternate = {"doc_acthive_api_buy_info"})
  private DocArchiveApiBuyInfo docArchiveApiBuyInfo;

  public static WxCpTpAdvancedApiCorpBuyInfoResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpAdvancedApiCorpBuyInfoResult.class);
  }

  /**
   * 会话内容数据接口已购版本信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "editionList")
  public static class ChatArchiveApiBuyInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("edition_list")
    private List<ChatEditionItem> editionList;
  }

  /**
   * 会话内容数据接口已购版本项.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class ChatEditionItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("edition")
    private Integer edition;

    @SerializedName("purchase_count")
    private Integer purchaseCount;

    @SerializedName("begin_time")
    private Long beginTime;

    @SerializedName("end_time")
    private Long endTime;
  }

  /**
   * 文件内容存档接口已购版本信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "editionList")
  public static class DocArchiveApiBuyInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("edition_list")
    private List<DocEditionItem> editionList;
  }

  /**
   * 文件内容存档接口已购版本项.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class DocEditionItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("purchase_count")
    private Integer purchaseCount;

    @SerializedName("begin_time")
    private Long beginTime;

    @SerializedName("end_time")
    private Long endTime;
  }
}
