package me.chanjar.weixin.cp.bean.external.acquisition;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.util.List;

/**
 * 获客助手组件生成代支付key响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/99603">生成代支付key</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "keys")
public class WxCpCustomerAcquisitionCreateOnceKeyResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 生成的代支付key列表.
   */
  @SerializedName("keys")
  private List<String> keys;

  public static WxCpCustomerAcquisitionCreateOnceKeyResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpCustomerAcquisitionCreateOnceKeyResult.class);
  }
}
