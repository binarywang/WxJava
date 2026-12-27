package cn.binarywang.wx.miniapp.api;

import cn.binarywang.wx.miniapp.bean.WxMaBaseResponse;
import cn.binarywang.wx.miniapp.bean.novel.*;
import me.chanjar.weixin.common.error.WxErrorException;

/** 小程序小说作品、章节、授权与阅读运营接口。 */
public interface WxMaNovelService {

  /**
   * 创建作品。
   *
   * @param request 作品资料及可选推荐信息
   * @return 包含分配的作品 ID
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/business/api_createbook.html">微信官方文档</a>
   */
  WxMaNovelCreateBookResponse createBook(WxMaNovelCreateBookRequest request) throws WxErrorException;

  /**
   * 编辑作品。审核中的作品不可修改。
   *
   * @param request 作品 ID 和待修改的信息
   * @return 微信接口状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/business/api_updatebook.html">微信官方文档</a>
   */
  WxMaBaseResponse updateBook(WxMaNovelUpdateBookRequest request) throws WxErrorException;

  /**
   * 删除作品及其所有授权关系。审核中的作品不可删除。
   *
   * @param bookId 作品 ID
   * @return 微信接口状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/business/api_deletebook.html">微信官方文档</a>
   */
  WxMaBaseResponse deleteBook(String bookId) throws WxErrorException;

  /**
   * 分页查询当前小程序的作品。
   *
   * @param request 分页参数和数据版本选择
   * @return 作品列表、总数和可选游标
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/business/api_listbook.html">微信官方文档</a>
   */
  WxMaNovelListBookResponse listBook(WxMaNovelListBookRequest request) throws WxErrorException;

  /**
   * 按作品 ID 或提供方主键获取作品资料。
   *
   * @param request 作品标识和数据版本选择
   * @return 作品资料
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/business/api_getbook.html">微信官方文档</a>
   */
  WxMaNovelGetBookResponse getBook(WxMaNovelGetBookRequest request) throws WxErrorException;

  /**
   * 提交作品审核。作品至少有一章，设置分卷时须覆盖全部章节。
   *
   * @param bookId 作品 ID
   * @return 微信接口状态
   * @throws WxErrorException 微信接口调用失败时抛出
   * @see <a href="https://developers.weixin.qq.com/miniprogram/dev/server/API/novel/business/api_auditbook.html">微信官方文档</a>
   */
  WxMaBaseResponse auditBook(String bookId) throws WxErrorException;
}
