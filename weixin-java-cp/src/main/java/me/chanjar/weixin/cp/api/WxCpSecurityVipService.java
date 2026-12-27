package me.chanjar.weixin.cp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityVipJob;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityVipJobResult;
import me.chanjar.weixin.cp.bean.security.WxCpSecurityVipList;

import java.util.List;

/** 企业微信安全管理高级功能账号。 */
public interface WxCpSecurityVipService {

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99503">批量分配安全管理高级功能账号</a>。
   *
   * @param userIds 应用可见范围内的成员 userid 列表，单次最多 100 个
   * @return 异步任务编号及无效成员列表，使用 getBatchAddJobResult 查询执行结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpSecurityVipJob submitBatchAddJob(List<String> userIds) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99503">查询安全管理高级功能账号分配结果</a>。
   *
   * @param jobId 提交分配任务时返回的 jobid
   * @return 执行成功及失败的成员列表
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpSecurityVipJobResult getBatchAddJobResult(String jobId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99505">批量取消分配安全管理高级功能账号</a>。
   *
   * @param userIds 应用可见范围内的成员 userid 列表，单次最多 100 个
   * @return 异步任务编号及无效成员列表，使用 getBatchDeleteJobResult 查询执行结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpSecurityVipJob submitBatchDeleteJob(List<String> userIds) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99505">查询安全管理高级功能账号取消分配结果</a>。
   *
   * @param jobId 提交取消分配任务时返回的 jobid
   * @return 执行成功及失败的成员列表
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpSecurityVipJobResult getBatchDeleteJobResult(String jobId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/99506">查询安全管理高级功能账号列表</a>。
   *
   * @param cursor 首次查询可传 null，续查使用 nextCursor
   * @param limit 默认 100，最大 200
   * @return 当前页成员及游标，根据 hasMore 判断是否继续查询
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpSecurityVipList listUsers(String cursor, Integer limit) throws WxErrorException;
}
