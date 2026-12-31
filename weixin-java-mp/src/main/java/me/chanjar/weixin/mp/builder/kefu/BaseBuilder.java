package me.chanjar.weixin.mp.builder.kefu;

import me.chanjar.weixin.mp.bean.kefu.WxMpKefuMessage;

public class BaseBuilder<T> {
  protected String msgType;
  protected String toUser;
  protected Integer isAiMsg;
  protected String businessId;

  @SuppressWarnings("unchecked")
  public T toUser(String toUser) {
    this.toUser = toUser;
    return (T) this;
  }

  /**
   * 设置 AI 消息标记（0 不增加，1 增加“内容由第三方AI生成”提示）.
   */
  @SuppressWarnings("unchecked")
  public T isAiMsg(Integer isAiMsg) {
    this.isAiMsg = isAiMsg;
    return (T) this;
  }

  /**
   * 设置子商户ID.
   */
  @SuppressWarnings("unchecked")
  public T businessId(String businessId) {
    this.businessId = businessId;
    return (T) this;
  }

  public WxMpKefuMessage build() {
    WxMpKefuMessage m = new WxMpKefuMessage();
    m.setMsgType(this.msgType);
    m.setToUser(this.toUser);
    m.setIsAiMsg(this.isAiMsg);
    m.setBusinessId(this.businessId);
    return m;
  }
}
