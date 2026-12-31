package me.chanjar.weixin.open.bean.auth;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;

/**
 * 小程序认证 提交操作 参数
 *
 * @author <a href="https://www.sacoc.cn">广州跨界</a>
 * created on 2024/01/11
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@ToString(exclude = {"authData"})
public class MaAuthSubmitParam implements Serializable {
  private static final long serialVersionUID = -1029384756102938471L;

  /**
   * 认证信息
   */
  @NotNull
  @SerializedName("auth_data")
  private MaAuthSubmitParamAuthData authData;
}
