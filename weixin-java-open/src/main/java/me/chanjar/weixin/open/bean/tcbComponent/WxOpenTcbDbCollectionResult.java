package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

import java.io.Serializable;
import java.util.List;

/**
 * 微信开放平台批量代云开发数据库集合管理返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WxOpenTcbDbCollectionResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 集合信息列表（action=get 时返回）.
   */
  @SerializedName("collections")
  private List<CollectionInfo> collections;

  /**
   * 集合总数（action=get 时返回）.
   */
  @SerializedName("total")
  private Long total;

  /**
   * 数据库集合信息.
   */
  @Data
  public static class CollectionInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 集合名.
     */
    @SerializedName("name")
    private String name;

    /**
     * 表中文档数量.
     */
    @SerializedName("count")
    private Long count;

    /**
     * 表的大小（即表中文档总大小），单位：字节.
     */
    @SerializedName("size")
    private Long size;

    /**
     * 索引数量.
     */
    @SerializedName("index_count")
    private Long indexCount;

    /**
     * 索引占用大小，单位：字节.
     */
    @SerializedName("index_size")
    private Long indexSize;
  }
}
