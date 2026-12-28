# 小程序文本内容安全

[场景索引](../business.md) · [依赖与配置](../configuration.md#miniapp) · `WxMaService`

“小程序评论审核”和“微信小程序发帖前检测敏感词”可使用本指南。图片、音频和视频需单独审核，不能用文本审核结果放行。

发布前从当前会话取得小程序 OpenID，场景值按实际业务选择。使用请求对象重载获取审核建议。

```java
import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.security.WxMaMsgSecCheckCheckRequest;
import cn.binarywang.wx.miniapp.bean.security.WxMaMsgSecCheckCheckResponse;
import me.chanjar.weixin.common.error.WxErrorException;

class MiniappContent {
  enum Decision { PENDING, PUBLISH, REVIEW, REJECT }

  static WxMaMsgSecCheckCheckResponse check(WxMaService ma, String openid, int scene, String text)
      throws WxErrorException {
    WxMaMsgSecCheckCheckRequest request = WxMaMsgSecCheckCheckRequest.builder()
        .version("2").openid(openid).scene(scene).content(text).build();
    return ma.getSecurityService().checkMessage(request);
  }

  static Decision decide(WxMaMsgSecCheckCheckResponse response) {
    if (response == null || response.getErrcode() == null || response.getErrcode() != 0
        || response.getResult() == null) {
      return Decision.PENDING;
    }
    String suggest = response.getResult().getSuggest();
    if ("pass".equals(suggest)) {
      return Decision.PUBLISH;
    }
    if ("review".equals(suggest)) {
      return Decision.REVIEW;
    }
    return "risky".equals(suggest) ? Decision.REJECT : Decision.PENDING;
  }
}
```

从业务会话和当前 AppID 查找草稿作者的 OpenID，保存本次送审的草稿版本。按 `result.suggest` 总评决定下一步，不能用单条 `detail` 的通过结果代替总评。旧版 `checkMessage(String)` 只返回布尔值，无法区分复核与风险。

只有 `PUBLISH` 才能尝试发布。写入时同时核对草稿版本和待审状态，避免把旧的通过结果用于修改后的正文。版本变化时重新送审。SDK 抛出异常或返回未识别的建议时保留待审，不记录原文。

## Spring MVC 接入

用 `python3 scripts/ai-docs/wxjava.py template miniapp-content` 查看[完整模板](../templates/README.md)。单账号 Starter 注入 `WxMaService`。将登录用户映射到 `Principal`，注册实现 `MiniappContentService.Drafts` 的 Spring Bean。

1. 客户端调用 `POST /wechat/miniapp/drafts/{draftId}/submit`，只传草稿编号。未登录返回 401。
2. `load` 按 AppID、登录用户和草稿编号查有权送审的待审版本，返回版本号、作者 OpenID、场景和原文。此模板只处理场景 1 和 2。正文、作者或场景变更时必须更新版本号。
3. `apply` 在一个事务内按相同的应用、用户、草稿、版本和待审状态做条件更新。仅更新一行才返回 true。草稿不可用或条件不再满足时接口返回 409，重新读取草稿后再送审。
4. HTTP 200 表示决定已保存。只有 `decision=PUBLISHED` 表示已发布，`REVIEW` 转人工复核，`REJECTED` 拒绝发布。审核异常、响应缺失或建议未知时返回 502，不更新草稿。

## 验收

用[文本审核离线评测](../evaluation.md#小程序文本内容安全)模拟 pass、review、risky、空结果、超时及审核期间的编辑。联调时确认复核队列和发布入口都遵守同一套版本检查。
