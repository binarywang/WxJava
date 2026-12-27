package cn.binarywang.wx.miniapp.bean.b2b;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 查询商户号开通状态请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bGetRegistrationOrderRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  @SerializedName("out_registration_id")
  private String outRegistrationId;

  @SerializedName("page_index")
  private Integer pageIndex;

  @SerializedName("page_size")
  private Integer pageSize;
}
