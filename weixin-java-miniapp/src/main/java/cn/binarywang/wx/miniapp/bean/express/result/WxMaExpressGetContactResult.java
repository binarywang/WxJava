package cn.binarywang.wx.miniapp.bean.express.result;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 面单联系人查询结果。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxMaExpressGetContactResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 运单号。 */
  @SerializedName("waybill_id")
  private String waybillId;
  /** 发件人信息。 */
  private Contact sender;
  /** 收件人信息。 */
  private Contact receiver;
  /** 面单联系人。 */
  @Data
  public static class Contact implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 姓名。 */
    private String name;
    /** 座机号码。 */
    private String tel;
    /** 手机号码。 */
    private String mobile;
    /** 已合并省、市、区的详细地址。 */
    private String address;
  }
}
