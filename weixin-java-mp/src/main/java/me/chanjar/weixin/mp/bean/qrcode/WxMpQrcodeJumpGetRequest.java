package me.chanjar.weixin.mp.bean.qrcode;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.bean.ToJson;
import me.chanjar.weixin.mp.util.json.WxMpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 获取已设置的二维码规则请求参数.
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
public class WxMpQrcodeJumpGetRequest implements ToJson, Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 小程序 appid（获取“扫服务号二维码打开小程序”规则时必传）
   */
  @SerializedName("appid")
  private String appid;

  /**
   * 查询类型（获取“扫服务号二维码打开小程序”规则时必传，默认 0）：
   * 0：查询最近新增 10000 条；1：prefix 查询；2：分页查询，按新增顺序返回
   */
  @SerializedName("get_type")
  private Integer getType;

  /**
   * 前缀列表，get_type=1 时必传，最多传 200 个前缀
   */
  @SerializedName("prefix_list")
  private List<String> prefixList;

  /**
   * 页码，get_type=2 时必传，从 1 开始
   */
  @SerializedName("page_num")
  private Integer pageNum;

  /**
   * 每页数量，get_type=2 时必传，最大为 200
   */
  @SerializedName("page_size")
  private Integer pageSize;

  @Override
  public String toJson() {
    return WxMpGsonBuilder.create().toJson(this);
  }
}
