package me.chanjar.weixin.common.util;

import java.util.regex.Pattern;

/** 单条路由规则中一个正则条件的缓存，只保留最近使用的表达式。 */
public final class RulePattern {
  private volatile Pattern lastPattern;

  /**
   * 在首次匹配或表达式变更时编译，各线程使用独立的 Matcher。
   *
   * @param regex 正则表达式
   * @param input 待匹配文本
   * @return 整个文本是否匹配
   * @throws java.util.regex.PatternSyntaxException 表达式语法错误
   */
  public boolean matches(String regex, String input) {
    Pattern pattern = lastPattern;
    if (pattern == null || !pattern.pattern().equals(regex)) {
      pattern = Pattern.compile(regex);
      lastPattern = pattern;
    }
    return pattern.matcher(input).matches();
  }
}
