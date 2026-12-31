package me.chanjar.weixin.cp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 通讯录批量搜索响应结果.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/91844">通讯录搜索</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "queryResultList")
public class WxCpTpContactBatchSearchResp extends WxCpBaseResp {
  private static final long serialVersionUID = 1L;

  /**
   * 搜索结果列表.
   */
  @SerializedName("query_result_list")
  private List<QueryResultItem> queryResultList;

  public static WxCpTpContactBatchSearchResp fromJson(String json) {
    return WxCpGsonBuilder.create().fromJson(json, WxCpTpContactBatchSearchResp.class);
  }

  /**
   * 单条搜索请求对应结果.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = {"queryRequest", "queryResult"})
  public static class QueryResultItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("query_request")
    private WxCpTpContactBatchSearchRequest.QueryRequest queryRequest;

    @SerializedName("query_result")
    private WxCpTpContactSearchResp.QueryResult queryResult;

    @SerializedName("is_last")
    private Boolean isLast;

    @SerializedName("next_cursor")
    private String nextCursor;

    @SerializedName("errcode")
    private Long errcode;

    @SerializedName("errmsg")
    private String errmsg;
  }
}
