package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 微信开放平台批量代云开发数据库集合管理请求参数.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenTcbDbCollectionRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 环境 ID（必填）. */
  @SerializedName("env")
  private String env;

  /** 操作类型：get（查询）、add（增加）、del（删除）（必填）. */
  @SerializedName("action")
  private String action;

  /** 返回数据长度，action=get 时选填. */
  @SerializedName("limit")
  private Integer limit;

  /** 数据偏移量，action=get 时选填. */
  @SerializedName("offset")
  private Integer offset;

  /** 集合名称，action=add 或 del 时必填. */
  @SerializedName("collection_name")
  private String collectionName;
}
