package me.chanjar.weixin.cp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.cp.bean.WxCpBaseResp;
import me.chanjar.weixin.cp.bean.report.WxCpGridCategoryList;
import me.chanjar.weixin.cp.bean.report.WxCpGridCategoryResult;
import me.chanjar.weixin.cp.bean.report.WxCpGridList;
import me.chanjar.weixin.cp.bean.report.WxCpGridMembership;
import me.chanjar.weixin.cp.bean.report.WxCpGridRequest;
import me.chanjar.weixin.cp.bean.report.WxCpGridResult;

/**
 * 居民联系的网格与事件分类服务。
 * 自建应用需配置到居民联系可调用接口的应用中，代开发应用须勾选居民联系权限。
 */
public interface WxCpGridService {

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94482">查询成员管理和参与的网格</a>。
   *
   * @param userId 成员的 userid
   * @return 成员管理的网格和作为成员参与的网格
   * @throws WxErrorException 企业微信接口调用失败
   * @throws IllegalArgumentException 参数为空或不符合接口约束
   */
  WxCpGridMembership getUserGridInfo(String userId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94536">添加网格事件分类</a>。
   *
   * @param categoryName 分类名，最多 30 个字，同一一级分类下的二级分类名称须唯一
   * @param level 层级，1 或 2
   * @param parentCategoryId 所属一级分类 ID，二级分类必填，一级分类忽略
   * @return 新分类的 ID
   * @throws WxErrorException 企业微信接口调用失败
   * @throws IllegalArgumentException 参数为空或不符合接口约束
   */
  WxCpGridCategoryResult addCategory(String categoryName, int level, String parentCategoryId)
    throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94537">修改网格事件分类</a>。
   *
   * @param categoryId 分类 ID
   * @param categoryName 分类名，最多 30 个字，同一一级分类下的二级分类名称须唯一
   * @param level 层级，1 或 2
   * @param parentCategoryId 所属一级分类 ID，二级分类必填，一级分类忽略
   * @return 修改结果
   * @throws WxErrorException 企业微信接口调用失败
   * @throws IllegalArgumentException 参数为空或不符合接口约束
   */
  WxCpBaseResp updateCategory(
    String categoryId, String categoryName, int level, String parentCategoryId)
    throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94538">删除网格事件分类</a>。
   *
   * @param categoryId 分类 ID
   * @return 删除结果
   * @throws WxErrorException 企业微信接口调用失败
   * @throws IllegalArgumentException 参数为空或不符合接口约束
   */
  WxCpBaseResp deleteCategory(String categoryId) throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94540">查询网格事件分类列表</a>。
   *
   * @return 一级、二级分类和所属一级分类 ID
   * @throws WxErrorException 企业微信接口调用失败
   */
  WxCpGridCategoryList listCategories() throws WxErrorException;

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94478">添加网格</a>。
   *
   * @param request 网格名称、父网格ID、负责人及可选的网格成员
   * @return 新网格ID和无效成员列表
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpGridResult addGrid(WxCpGridRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持添加网格");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94479">编辑网格</a>。
   *
   * @param gridId 待编辑的网格ID
   * @param request 网格信息，成员列表传空数组会清空所有成员，null 时省略该字段
   * @return 更新结果和无效成员列表
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpGridResult updateGrid(String gridId, WxCpGridRequest request) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持编辑网格");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94480">删除网格和子网格</a>。
   *
   * @param gridId 网格ID，显式空字符串代表根节点。目标及其子网格均无网格员时才能删除整个子树
   * @return 删除结果
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpBaseResp deleteGrid(String gridId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持删除网格和子网格");
  }

  /**
   * <a href="https://developer.work.weixin.qq.com/document/path/94481">查询网格列表</a>。
   *
   * @param gridId 目标网格ID，为空时查询根节点及其子节点，仅授权的自建应用可调用
   * @return 网格ID、名称、父节点、管理员和成员
   * @throws WxErrorException 企业微信接口调用失败
   */
  default WxCpGridList listGrids(String gridId) throws WxErrorException {
    throw new UnsupportedOperationException("当前实现不支持查询网格列表");
  }
}
