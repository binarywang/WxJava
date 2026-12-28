package com.github.binarywang.wxpay.bean.brandmembercard;

import org.apache.commons.lang3.StringUtils;

import java.util.regex.Pattern;

/** 微信支付下单时的商家名片会员实时动态。 */
public final class MemberCardActivity {
  private static final int[] PARAMETER_COUNTS = {0, 1, 1, 0, 2, 2, 2, 2, 1, 2, 2, 2, 2, 1, 3, 3, 2, 1};
  private static final Pattern RESERVED = Pattern.compile("(?:^|&)(?:cell|card_id|user_card_code)=");

  private MemberCardActivity() {
  }

  /**
   * 生成<a href="https://pay.weixin.qq.com/doc/v3/partner/4015534755">下单同步用户实时动态</a>的附加数据。
   * 传入下单请求的 attach 字段。模板 0 仅展示开通入口，其他模板可能在支付成功后自动开卡。
   *
   * @param attach 原附加数据，可为空，不能重复包含会员动态字段
   * @param cardId 会员卡模板ID
   * @param userCardCode 商家分配的会员卡号，使用平台分配时传 null
   * @param templateId 动态模板ID，最多5位数字
   * @param parameters 按模板顺序传入变量和子模板ID，子模板ID最多7位，例如模板1传入 "400" 表示增加400积分
   * @return 拼接后的完整 attach，最多128个字符
   * @throws IllegalArgumentException 参数缺失、包含分隔符、重复指定会员动态或长度超限
   */
  public static String buildAttach(String attach, String cardId, String userCardCode,
                                   int templateId, String... parameters) {
    String prefix = StringUtils.defaultString(attach);
    if (RESERVED.matcher(prefix).find()) {
      throw new IllegalArgumentException("附加数据中已有会员动态字段");
    }
    if (StringUtils.isBlank(cardId) || cardId.length() > 32 || StringUtils.containsAny(cardId, '[', ']', '&')) {
      throw new IllegalArgumentException("无效的会员卡模板ID");
    }
    if (userCardCode != null && (!userCardCode.matches("[!-~]{1,32}")
      || StringUtils.containsAny(userCardCode, '[', ']'))) {
      throw new IllegalArgumentException("无效的会员卡号");
    }
    StringBuilder result = new StringBuilder(prefix);
    if (!prefix.isEmpty() && !prefix.endsWith("&")) {
      result.append('&');
    }
    result.append("cell=[").append(buildCell(templateId, parameters));
    result.append("]&card_id=[").append(cardId).append(']');
    if (userCardCode != null) {
      result.append("&user_card_code=[").append(userCardCode).append(']');
    }
    if (result.length() > 128) {
      throw new IllegalArgumentException("下单附加数据不能超过128个字符");
    }
    return result.toString();
  }

  /**
   * 组装会员动态的 cell 内容。非微信支付渠道通过创建用户动态接口提交此值，无需添加方括号。
   *
   * @param templateId 动态模板ID，最多5位数字
   * @param parameters 按模板顺序传入变量和子模板ID
   * @return 动态内容，最多128个字符，例如 15_1200_1
   * @throws IllegalArgumentException 模板ID、参数或总长度无效
   */
  public static String buildCell(int templateId, String... parameters) {
    if (templateId < 0 || templateId > 99999 || parameters == null) {
      throw new IllegalArgumentException("无效的动态模板ID或参数");
    }
    checkTemplateParameters(templateId, parameters);
    StringBuilder result = new StringBuilder().append(templateId);
    for (String value : parameters) {
      if (StringUtils.isBlank(value) || StringUtils.containsAny(value, '[', ']', '_', '&')) {
        throw new IllegalArgumentException("动态模板参数为空或包含分隔符");
      }
      result.append('_').append(value);
    }
    if (result.length() > 128) {
      throw new IllegalArgumentException("会员动态内容不能超过128个字符");
    }
    return result.toString();
  }

  private static void checkTemplateParameters(int id, String[] parameters) {
    // 模板 0 到 17 来自动态类别表。后续增加的模板只校验通用格式。
    if (id >= PARAMETER_COUNTS.length) {
      return;
    }
    // 文档的两个示例还允许模板 15 仅传金额，或传积分和子模板ID。
    boolean example = id == 15 && (parameters.length == 1 || parameters.length == 2);
    if (!example && parameters.length != PARAMETER_COUNTS[id]) {
      throw new IllegalArgumentException("动态模板参数数量不符合要求");
    }
    if (id == 4 || id == 5 || id == 9 || id == 10 || id == 14 || id == 16 || (id == 15 && parameters.length > 1)) {
      String subId = parameters[id == 16 ? 0 : parameters.length - 1];
      if (subId == null || !subId.matches("[0-9]{1,7}")) {
        throw new IllegalArgumentException("子模板ID应为1至7位数字");
      }
    }
  }
}
