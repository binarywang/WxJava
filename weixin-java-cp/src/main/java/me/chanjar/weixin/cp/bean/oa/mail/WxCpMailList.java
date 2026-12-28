package me.chanjar.weixin.cp.bean.oa.mail;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 邮件群组和公共邮箱使用的嵌套列表。更新时省略整个字段表示保留，传入空列表表示清空。
 *
 * @param <T> 邮箱地址、成员标识或数值ID
 */
@Getter
@RequiredArgsConstructor
public class WxCpMailList<T> implements Serializable {
  private static final long serialVersionUID = 1L;

  @NonNull
  @SerializedName("list")
  private final List<T> list;
}
