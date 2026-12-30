package cn.binarywang.wx.miniapp.bean;

import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlCData;
import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author borisbao
 */
@Data
public class WxMaMediaAsyncCheckResult implements Serializable {
  private static final long serialVersionUID = 3928132365399916183L;

  /**
   * 任务id，用于匹配异步推送结果
   */
  @SerializedName("trace_id")
  private String traceId;

  /**
   * 综合结果
   */
  @SerializedName("result")
  private ResultBean result;

  /**
   * 详细检测结果列表
   */
  @SerializedName("detail")
  private List<DetailBean> detail;

  /**
   * 综合结果内部类定义
   */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @WxXmlAlias("result")
  public static class ResultBean implements Serializable {
    /**
     * suggest : risky
     * label : 20001
     */
    @SerializedName("suggest")
    @WxXmlAlias("suggest")
    @WxXmlCData
    private String suggest;
    @SerializedName("label")
    @WxXmlAlias("label")
    @WxXmlCData
    private String label;

    /**
     * 差评通知事件中的评价 ID（wxa_comment_bad_score）.
     */
    @SerializedName("comment_id")
    @WxXmlAlias("comment_id")
    @WxXmlCData
    private String commentId;
  }

  /**
   * 详细检测结果
   */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @WxXmlAlias("detail")
  public static class DetailBean implements Serializable {
    /**
     * strategy : content_model
     * errcode : 0
     * suggest : risky
     * label : 20006
     * prob : 90
     */
    @SerializedName("strategy")
    @WxXmlAlias("strategy")
    @WxXmlCData
    private String strategy;
    @SerializedName("errcode")
    @WxXmlAlias("errcode")
    private Integer errcode;
    @SerializedName("suggest")
    @WxXmlAlias("suggest")
    @WxXmlCData
    private String suggest;
    @SerializedName("label")
    @WxXmlAlias("label")
    @WxXmlCData
    private String label;
    @SerializedName("prob")
    @WxXmlAlias("prob")
    private Integer prob;
  }

  public static WxMaMediaAsyncCheckResult fromJson(String json) {
    return WxMaGsonBuilder.create().fromJson(json, WxMaMediaAsyncCheckResult.class);
  }

  public String toJson() {
    return WxMaGsonBuilder.create().toJson(this);
  }
}
