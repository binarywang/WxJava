package me.chanjar.weixin.cp.bean.kf;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * The type Wx cp kf servicer list resp.
 *
 * @author leiin  created on  2022/1/26 4:29 下午
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = "servicerList")
@NoArgsConstructor
public class WxCpKfServicerListResp extends WxCpBaseResp {

  private static final long serialVersionUID = -5079770046571012449L;
  @SerializedName("servicer_list")
  private List<WxCpKfServicerStatus> servicerList;

  /**
   * The type Wx cp kf servicer status.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "userId")
  @NoArgsConstructor
  public static class WxCpKfServicerStatus implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("userid")
    private String userId;
    private Integer status;
    @SerializedName("department_id")
    private Integer departmentId;
  }

  /**
   * From json wx cp kf servicer list resp.
   *
   * @param json the json
   * @return the wx cp kf servicer list resp
   */
  public static WxCpKfServicerListResp fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpKfServicerListResp.class);
  }
}
