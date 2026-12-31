package me.chanjar.weixin.cp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 代开发应用群 ID 升级转换响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/99601">群ID的升级转换</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"items", "invalidChatIdList"})
public class WxCpTpChatIdConvertResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 转换结果列表.
   */
  @SerializedName("items")
  private List<Item> items;

  /**
   * 无法转换的群 ID 列表.
   */
  @SerializedName("invalid_chat_id_list")
  private List<String> invalidChatIdList;

  public static WxCpTpChatIdConvertResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpChatIdConvertResult.class);
  }

  /**
   * 群 ID 转换项.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"chatId", "newChatId"})
  public static class Item implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("chat_id")
    private String chatId;

    @SerializedName("new_chat_id")
    private String newChatId;
  }
}
