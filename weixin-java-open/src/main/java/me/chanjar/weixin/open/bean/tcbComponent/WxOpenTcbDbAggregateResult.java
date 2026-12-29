package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

import java.util.List;

/**
 * 微信开放平台批量代云开发数据库聚合返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public class WxOpenTcbDbAggregateResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 聚合查询返回的记录 JSON 字符串列表.
   */
  @SerializedName("data")
  private List<String> data;

  @Override
  public String toString() {
    return "WxOpenTcbDbAggregateResult(errcode=" + getErrcode()
      + ", errmsg=" + getErrmsg()
      + ", dataSize=" + (data == null ? 0 : data.size()) + ")";
  }
}
