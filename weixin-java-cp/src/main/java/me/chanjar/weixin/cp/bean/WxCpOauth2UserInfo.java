package me.chanjar.weixin.cp.bean;

import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <pre>
 *  用oauth2获取用户信息的结果类
 *  Created by BinaryWang on 2019/5/26.
 * </pre>
 * <p>
 * 文档1：https://developer.work.weixin.qq.com/document/path/91023
 *
 * @author <a href="https://github.com/binarywang">Binary Wang</a>
 */
@Getter
@Setter
@EqualsAndHashCode
@ToString(exclude = {"openId", "userId", "userTicket", "userDocTicket", "externalUserId",
  "parentUserId", "studentUserId"})
@Accessors(chain = true)
@NoArgsConstructor
public class WxCpOauth2UserInfo implements Serializable {
  private static final long serialVersionUID = -4301684507150486556L;

  private String openId;
  private String deviceId;
  private String userId;
  private String userTicket;
  /**
   * 文档检索票据，可在数据专区用于召回文档片段，有效期30天.
   */
  private String userDocTicket;
  private String expiresIn;
  private String externalUserId;
  private String parentUserId;
  private String studentUserId;

  /**
   * 保留既有 8 参构造器重载以兼容旧调用方.
   *
   * @param openId         非企业成员标识
   * @param deviceId       设备号
   * @param userId         成员UserID
   * @param userTicket     成员票据
   * @param expiresIn      有效时间
   * @param externalUserId 外部联系人ID
   * @param parentUserId   家长ID
   * @param studentUserId  学生ID
   */
  public WxCpOauth2UserInfo(String openId, String deviceId, String userId, String userTicket,
                            String expiresIn, String externalUserId, String parentUserId, String studentUserId) {
    this(openId, deviceId, userId, userTicket, null, expiresIn, externalUserId, parentUserId, studentUserId);
  }

  @Builder
  public WxCpOauth2UserInfo(String openId, String deviceId, String userId, String userTicket,
                            String userDocTicket, String expiresIn, String externalUserId,
                            String parentUserId, String studentUserId) {
    this.openId = openId;
    this.deviceId = deviceId;
    this.userId = userId;
    this.userTicket = userTicket;
    this.userDocTicket = userDocTicket;
    this.expiresIn = expiresIn;
    this.externalUserId = externalUserId;
    this.parentUserId = parentUserId;
    this.studentUserId = studentUserId;
  }

}
