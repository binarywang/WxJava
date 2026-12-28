package com.github.binarywang.wxpay.bean.businesscircle;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/** 商圈会员当日待积分状态。 */
@Getter
@Setter
@Accessors(chain = true)
public class PointsCommitResult implements Serializable {
  private static final long serialVersionUID = 1L;

  /** PENDING表示有待提交的积分，FINISHED表示没有待提交的积分，允许缺省。 */
  @SerializedName("points_commit_status")
  private String pointsCommitStatus;
}
