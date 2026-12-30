package cn.binarywang.wx.miniapp.bean;

import cn.binarywang.wx.miniapp.json.WxMaGsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.apache.commons.lang3.StringUtils;

/**
 * 小程序违规处罚事件 detail 字段解析模型.
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/event_push/platform/Penalty_for_Violation.html">小程序违规处罚信息通知</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Accessors(chain = true)
public class WxMaPunishDetail implements Serializable {
  private static final long serialVersionUID = 1L;

  /** event_type=1：警告类型（1-警告账号封禁，2-警告功能封禁，3-警告下架）. */
  @SerializedName("warned_type")
  private Integer warnedType;

  /** event_type=1：警告的截止时间（Unix 时间戳）. */
  @SerializedName("rectify_deadline")
  private Long rectifyDeadline;

  /** event_type=1：警告要封禁的功能项列表（warned_type=2 时生效）. */
  @SerializedName("warned_function_names")
  private List<String> warnedFunctionNames;

  /** event_type=1：警告封禁的天数列表（0 代表永久封禁）. */
  @SerializedName("warned_ban_days")
  private List<Integer> warnedBanDays;

  /**
   * 封禁天数：event_type=2 时为功能项封禁天数列表，event_type=4 时为单值账号封禁天数（0 代表永久封禁）.
   */
  @SerializedName("banned_days")
  @JsonAdapter(FlexibleIntListAdapter.class)
  private List<Integer> bannedDays;

  /** event_type=2：被封禁的功能项列表. */
  @SerializedName("banned_function_names")
  private List<String> bannedFunctionNames;

  /** event_type=3：下架天数（0 代表永久下架）. */
  @SerializedName("suspended_days")
  private Integer suspendedDays;

  /** event_type=5：封禁的页面路径. */
  @SerializedName("path")
  private String path;

  /**
   * 从 detail JSON 字符串反序列化.
   *
   * @param detailJson detail 原始 JSON 字符串
   * @return 解析后的 {@link WxMaPunishDetail}，空白输入返回 null
   */
  public static WxMaPunishDetail fromJson(String detailJson) {
    if (StringUtils.isBlank(detailJson)) {
      return null;
    }
    return WxMaGsonBuilder.create().fromJson(detailJson, WxMaPunishDetail.class);
  }

  /**
   * 兼容单个整数或整数数组的 Gson 适配器.
   */
  public static class FlexibleIntListAdapter extends TypeAdapter<List<Integer>> {
    @Override
    public void write(JsonWriter out, List<Integer> value) throws IOException {
      if (value == null) {
        out.nullValue();
        return;
      }
      out.beginArray();
      for (Integer item : value) {
        out.value(item);
      }
      out.endArray();
    }

    @Override
    public List<Integer> read(JsonReader in) throws IOException {
      JsonToken token = in.peek();
      if (token == JsonToken.NULL) {
        in.nextNull();
        return null;
      }
      if (token == JsonToken.NUMBER) {
        return Collections.singletonList(in.nextInt());
      }
      if (token == JsonToken.BEGIN_ARRAY) {
        List<Integer> list = new ArrayList<>();
        in.beginArray();
        while (in.hasNext()) {
          if (in.peek() == JsonToken.NULL) {
            in.nextNull();
          } else {
            list.add(in.nextInt());
          }
        }
        in.endArray();
        return list;
      }
      in.skipValue();
      return null;
    }
  }
}
