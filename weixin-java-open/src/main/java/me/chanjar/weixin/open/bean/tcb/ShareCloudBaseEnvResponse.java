package me.chanjar.weixin.open.bean.tcb;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = {"errList", "msgInfoList"})
public class ShareCloudBaseEnvResponse extends WxOpenResult implements Serializable {
  private static final long serialVersionUID = 316444074975118997L;

  @SerializedName("err_list")
  private List<ErrListDTO> errList;

  @SerializedName("msg_info_list")
  private List<MsgInfoDTO> msgInfoList;

  /**
   * 保留原有单参构造器以保证向后兼容.
   *
   * @param errList 错误列表
   */
  public ShareCloudBaseEnvResponse(List<ErrListDTO> errList) {
    this.errList = errList;
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class ErrListDTO implements Serializable {
    private static final long serialVersionUID = 316444074975118998L;

    @SerializedName("env")
    private String env;
    @SerializedName("appid")
    private String appid;
    @SerializedName("errmsg")
    private String errmsg;
  }

  /**
   * 环境共享确认信息.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"url"})
  public static class MsgInfoDTO implements Serializable {
    private static final long serialVersionUID = 316444074975118999L;

    @SerializedName("appid")
    private String appid;
    @SerializedName("url")
    private String url;
  }
}
