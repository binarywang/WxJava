package cn.binarywang.wx.miniapp.bean.cloud;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 云开发创建发短信任务请求。
 *
 * <p>文档：<a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/cloudbase/others/api_createsendsmstask.html">创建发短信任务</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@Accessors(chain = true)
public class WxCloudCreateSendSmsTaskRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 环境 ID（传 null 时默认使用配置中的云环境 ID）。 */
  @SerializedName("env")
  private String env;

  /** 短信 CSV 文件地址 CodeUri（必填）。 */
  @SerializedName("file_url")
  private String fileUrl;

  /** 短信模版 ID，默认值：844110（营销类短信模版 ID）。 */
  @SerializedName("template_id")
  private String templateId;
}
