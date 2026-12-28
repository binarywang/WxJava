# 公众号用户标签

[场景索引](../business.md) · [依赖与配置](../configuration.md#mp) · `WxMpService`

使用目标公众号已有标签的 ID。先按当前 AppID、操作人和任务编号查出已授权的标签和待处理用户。每个任务只处理一个公众号的一个标签。按当前接口限制配置正整数 `batchSize`，先校验全部用户归属，再去重分批。

```java
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

class MpTags {
  static class Member {
    final String appId;
    final String openId;

    Member(String appId, String openId) {
      this.appId = appId;
      this.openId = openId;
    }
  }

  static boolean assign(WxMpService mp, Long tagId, List<Member> pending,
      int batchSize, Consumer<List<String>> confirm) throws WxErrorException {
    String appId = mp.getWxMpConfigStorage().getAppId();
    if (appId == null || appId.trim().isEmpty() || tagId == null || tagId <= 0
        || pending == null || batchSize <= 0 || confirm == null) {
      return false;
    }
    Set<String> unique = new LinkedHashSet<>();
    for (Member member : pending) {
      if (member == null || !appId.equals(member.appId) || member.openId == null
          || member.openId.trim().isEmpty()) {
        return false;
      }
      unique.add(member.openId);
    }
    List<String> openIds = new ArrayList<>(unique);
    for (int start = 0; start < openIds.size(); ) {
      int end = start + Math.min(batchSize, openIds.size() - start);
      List<String> batch = new ArrayList<>(openIds.subList(start, end));
      if (!mp.getUserTagService().batchTagging(tagId, batch.toArray(new String[0]))) {
        return false;
      }
      confirm.accept(batch);
      start = end;
    }
    return true;
  }
}
```

同一任务串行执行。`confirm` 按任务和本批 OpenID 持久化成功记录，再处理下一批。[当前 SDK 实现](../../../weixin-java-mp/src/main/java/me/chanjar/weixin/mp/api/impl/WxMpUserTagServiceImpl.java)收到非零错误码会抛出 `WxErrorException`。返回 false、请求异常或本地确认失败时都应停止。超时或确认失败时微信端可能已经打标，先核对实际标签，再重新加载未完成用户，避免重放整批任务。

## 验收

用[用户标签离线评测](../evaluation.md#公众号用户标签)模拟第二批失败、确认写入失败和重新调度。即使其他公众号的用户出现在最后一批且 OpenID 重复，也应在首次请求前拒绝。
