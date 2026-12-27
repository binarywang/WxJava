package cn.binarywang.wx.miniapp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/** 检查加密信息结果。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaCheckEncryptedDataResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 微信响应字段名为vaild。 */
  @SerializedName(value = "vaild", alternate = "valid")
  private Boolean valid;

  /** 加密数据生成时间戳。 */
  @SerializedName("create_time")
  private Long createTime;
}
