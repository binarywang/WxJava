package cn.binarywang.wx.miniapp.bean.cloud;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 云开发描述扩展上传文件信息响应。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cloudbase/others/api_describeextensionuploadinfo.html">描述扩展上传文件信息</a>
 * <br>兼容顶层返回及 {@code Response} 包装结构，调用方统一通过 {@link #getFilesData()}、{@link #getRequestId()} 读取。
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
public class WxCloudDescribeExtensionUploadInfoResult extends WxMaBaseResponse {
  private static final long serialVersionUID = 1L;

  /** 待上传文件的信息数组。 */
  @SerializedName("FilesData")
  private List<FileData> filesData;

  /** 唯一请求 ID。 */
  @SerializedName("RequestId")
  private String requestId;

  /** 兼容网关或云调用返回的 Response 包装对象。 */
  @SerializedName("Response")
  private ResponseWrapper response;

  /** 若返回 Response 包装结构，将其字段展开至顶层便捷读取。 */
  public WxCloudDescribeExtensionUploadInfoResult normalize() {
    if (this.response != null) {
      if (this.filesData == null) {
        this.filesData = this.response.getFilesData();
      }
      if (this.requestId == null) {
        this.requestId = this.response.getRequestId();
      }
    }
    return this;
  }

  /** Response 包装对象。 */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Accessors(chain = true)
  public static class ResponseWrapper implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("FilesData")
    private List<FileData> filesData;

    @SerializedName("RequestId")
    private String requestId;
  }

  /** 扩展上传文件元信息。 */
  @Getter
  @Setter
  @EqualsAndHashCode
  @Accessors(chain = true)
  public static class FileData implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 模板里使用的地址（如 extension://xxx.zip）。 */
    @SerializedName("CodeUri")
    private String codeUri;

    /** 上传文件的临时地址，含签名。 */
    @SerializedName("UploadUrl")
    private String uploadUrl;

    /** 自定义密钥，为空表示不需要加密。 */
    @SerializedName("CustomKey")
    private String customKey;

    /** 文件大小限制，单位 MB。 */
    @SerializedName("MaxSize")
    private Long maxSize;
  }
}
