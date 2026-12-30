package me.chanjar.weixin.cp.bean.msgaudit;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

/**
 * 会话内容存档获取机器人信息响应（/cgi-bin/msgaudit/get_robot_info）.
 * <p>官方文档: <a href="https://developer.work.weixin.qq.com/document/path/91774">获取机器人信息</a></p>
 *
 * @author Binary Wang
 */
@Getter
@Setter
@Accessors(chain = true)
@ToString
@EqualsAndHashCode(callSuper = true)
public class WxCpMsgAuditRobotInfoResult extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 机器人信息主体.
   */
  @SerializedName("data")
  private RobotData data;

  /**
   * 从 JSON 字符串反序列化.
   *
   * @param json JSON 字符串
   * @return 响应对象
   */
  public static WxCpMsgAuditRobotInfoResult fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpMsgAuditRobotInfoResult.class);
  }

  /**
   * 机器人详情.
   */
  @Getter
  @Setter
  @Accessors(chain = true)
  @ToString
  @EqualsAndHashCode
  public static class RobotData implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 机器人 ID.
     */
    @SerializedName("robot_id")
    private String robotId;

    /**
     * 机器人名称.
     */
    @SerializedName("name")
    private String name;

    /**
     * 机器人创建者的 UserID.
     */
    @SerializedName("creator_userid")
    private String creatorUserId;
  }
}
