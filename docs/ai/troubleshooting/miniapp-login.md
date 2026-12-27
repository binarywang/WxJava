# 小程序登录失败

适用于调用 getSessionInfo 的登录流程。区分换取身份失败与已经得到身份但业务登录失败。

1. 确认客户端使用 wx.login 返回的新 code。拒绝空值，检查登录请求是否被网关或前端重复提交。手机号按钮的 detail.code 用于独立的[手机号接口](../scenarios/miniapp-phone.md)。
2. 核对服务端选择的小程序与客户端环境。若栈显示登录前先获取 access token，对照[历史修复 #4138](https://github.com/binarywang/WxJava/commit/801faeeda)及当前版本的 jsCode2SessionInfo 实现。
3. 已得到 OpenID 时检查 AppID 和 OpenID 组合绑定、用户状态及会话签发。不要用另一个应用的绑定记录补救。

运行[小程序示例](../examples/miniapp-login/MiniappFlowTest.java)，验证重复登录复用账号，空身份不签发会话。联调时重新发起登录获取新 code。
