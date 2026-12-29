package me.chanjar.weixin.cp.bean.chatdata;

import com.google.gson.JsonElement;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 获取文件内容存档授权成员列表响应（/cgi-bin/docdata/get_auth_user_list）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/101873">获取文件内容存档授权成员列表</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpDocDataAuthUserListResult extends WxCpBaseResp implements Serializable {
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
    return WxCpChatDataAuthUserListResult.parseHasMore(this.hasMore);
  }

  /**
   * 判断是否还有更多未拉取的数据.
   *
   * @return true 表示还有更多数据
   */
  public boolean hasMore() {
    return Boolean.TRUE.equals(getHasMoreFlag());
  }

  public static WxCpDocDataAuthUserListResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpDocDataAuthUserListResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 文件内容存档授权成员信息.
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
  }
}
