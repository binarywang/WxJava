package me.chanjar.weixin.qidian.bean.call;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.common.util.json.WxGsonBuilder;
import me.chanjar.weixin.qidian.bean.common.QidianResponse;

/**
 * 总机号列表拉取响应.
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class GetSwitchBoardListResponse extends QidianResponse {
  private SwitchBoardList data;

  public static GetSwitchBoardListResponse fromJson(String result) {
    return WxGsonBuilder.create().fromJson(result, GetSwitchBoardListResponse.class);
  }
}
