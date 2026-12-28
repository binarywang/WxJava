package me.chanjar.weixin.cp.bean.devicedata;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/** 门禁通行记录分页。按上传时间排序，调用方应对重复记录去重。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxCpAccessControlDataResult implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("errcode")
  private Integer errcode;

  @SerializedName("errmsg")
  private String errmsg;

  @SerializedName("accesscontrol_data")
  private AccessControlData accessControlData;

  /** 非空表示可能还有记录，空字符串表示最后一页。 */
  @SerializedName("next_cursor")
  private String nextCursor;

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class AccessControlData implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("items")
    private List<Item> items;
  }

  @Getter
  @Setter
  @Accessors(chain = true)
  public static class Item implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("open_userid")
    private String openUserId;

    /** 0成员、1访客、2学生。 */
    @SerializedName("user_type")
    private Integer userType;

    /** 通行时间，Unix秒。 */
    @SerializedName("timestamp")
    private Long timestamp;

    /** 1进门、2出门、3方向未知。 */
    @SerializedName("pass_type")
    private Integer passType;

    /** 1人脸、2二维码、3远程开门、4指纹。 */
    @SerializedName("pass_method")
    private Integer passMethod;

    @SerializedName("device_sn")
    private String deviceSn;
  }
}
