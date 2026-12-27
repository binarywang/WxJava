package cn.binarywang.wx.miniapp.bean.b2b;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 上传商户图片请求。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxMaB2bUploadMerchantFileRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 必填。 */
  @SerializedName("file_name")
  private String fileName;

  /** 必填，文件内容的 Base64 编码。 */
  @SerializedName("file")
  private String file;
}
