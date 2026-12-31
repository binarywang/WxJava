package me.chanjar.weixin.open.bean.auth;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.open.bean.result.WxOpenResult;
import org.jetbrains.annotations.NotNull;

/**
 * 小程序认证 提交操作 响应
 *
 * @author <a href="https://www.sacoc.cn">广州跨界</a>
 * created on 2024/01/11
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = {"taskId", "authUrl"})
public class MaAuthSubmitResult extends WxOpenResult {
  private static final long serialVersionUID = -3918274619283746511L;

  /**
   * 任务ID
   */
  @NotNull
  @SerializedName("taskid")
  private String taskId;

  /**
   * 小程序管理员授权链接
   */
  @NotNull
  @SerializedName("auth_url")
  private String authUrl;
}
