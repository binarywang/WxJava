package me.chanjar.weixin.open.bean.result;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = {"userstr"})
public class WxOpenMaBindTesterResult extends WxOpenResult {

  private static final long serialVersionUID = -730133894662203011L;

  @SerializedName("userstr")
  private String userstr;

}
