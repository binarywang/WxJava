package me.chanjar.weixin.cp.bean.chatdata;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 获取会话存档授权成员列表响应（/cgi-bin/chatdata/get_auth_user_list）.
 * 官方文档: https://developer.work.weixin.qq.com/document/path/99962
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpChatDataAuthUserListResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 生效成员列表.
   */
  @SerializedName("auth_user_list")
  private List<AuthUser> authUserList;

  /**
   * 下一次查询时使用的游标.
   */
  @SerializedName("next_cursor")
  private String nextCursor;

  /**
   * 是否还有更多未拉取的数据（文档示例为 boolean，表格说明为 1/0 整型）.
   */
  @SerializedName("has_more")
  private JsonElement hasMore;

  /**
   * 解析 has_more 字段，兼容布尔值与整型（1 表示 true，0 表示 false）.
   *
   * @return 是否还有更多数据，未返回时为 null
   */
  public Boolean getHasMoreFlag() {
    return parseHasMore(this.hasMore);
  }

  /**
   * 判断是否还有更多未拉取的数据.
   *
   * @return true 表示还有更多数据
   */
  public boolean hasMore() {
    Boolean flag = getHasMoreFlag();
    return Boolean.TRUE.equals(flag);
  }

  /**
   * 解析 has_more JsonElement 工具方法，兼容布尔值与整型 1/0.
   *
   * @param element has_more 字段原始 JSON 元素
   * @return 解析后的布尔值，无法识别或为 null 时返回 null
   */
  public static Boolean parseHasMore(JsonElement element) {
    if (element == null || element.isJsonNull() || !element.isJsonPrimitive()) {
      return null;
    }
    JsonPrimitive primitive = element.getAsJsonPrimitive();
    if (primitive.isBoolean()) {
      return primitive.getAsBoolean();
    }
    if (primitive.isNumber()) {
      return primitive.getAsInt() != 0;
    }
    return null;
  }

  public static WxCpChatDataAuthUserListResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpChatDataAuthUserListResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 会话存档授权成员信息.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class AuthUser implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 授权成员的 userid.
     */
    @SerializedName("userid")
    private String userid;

    /**
     * 生效的版本列表：1 内部会话；2 内外部会话；3 内外部会话以及语音通话.
     */
    @SerializedName("edition_list")
    private List<Integer> editionList;
  }
}
