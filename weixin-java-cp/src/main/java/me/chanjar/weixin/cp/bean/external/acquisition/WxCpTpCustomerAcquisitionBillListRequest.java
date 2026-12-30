package me.chanjar.weixin.cp.bean.external.acquisition;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;

/**
 * 获客助手组件获取代支付流水请求参数.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/99602">获取代支付流水</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString
@Accessors(chain = true)
public class WxCpTpCustomerAcquisitionBillListRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 流水记录开始时间（秒级时间戳）.
   */
  @SerializedName("begin_time")
  private Long beginTime;

  /**
   * 流水记录结束时间（秒级时间戳）.
   */
  @SerializedName("end_time")
  private Long endTime;

  /**
   * 授权企业corpid.
   */
  @SerializedName("auth_corpid")
  private String authCorpId;

  /**
   * 分页游标.
   */
  @SerializedName("cursor")
  private String cursor;

  /**
   * 返回的最大记录数，默认100，最大1000.
   */
  @SerializedName("limit")
  private Integer limit;

  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
