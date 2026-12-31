package me.chanjar.weixin.qidian.bean.dial;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;
import me.chanjar.weixin.qidian.bean.common.QidianResponse;

import java.util.List;

/**
 * IVR 列表响应.
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class IVRListResponse extends QidianResponse {
  private List<Ivr> node;

  public static IVRListResponse fromJson(String json) {
    return WxGsonBuilder.create().fromJson(json, IVRListResponse.class);
  }
}
