package me.chanjar.weixin.qidian.bean.call;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 总机号分页列表容器.
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString
public class SwitchBoardList {
  private List<SwitchBoard> records;

  public List<String> switchBoards() {
    if (records == null || records.isEmpty()) {
      return Collections.emptyList();
    }
    return records.stream().map(SwitchBoard::getSwitchboard).collect(Collectors.toList());
  }
}
