package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper = true)
public class WxOpenRegisterPersonalWeappResult extends WxOpenResult {
  @ToString.Exclude
  private String taskid;
  @ToString.Exclude
  @SerializedName("authorize_url")
  private String authorizeUrl;
  @SerializedName("status")
  private Integer status;
}
