package cn.binarywang.wx.miniapp.bean.eldermedical;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.TypeAdapter;
import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 长辈就医查询用户开通状态响应。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cityservice/elderMedical/api_cityservice_getmsgrelation.html">查询用户是否开通</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class WxMaElderMedGetMsgRelationResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 是否已开通/订阅（兼容微信返回 1/0 与 true/false）。 */
  @SerializedName("is_subscribed")
  @JsonAdapter(FlexibleBooleanAdapter.class)
  private Boolean isSubscribed;

  /** 兼容数字 1/0、字符串与布尔值的 Gson 适配器。 */
  public static class FlexibleBooleanAdapter extends TypeAdapter<Boolean> {
    @Override
    public void write(JsonWriter out, Boolean value) throws IOException {
      if (value == null) {
        out.nullValue();
      } else {
        out.value(value);
      }
    }

    @Override
    public Boolean read(JsonReader in) throws IOException {
      JsonToken token = in.peek();
      if (token == JsonToken.NULL) {
        in.nextNull();
        return null;
      }
      if (token == JsonToken.BOOLEAN) {
        return in.nextBoolean();
      }
      if (token == JsonToken.NUMBER) {
        return in.nextInt() != 0;
      }
      if (token == JsonToken.STRING) {
        String s = in.nextString();
        return "1".equals(s) || "true".equalsIgnoreCase(s);
      }
      in.skipValue();
      return null;
    }
  }
}
