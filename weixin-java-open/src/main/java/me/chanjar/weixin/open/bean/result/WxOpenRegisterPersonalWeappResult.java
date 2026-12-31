package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = {"taskid", "authorizeUrl"})
public class WxOpenRegisterPersonalWeappResult extends WxOpenResult {
  private static final long serialVersionUID = -7019283746501928372L;

  private String taskid;
  @SerializedName("authorize_url")
  private String authorizeUrl;
  @SerializedName("status")
  private Integer status;
}
