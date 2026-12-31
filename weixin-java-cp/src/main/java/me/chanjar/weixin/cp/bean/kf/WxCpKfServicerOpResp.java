package me.chanjar.weixin.cp.bean.kf;


import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.util.List;

/**
 * 添加/删除客服接待人员返回结果
 *
 * @author leiin  created on  2022/1/26 4:11 下午
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = "resultList")
@NoArgsConstructor
public class WxCpKfServicerOpResp extends WxCpBaseResp {

  private static final long serialVersionUID = -4082459764202987034L;

  @SerializedName("result_list")
  private List<WxCpKfServicerResp> resultList;

  /**
   * The type Wx cp kf servicer resp.
   */
  @Getter
  @Setter
  @EqualsAndHashCode(callSuper = true)
  @ToString(exclude = "userId")
  @NoArgsConstructor
  public static class WxCpKfServicerResp extends WxCpBaseResp {
    private static final long serialVersionUID = 1L;

    @SerializedName("userid")
    private String userId;
  }

  /**
   * From json wx cp kf servicer op resp.
   *
   * @param json the json
   * @return the wx cp kf servicer op resp
   */
  public static WxCpKfServicerOpResp fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpKfServicerOpResp.class);
  }
}
