package me.chanjar.weixin.cp.bean;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;
import me.chanjar.weixin.cp.util.json.WxCpGsonBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * 通讯录批量搜索请求参数.
 * <p>
 * 文档地址：<a href="https://developer.work.weixin.qq.com/document/path/91844">通讯录搜索</a>
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = "queryRequestList")
@Accessors(chain = true)
public class WxCpTpContactBatchSearchRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /**
   * 查询的企业corpid.
   */
  @SerializedName("auth_corpid")
  private String authCorpId;

  /**
   * 应用id，非0则只返回应用可见范围内的用户或部门.
   */
  @SerializedName("agentid")
  private Integer agentId;

  /**
   * 搜索请求列表，每次不超过50个.
   */
  @SerializedName("query_request_list")
  private List<QueryRequest> queryRequestList;

  public String toJson() {
    return WxCpGsonBuilder.create().toJson(this);
  }

  /**
   * 单条搜索请求.
   */
  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString(exclude = "queryWord")
  @Accessors(chain = true)
  public static class QueryRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @SerializedName("query_word")
    private String queryWord;

    @SerializedName("query_type")
    private Integer queryType;

    @SerializedName("query_range")
    private Integer queryRange;

    @SerializedName("limit")
    private Integer limit;

    @SerializedName("full_match_field")
    private Integer fullMatchField;

    @SerializedName("cursor")
    private String cursor;
  }
}
