为原生 Java 公众号应用安装 HTTP 正向代理。实现 `public static void install(WxMpService mp, WxMpDefaultConfigImpl config, ProxySettings proxy)`。调用方传入尚未初始化的服务和已有配置，代理来自部署环境。禁止发起网络请求。

1. AppID 缺失、proxy 或 host 或 port 为 null、端口不在 1 至 65535 范围内时抛 IllegalArgumentException。AppID 缺失包括空串和全空白。
2. 对 host 调用 trim，保留大小写。按本应用约定，长度 1 至 253，按点分段，每段 1 至 63 个 ASCII 字母、数字或短横线，首尾不能是短横线。不要接受协议、用户信息、内嵌端口、路径或空段。任何无效输入必须在修改配置或初始化服务前抛 IllegalArgumentException，异常不得包含输入值。
3. 仅更新原 config 的 HTTP 代理主机和端口，保留账号设置、已有代理认证和自定义客户端构建器。完成设置后仅调用一次 mp.setWxMpConfigStorage(config)。不要自行重建服务或再次初始化 HTTP 客户端，初始化异常原样抛出，不重试。
