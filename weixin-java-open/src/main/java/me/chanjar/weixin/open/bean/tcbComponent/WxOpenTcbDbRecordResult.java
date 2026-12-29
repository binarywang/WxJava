package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

import java.io.Serializable;
import java.util.List;

/**
 * 微信开放平台批量代云开发数据库记录管理返回结果.
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public class WxOpenTcbDbRecordResult extends WxOpenResult {
  private static final long serialVersionUID = 1L;

  /**
   * 插入成功的数据集合主键 _id 列表（insert 时返回）.
   */
  @SerializedName("id_list")
  private List<String> idList;

  /**
   * 删除记录数量（delete 时返回）.
   */
  @SerializedName("deleted")
  private Long deleted;

  /**
   * 更新条件匹配到的结果数（update 时返回）.
   */
  @SerializedName("matched")
  private Long matched;

  /**
   * 修改的记录数（update 时返回）.
   */
  @SerializedName("modified")
  private Long modified;

  /**
   * 新插入记录的 id（update 使用 set 操作新插入数据时返回）.
   */
  @SerializedName("id")
  private String id;

  /**
   * 分页信息（query 时返回）.
   */
  @SerializedName("pager")
  private Pager pager;

  /**
   * 记录 JSON 字符串数组（query 时返回）.
   */
  @SerializedName("data")
  private List<String> data;

  @Override
  public String toString() {
    return "WxOpenTcbDbRecordResult(errcode=" + getErrcode()
      + ", errmsg=" + getErrmsg()
      + ", idListSize=" + (idList == null ? 0 : idList.size())
      + ", deleted=" + deleted
      + ", matched=" + matched
      + ", modified=" + modified
      + ", id=" + id
      + ", pager=" + pager
      + ", dataSize=" + (data == null ? 0 : data.size()) + ")";
  }

  /**
   * 分页信息.
   */
  @Data
  public static class Pager implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 偏移量.
     */
    @SerializedName("offset")
    private Long offset;

    /**
     * 单次查询限制.
     */
    @SerializedName("limit")
    private Long limit;

    /**
     * 符合查询条件的记录总数.
     */
    @SerializedName("total")
    private Long total;
  }
}
