package me.chanjar.weixin.cp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainGroupResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpChainListResult;
import me.chanjar.weixin.cp.bean.corpgroup.WxCpCorpGroupCorp;

import java.util.List;

/**
 * 企业互联相关接口
 *
 * @author libo <422423229@qq.com>
 * @since 2023-02-27 9:57 PM
 */
public interface WxCpCorpGroupService {
  /**
   * List app share info list.
   *
   * @param agentId      the agent id
   * @param businessType the business type
   * @param corpId       the corp id
   * @param limit        the limit
   * @param cursor       the cursor
   * @return the list
   * @throws WxErrorException the wx error exception
   */
  List<WxCpCorpGroupCorp> listAppShareInfo(Long agentId, Integer businessType, String corpId, Integer limit, String cursor) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/95820">获取上下游列表</a>。
   *
   * @return 应用可见的上下游 ID 及名称
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpChainListResult getChainList() throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取上下游列表");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/95820">获取上下游通讯录分组</a>。
   *
   * @param chainId 上下游 ID
   * @param groupId 可选，传 null 查询所有分组
   * @return 指定分组或所有可见分组
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpChainGroupResult getChainGroup(String chainId, Long groupId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持获取上下游通讯录分组");
  }
}
