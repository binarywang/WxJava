package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

/**
 * 微信开放平台批量代云开发触发云函数返回结果.
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/doc/oplatform/openApi/cloudbase-batch/scf-mgnt/api_invokecloudfunction.html">触发云函数</a></p>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public class WxOpenTcbInvokeCloudFunctionResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 云函数返回的数据（JSON 字符串格式，可能包含敏感业务响应，不输出到 {@link #toString()}）.
   */
  @SerializedName("resp_data")
  private String respData;

  @Override
  public String toString() {
    return "WxOpenTcbInvokeCloudFunctionResult(errcode=" + getErrcode()
      + ", errmsg=" + getErrmsg() + ")";
  }
}
