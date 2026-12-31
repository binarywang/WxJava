package me.chanjar.weixin.cp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.util.List;

/**
 * 通讯录userid排序响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/92093">通讯录userid排序</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "userIdList")
public class WxCpTpContactSortResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 排序后的userid列表.
   */
  @SerializedName("useridlist")
  private List<String> userIdList;

  public static WxCpTpContactSortResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpContactSortResult.class);
  }
}
