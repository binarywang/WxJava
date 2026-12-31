package me.chanjar.weixin.open.bean.auth;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;

/**
 * 小程序认证 重新提交操作 认证参数
 *
 * @author <a href="https://www.sacoc.cn">广州跨界</a>
 * created on 2024/01/11
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = {"taskId"})
public class MaAuthResubmitParamAuthData extends MaAuthSubmitParamAuthData {
  private static final long serialVersionUID = 8192038475610293847L;

  /**
   * 认证任务id
   */
  @NotNull
  @SerializedName("taskid")
  private String taskId;
}
