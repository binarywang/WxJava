package cn.binarywang.wx.miniapp.bean.comment;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** 评价列表筛选条件。 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WxMaCommentListRequest implements Serializable {
  private static final long serialVersionUID = 1L;

  /** 开始时间，Unix 秒级时间戳。 */
  private Long startTime;

  /** 结束时间，Unix 秒级时间戳。 */
  private Long endTime;

  /** 1 为差评，2 为好评，3 为待处理差评，4 为待回复，5 为差评改评，6 为全部。 */
  private Integer filterType;

  /** 分页偏移，省略时为 0。 */
  private Integer offset;

  /** 分页大小，省略时为 8。 */
  private Integer limit;
}
