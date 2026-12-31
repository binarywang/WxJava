package me.chanjar.weixin.open.bean.tcbComponent;

import com.google.gson.annotations.SerializedName;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import me.chanjar.weixin.open.bean.result.WxOpenResult;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@ToString
public class GetShareCloudBaseEnvResponse extends WxOpenResult implements Serializable {
  private static final long serialVersionUID = -6267755285547585403L;

  @SerializedName("relation_data")
  private List<RelationDataDTO> relationData;

  @SerializedName("err_list")
  private List<ErrListDTO> errList;

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class RelationDataDTO implements Serializable {
    private static final long serialVersionUID = -6267755285547585404L;

    @SerializedName("appid")
    private String appid;
    @SerializedName("env_list")
    private List<String> envList;
  }

  @Getter
  @Setter
  @EqualsAndHashCode
  @ToString
  public static class ErrListDTO implements Serializable {
    private static final long serialVersionUID = -6267755285547585405L;

    @SerializedName("appid")
    private String appid;
    @SerializedName("errmsg")
    private String errmsg;
  }
}
