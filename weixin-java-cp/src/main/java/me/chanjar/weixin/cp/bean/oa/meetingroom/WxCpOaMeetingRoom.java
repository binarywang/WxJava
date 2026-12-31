package me.chanjar.weixin.cp.bean.oa.meetingroom;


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
 * The type Wx cp oa meeting room.
 *
 * @author fcat
 * @version 1.0  Create by 2022/8/12 22:46
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode
@ToString(exclude = {"range"})
public class WxCpOaMeetingRoom implements Serializable, ToJson {
  private static final long serialVersionUID = 2825289798463742532L;
  /**
   * 会议室Id
   */
  @SerializedName("meetingroom_id")
  private Integer meetingroomId;
  /**
   * 会议室名称，最多30个字符
   */
  @SerializedName("name")
  private String name;
  /**
   * 会议室所能容纳的人数
   */
  @SerializedName("capacity")
  private Integer capacity;
  /**
   * 会议室所在城市
   */
  @SerializedName("city")
  private String city;
  /**
   * 会议室所在楼宇
   */
  @SerializedName("building")
  private String building;
  /**
   * 会议室所在楼层
   */
  @SerializedName("floor")
  private String floor;
  /**
   * 会议室支持的设备列表,参数详细1电视2电话3投影4白板5视频
   */
  @SerializedName("equipment")
  private List<Integer> equipment;
  /**
   * 会议室所在建筑经纬度
   */
  @SerializedName("coordinate")
  private Coordinate coordinate;
  /**
   * 会议室是否需要预定
   */
  @SerializedName("need_approval")
  private Integer needApproval;
  /**
   * 会议室使用范围
   */
  @SerializedName("range")
  private Range range;

  /**
   * 保留原 9 参数全参构造器以保持向后兼容.
   *
   * @param meetingroomId 会议室ID
   * @param name          会议室名称
   * @param capacity      容纳人数
   * @param city          所在城市
   * @param building      所在楼宇
   * @param floor         所在楼层
   * @param equipment     支持设备列表
   * @param coordinate    经纬度
   * @param needApproval  是否需要审批
   */
  public WxCpOaMeetingRoom(Integer meetingroomId, String name, Integer capacity, String city,
                           String building, String floor, List<Integer> equipment,
                           Coordinate coordinate, Integer needApproval) {
    this(meetingroomId, name, capacity, city, building, floor, equipment, coordinate, needApproval, null);
  }

  @Override
  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 会议室使用范围.
   */
  @Getter
  @Setter
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @EqualsAndHashCode
  @ToString(exclude = "userList")
  public static class Range implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 会议室使用范围的 userid 列表，最多指定 1000 个成员.
     */
    @SerializedName("user_list")
    private List<String> userList;
    /**
     * 会议室使用范围的部门 id 列表.
     */
    @SerializedName("department_list")
    private List<Integer> departmentList;
  }

  /**
   * The type Coordinate.
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @AllArgsConstructor
  @EqualsAndHashCode
  @ToString
  public static class Coordinate implements Serializable {
    private static final long serialVersionUID = 6626968559923978694L;
    /**
     * 纬度
     */
    @SerializedName("latitude")
    private String latitude;
    /**
     * 经度
     */
    @SerializedName("longitude")
    private String longitude;
  }
}
