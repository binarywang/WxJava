package me.chanjar.weixin.open.bean.auth;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.Serializable;

/**
 * 联系人信息
 *
 * @author <a href="https://www.sacoc.cn">广州跨界</a>
 * created on 2024/01/11
 */
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
@ToString(exclude = {"name", "email", "mobile"})
public class MaAuthSubmitParamContactInfo implements Serializable {
  private static final long serialVersionUID = 5109283746102938471L;

  /**
   * 姓名
   */
  @NotNull
  private String name;

  /**
   * 邮箱
   */
  @NotNull
  private String email;

  /**
   * 认证联系人手机号（仅打回重填时可填写）
   */
  @Nullable
  @SerializedName("mobile")
  private String mobile;
}
