# 公众号用户标签

[场景索引](../business.md) · [依赖与配置](../configuration.md#mp) · `WxMpService`

使用目标公众号已有标签的 ID。按账号和标签分组，先去重再按接口限制分批。

```java
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;

class MpTags {
  static boolean assign(WxMpService mp, Long tagId, String[] openids) throws WxErrorException {
    return mp.getUserTagService().batchTagging(tagId, openids);
  }
}
```

仅在返回 true 时标记本批成功。失败时保留批次范围，核对实际标签后再决定是否重试。

## 验收

模拟两批一成一败，确认只补偿失败批次。跨应用 OpenID 在调用前拒绝。
