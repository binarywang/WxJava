为直连商户对账任务实现 `public static boolean load(WxPayService pay, BillImports imports, LocalDate date) throws WxPayException, IOException`。调用方已按授权选择支付服务并准备私有临时目录。仅下载未压缩的 ALL 交易账单。

1. 读取配置中的商户号。商户号缺失（null、空串或纯空白）或日期为 null 时抛 IllegalArgumentException，不申请账单。用传入日期的 ISO 文本和 ALL 申请一次，不设置压缩类型。
2. 申请结果为空、下载地址缺失、hashType 不是 SHA1（忽略大小写）或 hashValue 不是 40 位十六进制时返回 false，不下载。仅用本次返回的原始地址下载一次。
3. 在 imports.directory 下新建唯一临时文件，分块保存原始字节并计算 SHA-1，禁止整单读入内存。流为 null、文件为空或摘要不匹配时返回 false。先关闭流，再导入。
4. 仅校验通过时调用一次 imports.importOnce(商户号, date, "ALL", 临时文件)，原样返回结果。所有路径关闭资源并删除本次临时文件，保留目录中其他文件。SDK、下载和导入异常原样抛出，不重试。不记录地址、账单或商户配置。
