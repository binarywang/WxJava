package me.chanjar.weixin.cp.bean.oa.doc;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/** 智能表格自动化群聊请求，仅限创建此表的自建应用。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpDocSmartSheetGroupChatRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 智能表格ID */
  @SerializedName("docid")
  private String docId;

  /** 首次查询可省略 */
  @SerializedName("cursor")
  private String cursor;

  /** 每页默认100，最大200 */
  @SerializedName("limit")
  private Integer limit;

  /** 自动化规则创建的群聊ID */
  @SerializedName("chat_id")
  private String chatId;

  /** 新群主，移除原群主时必填 */
  @SerializedName("owner")
  private String owner;

  /** 添加的成员ID，最多500人 */
  @SerializedName("add_user_list")
  private List<String> addUserList;

  /** 移除的成员ID，最多500人 */
  @SerializedName("del_user_list")
  private List<String> delUserList;

  /**
   * 序列化请求。
   *
   * @return 请求 JSON
   */
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }
}
