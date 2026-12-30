package cn.binarywang.wx.miniapp.bean.marketing;

import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;
import com.google.gson.reflect.TypeToken;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.util.json.GsonParser;

/**
 * 小程序广告用户行为数据源信息.
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/ad/Advertising_data_source_query.html">广告数据源查询</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Accessors(chain = true)
public class WxMaUserActionSet implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 用户行为数据源 ID. */
  @SerializedName("user_action_set_id")
  private Long userActionSetId;

  /** 用户行为源描述. */
  @SerializedName("description")
  private String description;

  /** 数据接入状态：true 表示已接入，false 表示未接入. */
  @SerializedName("activate_status")
  private Boolean activateStatus;

  /** 创建时间. */
  @SerializedName("created_time")
  private String createdTime;

  /**
   * 从微信返回 JSON 解析数据源列表.
   *
   * @param json 响应 JSON 字符串
   * @return 数据源列表
   */
  public static List<WxMaUserActionSet> fromJson(String json) {
    JsonObject root = GsonParser.parse(json);
    JsonElement dataEl = root.get("data");
    if (dataEl == null || !dataEl.isJsonObject()) {
      return Collections.emptyList();
    }
    JsonObject data = dataEl.getAsJsonObject();
    JsonElement listEl = data.get("list");
    if (listEl == null || !listEl.isJsonArray()) {
      return Collections.emptyList();
    }
    return WxMaGsonBuilder.create().fromJson(
        listEl, new TypeToken<List<WxMaUserActionSet>>() {}.getType());
  }
}
