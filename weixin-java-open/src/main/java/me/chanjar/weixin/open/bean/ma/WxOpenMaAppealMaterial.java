package me.chanjar.weixin.open.bean.ma;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;
import me.chanjar.weixin.common.util.xml.WxXmlAlias;
import me.chanjar.weixin.common.util.xml.WxXmlImplicit;

/** 针对一条违规材料提交的申诉理由与证明材料。 */
@Getter
@Setter
@Accessors(chain = true)
public class WxOpenMaAppealMaterial implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 申诉理由，必填。 */
  @WxXmlAlias("reason")
  @SerializedName("reason")
  private String reason;

  /** 上传临时素材返回的media_id列表，必填。 */
  @WxXmlImplicit(itemFieldName = "proof_material_id")
  @SerializedName("proof_material_ids")
  private List<String> proofMaterialIds;
}
