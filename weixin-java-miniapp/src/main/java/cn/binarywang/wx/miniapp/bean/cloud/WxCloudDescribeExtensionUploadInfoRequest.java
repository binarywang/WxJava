package cn.binarywang.wx.miniapp.bean.cloud;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 云开发描述扩展上传文件信息请求。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cloudbase/others/api_describeextensionuploadinfo.html">描述扩展上传文件信息</a>
 * <br>说明：HTTPS 请求示例使用 {@code PostData} 包装，SDK 出站时自动封装为 {@code {"PostData": ...}}。
 */
@Getter
@Setter
@EqualsAndHashCode
@Accessors(chain = true)
public class WxCloudDescribeExtensionUploadInfoRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 待上传的文件列表（必填）。 */
  @SerializedName("ExtensionFiles")
  private List<ExtensionFile> extensionFiles;

  /** 待上传扩展文件条目。 */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Accessors(chain = true)
  public static class ExtensionFile implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 文件类型：FUNCTION（函数代码）、STATIC（静态托管代码）、SMS（短信文件）。 */
    @SerializedName("FileType")
    private String fileType;

    /** 文件名，长度不超过 24。 */
    @SerializedName("FileName")
    private String fileName;
  }
}
