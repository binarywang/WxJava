package me.chanjar.weixin.qidian.bean.dial;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;
import me.chanjar.weixin.qidian.bean.common.QidianResponse;
import me.chanjar.weixin.qidian.util.json.WxQidianGsonBuilder;

/**
 * IVR 外呼响应.
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public class IVRDialResponse extends QidianResponse {
  private String callid;

  public static IVRDialResponse fromJson(String json) {
    return WxGsonBuilder.create().fromJson(json, IVRDialResponse.class);
  }

  @Override
  public String toString() {
    return WxQidianGsonBuilder.create().toJson(this);
  }
}
