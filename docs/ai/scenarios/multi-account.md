# 公众号多账号选择

[场景索引](../business.md) · [依赖与配置](../configuration.md#mp) · `WxMpService`

适用于原生 Java 已用 setMultiConfigStorages 注册多个公众号的顶层任务。服务端根据当前业务账号确定已登记的配置键。

```java
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.api.WxMpService;
import me.chanjar.weixin.mp.bean.menu.WxMpMenu;
import me.chanjar.weixin.mp.util.WxMpConfigStorageHolder;

class MultiAccount {
  static WxMpMenu read(WxMpService mp, String account) throws WxErrorException {
    try {
      if (account == null || account.chars().allMatch(Character::isWhitespace) || !mp.switchover(account)) {
        throw new IllegalArgumentException("未知公众号");
      }
      return mp.getMenuService().menuGet();
    } finally {
      WxMpConfigStorageHolder.remove();
    }
  }
}
```

`switchover` 返回 `false` 时，当前线程可能仍选中上一个公众号。此时必须停止处理，不调用菜单等业务接口。顶层任务负责清理线程选择。嵌套调用应先保存并恢复外层选择。异步任务必须在实际执行的线程中重新选择。

## 已使用多账号组件的项目

已有 [Spring Boot 多账号 Starter](../../../spring-boot-starters/wx-java-mp-multi-spring-boot-starter/README.md) 或 [Solon 多账号插件](../../../solon-plugins/wx-java-mp-multi-solon-plugin/README.md) 时，传入该组件提供的 `WxMpMultiServices`。服务端将业务账号映射到 `wx.mp.apps` 下的配置键，核对各自的 `app-id` 和 `app-secret`。

调用 `services.getWxMpService(account)`，返回空值时立即中止。已选中的服务直接用于菜单查询，无需再次调用 `switchover`。Spring Boot 共享模式会在线程内切换账号，顶层任务在 `finally` 中调用 `WxMpConfigStorageHolder.remove()`。

- Spring Boot 使用 `com.binarywang.spring.starter.wxjava.mp.service.WxMpMultiServices`。
- Solon 使用 `com.binarywang.solon.wxjava.mp_multi.service.WxMpMultiServices`。

运行 `python3 -B scripts/ai-docs/wxjava.py plan multi-account --project /absolute/app --classpath-file /absolute/app/target/wxjava-classpath.txt --verify`，按所选模块的实际依赖获取对应代码并编译预检。单账号组件无法直接提供上述多账号服务。

## 按实际依赖导出

在文档包或仓库根目录执行以下命令。使用同一个业务模块的[依赖清单](../onboarding.md)导出和预检。以下示例使用包含 TestNG 和 Mockito 的测试类路径，已有 JUnit 5 时两条命令都加 `--test-framework junit5`。

```shell
python3 scripts/ai-docs/wxjava.py template multi-account --classpath-file /absolute/app/target/wxjava-classpath.txt --maven-sdk auto --dest target/mp-accounts
python3 scripts/ai-docs/wxjava.py preflight multi-account --classpath-file /absolute/app/target/wxjava-classpath.txt --template all
mvn -f target/mp-accounts/pom.xml test
```

- 原生 SDK 可省略依赖清单，导出时改用明确版本，如 `--maven-sdk 4.8.7.B`。在启动时注册账号，明确默认键。调用 [MultiAccountService.read](../templates/multi-account/MultiAccountService.java) 前先校验业务账号权限，禁止直接信任客户端提供的配置键。
- 清单含唯一多账号组件时，核对导出结果中的 `registry` 与项目一致。注入现有 `WxMpMultiServices`，传入服务端配置键。单账号组件或混用多种组件时先核对启动模块依赖。
- 模板只读取菜单，未知账号抛出 `IllegalArgumentException`，平台异常向调用方传递。由宿主转换错误并避免回显配置。线程复用时，每次顶层调用都要重新选择。不要把已选中的共享服务缓存后传给其他线程。

## 验收

参见[离线用例](../examples/business/BusinessScenariosTest.java)。在同一线程按 A、空白账号、未知账号、B 调用。空白账号不能触发账号切换，未知账号不得读取 A 的菜单。模拟异常并确认上下文清理。
