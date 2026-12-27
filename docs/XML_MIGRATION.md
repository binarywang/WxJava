# 从 XStream 迁移到 WxJava XML 映射

本次变更移除了 SDK 对 XStream 的依赖。使用标准消息和支付 Bean 的应用可以继续调用
`fromXml`、`toXml`、`fromXML` 和 `toXML`。输出采用紧凑格式，空白、空元素及转义形式可能改变。
支付通知应答会保留消息中的空格和换行。

## 自定义消息

直接使用 XStream 类型的应用需要改代码并重新编译。移除的入口包括
`XStreamInitializer`、四个 `XStreamTransformer.register(Class, XStream)`、
企业微信的受保护实例表以及旧的 XStream 转换器类。
`XStreamTransformer` 仍提供消息读写方法。小程序 `registerExtendClass` 可预加载字段映射。
类加载不再依赖全局 ClassLoader。反射映射需要无参构造器，使用原生镜像时需保留相关构造器和字段。

新注解和映射入口位于 `me.chanjar.weixin.common.util.xml` 包。

| 原用法 | 新用法 |
| --- | --- |
| XStreamAlias | WxXmlAlias，alternate 指定备用读入名，item 指定包装列表项名 |
| XStreamOmitField | WxXmlOmitField，同时影响微信支付签名字段选择 |
| XStreamImplicit | WxXmlImplicit，itemFieldName 指定同级重复节点名 |
| XStreamCDataConverter | WxXmlCData，可用 child 指定一层子元素 |
| 自定义 XStream 转换器 | 在业务层将报文 DTO 转为业务对象，旧转换器不会自动执行 |

```java
@WxXmlAlias("xml")
public static class Notice {
  @WxXmlAlias(value = "MsgId", alternate = "MsgID")
  private Long id;

  @WxXmlAlias("Content")
  @WxXmlCData
  private String content;
}
```

用 `WxXmlMapper.fromXml(Notice.class, xml)` 读取，用 `WxXmlMapper.toXml(notice)` 输出。
只传入应用定义的可信 DTO 类型。映射包含父类字段，未标注的普通标量字段按 Java 名称处理。
静态、transient 和忽略字段不参与映射。嵌套对象和列表应显式标注，列表使用具体元素类型，
例如 `List<Notice>`。未知元素跳过映射，仍计入解析限额。输入流由调用方关闭。

## 输入约束

StAX 按事件读取并构建有界的元素和文本 DOM。报文类型由调用方和字段声明决定。
不支持 DTD、外部实体、对象引用、属性或带命名空间的元素。
根名必须匹配，未指定时使用 xml。重复的已映射单值字段会被拒绝。
格式或限额错误通常抛出 IllegalArgumentException，业务入口可能将其包装为原有 SDK 异常。

| 范围 | 上限 |
| --- | ---: |
| String 输入 | 4,194,304 个 UTF-16 代码单元 |
| InputStream 输入 | 4 MiB |
| 含根节点的深度 | 48 |
| 元素数 | 20,000 |
| StAX 事件数 | 100,000 |
| 元素名长度 | 128 |
| 单个元素直接文本 | 1,048,576 个 UTF-16 代码单元 |
| 单个映射列表、数组或合并文本项数 | 4,096 |
| 支付下标明细数，含嵌套记录 | 4,096，且不超过报文的不同直接子字段数 |

这些限制适用于新映射入口，不能代替应用对 HTTP 请求体、解压后内容和并发请求的限制。
支付 fastMode 保留现有的手工字段处理。其他独立 XML 工具仍可能使用 dom4j。
