package me.chanjar.weixin.cp.bean.oa.calendar;

import com.google.common.collect.ImmutableMap;
import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.common.bean.ToJson;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 日历.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a> created on  2020-09-20
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"organizer", "admins", "summary", "description", "shares", "publicRange"})
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxCpOaCalendar implements Serializable, ToJson {
  private static final long serialVersionUID = -817988838579546989L;

  /**
   * 保留原 8 参构造重载，确保向后兼容.
   */
  public WxCpOaCalendar(String calId, String organizer, Integer readonly, Integer setAsDefault,
                        String summary, String color, String description, List<ShareInfo> shares) {
    this.calId = calId;
    this.organizer = organizer;
    this.readonly = readonly;
    this.setAsDefault = setAsDefault;
    this.summary = summary;
    this.color = color;
    this.description = description;
    this.shares = shares;
  }

  /**
   * 变量名：cal_id
   * 是否必须：更新时必须提供
   * 描述：日历ID
   */
  @SerializedName("cal_id")
  private String calId;

  /**
   * 变量名：organizer
   * 是否必须：是
   * 描述：指定的组织者userid。注意该字段指定后不可更新
   */
  @SerializedName("organizer")
  private String organizer;

  /**
   * 日历的管理员userid列表，最多指定3人.
   */
  @SerializedName("admins")
  private List<String> admins;

  /**
   * 变量名：readonly
   * 是否必须：否
   * 描述：日历组织者对日历是否只读权限（即不可编辑日历，不可在日历上添加日程，仅可作为组织者删除日历）。0-否；1-是。默认为1，即只读
   */
  @SerializedName("readonly")
  private Integer readonly;

  /**
   * 变量名：set_as_default
   * 是否必须：否
   * 描述：是否将该日历设置为组织者的默认日历。0-否；1-是。默认为0，即不设为默认日历
   */
  @SerializedName("set_as_default")
  private Integer setAsDefault;

  /**
   * 变量名：summary
   * 是否必须：是
   * 描述：日历标题。1 ~ 128 字符
   */
  @SerializedName("summary")
  private String summary;

  /**
   * 变量名：color
   * 是否必须：是
   * 描述：日历在终端上显示的颜色，RGB颜色编码16进制表示，例如：”#0000FF” 表示纯蓝色
   */
  @SerializedName("color")
  private String color;

  /**
   * 变量名：description
   * 是否必须：否
   * 描述：日历描述。0 ~ 512 字符
   */
  @SerializedName("description")
  private String description;

  /**
   * 是否公共日历。0-否；1-是.
   */
  @SerializedName("is_public")
  private Integer isPublic;

  /**
   * 公开范围。仅当是公共日历时有效.
   */
  @SerializedName("public_range")
  private PublicRange publicRange;

  /**
   * 是否全员日历。0-否；1-是.
   */
  @SerializedName("is_corp_calendar")
  private Integer isCorpCalendar;

  /**
   * 变量名：shares
   * 是否必须：否
   * 描述：日历共享成员列表。最多2000人
   */
  @SerializedName("shares")
  private List<ShareInfo> shares;

  /**
   * 公开范围.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"userids", "partyids"})
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class PublicRange implements Serializable {
    private static final long serialVersionUID = -3192014476158301045L;

    /**
     * 公开的成员列表范围，最多指定1000个成员.
     */
    @SerializedName("userids")
    private List<String> userids;

    /**
     * 公开的部门列表范围，最多指定100个部门.
     */
    @SerializedName("partyids")
    private List<Long> partyids;
  }

  /**
   * The type Share info.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "userid")
  @NoArgsConstructor
  @AllArgsConstructor
  public static class ShareInfo implements Serializable {
    private static final long serialVersionUID = -4882781114860754679L;

    /**
     * 保留原 2 参构造重载，确保向后兼容.
     */
    public ShareInfo(String userid, Integer readonly) {
      this.userid = userid;
      this.readonly = readonly;
    }

    /**
     * 日历共享成员的id
     */
    private String userid;

    /**
     * 共享成员对日历是否只读权限（即不可编辑日历，不可在日历上添加日程，仅可以退出日历）。
     * 0-否；1-是。默认为1，即只读
     */
    private Integer readonly;

    /**
     * 日历通知范围成员权限（不填则默认为「可查看」）：1-可查看；3-仅查看闲忙状态.
     */
    private Integer permission;
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(ImmutableMap.of("calendar", this));
  }
}
