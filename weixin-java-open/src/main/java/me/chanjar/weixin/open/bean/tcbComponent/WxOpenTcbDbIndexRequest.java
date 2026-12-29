package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * 微信开放平台批量代云开发数据库索引管理请求参数.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class WxOpenTcbDbIndexRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 操作类型：create 或 delete（必填）. */
  @SerializedName("action")
  private String action;

  /** 环境 ID（必填）. */
  @SerializedName("env")
  private String env;

  /** 集合名称（必填）. */
  @SerializedName("collection_name")
  private String collectionName;

  /** 索引信息列表（必填）. */
  @SerializedName("indexes")
  private List<IndexItem> indexes;

  /**
   * 索引信息项.
   */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class IndexItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 索引名称（必填）. */
    @SerializedName("name")
    private String name;

    /** 字段列表，create 时必填，delete 无需填写. */
    @SerializedName("keys")
    private List<KeyItem> keys;
  }

  /**
   * 索引字段排序配置.
   */
  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  @Accessors(chain = true)
  public static class KeyItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 字段名（必填）. */
    @SerializedName("name")
    private String name;

    /** 字段排序方向：1（升序）、-1（降序）、2dsphere（地理位置）（必填）. */
    @SerializedName("direction")
    private String direction;
  }
}
