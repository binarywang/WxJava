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
 * 数据与智能专区高级接口获取订单列表请求参数.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/101398">获取订单列表</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = "customCorpId")
@Accessors(chain = true)
public class WxCpTpAdvancedApiListOrderRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 客户企业 ID.
   */
  @SerializedName("custom_corpid")
  private String customCorpId;

  /**
   * 开始时间（下单时间，需与 endTime 同时指定）.
   */
  @SerializedName("start_time")
  private Long startTime;

  /**
   * 结束时间（下单时间，需与 startTime 同时指定）.
   */
  @SerializedName("end_time")
  private Long endTime;

  /**
   * 购买的高级接口类型：1-会话内容数据接口，2-文件内容存档接口.
   */
  @SerializedName("advanced_api_type")
  private Integer advancedApiType;

  @SerializedName("cursor")
  private String cursor;

  /**
   * 最大返回记录数，最大值 1000，默认 500.
   */
  @SerializedName("limit")
  private Integer limit;

  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
