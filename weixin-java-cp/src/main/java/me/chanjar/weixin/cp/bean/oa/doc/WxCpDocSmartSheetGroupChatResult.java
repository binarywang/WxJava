package me.chanjar.weixin.cp.bean.oa.doc;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.util.List;

/** 智能表格自动化群聊列表或会话详情。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpDocSmartSheetGroupChatResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  @SerializedName("has_more")
  private Boolean hasMore;

  @SerializedName("next_cursor")
  private String nextCursor;

  @SerializedName("chat_id_list")
  private List<String> chatIdList;

  @SerializedName("name")
  private String name;

  @SerializedName("owner")
  private String owner;

  /** 仅返回本企业成员 */
  @SerializedName("user_list")
  private List<String> userList;

  /**
   * 解析微信响应。
   *
   * @param json 响应 JSON
   * @return 智能表格自动化群聊列表或会话详情
   */
  public static WxCpDocSmartSheetGroupChatResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpDocSmartSheetGroupChatResult.class);
  }
}
