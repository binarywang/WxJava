package cn.binarywang.wx.miniapp.bean.novel;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.annotations.JsonAdapter;
import java.lang.reflect.Type;
import java.util.Collections;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/** 查询作品信息的响应。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaNovelGetBookResponse extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 作品信息。微信返回单个 JSON 对象时按一项列表读取。 */
  @JsonAdapter(BookDeserializer.class)
  private List<WxMaNovelBookInfo> book;

  static final class BookDeserializer implements JsonDeserializer<List<WxMaNovelBookInfo>> {
    @Override
    public List<WxMaNovelBookInfo> deserialize(JsonElement value, Type type,
                                               JsonDeserializationContext context) {
      if (value.isJsonObject()) {
        return Collections.singletonList(context.deserialize(value, WxMaNovelBookInfo.class));
      }
      return context.deserialize(value, type);
    }
  }
}
