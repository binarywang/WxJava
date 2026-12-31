package me.chanjar.weixin.cp.bean.corpgroup;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.util.List;

/**
 * 获取应用共享信息响应结果.
 * 官方文档：https://developer.work.weixin.qq.com/document/path/93403
 *
 * @author WxJava
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"corpList", "nextCursor"})
public class WxCpCorpGroupAppShareInfoResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 1 表示拉取完毕，0 表示数据没有拉取完.
   */
  @SerializedName("ending")
  private Integer ending;

  /**
   * 分页游标.
   */
  @SerializedName("next_cursor")
  private String nextCursor;

  /**
   * 应用共享信息列表.
   */
  @SerializedName("corp_list")
  private List<WxCpCorpGroupCorp> corpList;

  /**
   * 从 JSON 反序列化.
   *
   * @param json JSON 字符串
   * @return 应用共享信息结果
   */
  public static WxCpCorpGroupAppShareInfoResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpCorpGroupAppShareInfoResult.class);
  }
}
