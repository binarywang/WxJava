package me.chanjar.weixin.cp.bean.external;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 客户群获取群模板列表响应（/cgi-bin/externalcontact/groupchat/get_room_template_list）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/92229">客户群「加入群聊」管理</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpGroupRoomTemplateListResult extends WxCpBaseResp implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 分页游标，下次请求时填写以获取之后分页的记录；返回空表示拉取完毕.
   */
  @SerializedName("next_cursor")
  private String nextCursor;

  /**
   * 群模板列表.
   */
  @SerializedName("room_template_list")
  private List<RoomTemplate> roomTemplateList;

  /**
   * 从 JSON 字符串反序列化.
   *
   * @param json JSON 字符串
   * @return 响应对象
   */
  public static WxCpGroupRoomTemplateListResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpGroupRoomTemplateListResult.class);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 群模板信息.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  public static class RoomTemplate implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 群模板 id.
     */
    @SerializedName("room_template_id")
    private Long roomTemplateId;

    /**
     * 群模板名称.
     */
    @SerializedName("name")
    private String name;

    /**
     * 群模板创建时间（Unix 时间戳，单位秒）.
     */
    @SerializedName("create_time")
    private Long createTime;
  }
}
