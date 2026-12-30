package me.chanjar.weixin.mp.api;

import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.bean.qrcode.WxMpQrcodeJumpAddRequest;
import me.chanjar.weixin.mp.bean.qrcode.WxMpQrcodeJumpDeleteRequest;
import me.chanjar.weixin.mp.bean.qrcode.WxMpQrcodeJumpGetRequest;
import me.chanjar.weixin.mp.bean.qrcode.WxMpQrcodeJumpGetResult;
import me.chanjar.weixin.mp.bean.result.WxMpQrCodeTicket;

import java.io.File;

/**
 * <pre>
 * 二维码相关操作接口
 * 文档地址：https://mp.weixin.qq.com/wiki?action=doc&id=mp1443433542&t=0.9274944716856435
 * </pre>
 *
 * @author Binary Wang
 */
public interface WxMpQrcodeService {
    /**
     * <pre>
     * 换取临时二维码ticket
     * 详情请见: <a href="https://mp.weixin.qq.com/wiki?action=doc&id=mp1443433542&t=0.9274944716856435">生成带参数的二维码</a>
     * </pre>
     *
     * @param sceneId       场景值ID，临时二维码时为32位非0整型
     * @param expireSeconds 该二维码有效时间，以秒为单位。 最大不超过2592000（即30天），此字段如果不填，则默认有效期为30秒。
     * @return 二维码ticket，可用于获取二维码图片
     * @throws WxErrorException 微信API调用异常
     */
    WxMpQrCodeTicket qrCodeCreateTmpTicket(int sceneId, Integer expireSeconds) throws WxErrorException;


    /**
     * <pre>
     * 换取临时二维码ticket
     * 详情请见: <a href="https://mp.weixin.qq.com/wiki?action=doc&id=mp1443433542&t=0.9274944716856435">生成带参数的二维码</a>
     * </pre>
     *
     * @param sceneStr      场景值ID（字符串形式的ID），字符串类型，长度限制为1到64
     * @param expireSeconds 该二维码有效时间，以秒为单位。 最大不超过2592000（即30天），此字段如果不填，则默认有效期为30秒。
     * @return 二维码ticket，可用于获取二维码图片
     * @throws WxErrorException 微信API调用异常
     */
    WxMpQrCodeTicket qrCodeCreateTmpTicket(String sceneStr, Integer expireSeconds) throws WxErrorException;

    /**
     * <pre>
     * 换取永久二维码ticket
     * 详情请见: <a href="https://mp.weixin.qq.com/wiki?action=doc&id=mp1443433542&t=0.9274944716856435">生成带参数的二维码</a>
     * </pre>
     *
     * @param sceneId 场景值ID，最大值为100000（目前参数只支持1--100000）
     * @return 二维码ticket，可用于获取二维码图片
     * @throws WxErrorException 微信API调用异常
     */
    WxMpQrCodeTicket qrCodeCreateLastTicket(int sceneId) throws WxErrorException;

    /**
     * <pre>
     * 换取永久字符串二维码ticket
     * 详情请见: <a href="https://mp.weixin.qq.com/wiki?action=doc&id=mp1443433542&t=0.9274944716856435">生成带参数的二维码</a>
     * </pre>
     *
     * @param sceneStr 参数。字符串类型长度现在为1到64
     * @return 二维码ticket，可用于获取二维码图片
     * @throws WxErrorException 微信API调用异常
     */
    WxMpQrCodeTicket qrCodeCreateLastTicket(String sceneStr) throws WxErrorException;

    /**
     * <pre>
     * 换取二维码图片文件，jpg格式
     * 详情请见: <a href="https://mp.weixin.qq.com/wiki?action=doc&id=mp1443433542&t=0.9274944716856435">生成带参数的二维码</a>
     * </pre>
     *
     * @param ticket 二维码ticket，通过创建二维码接口获取
     * @return 二维码图片文件，jpg格式
     * @throws WxErrorException 微信API调用异常
     */
    File qrCodePicture(WxMpQrCodeTicket ticket) throws WxErrorException;

    /**
     * <pre>
     * 换取二维码图片url地址（可以选择是否生成压缩的网址）
     * 详情请见: <a href="https://mp.weixin.qq.com/wiki?action=doc&id=mp1443433542&t=0.9274944716856435">生成带参数的二维码</a>
     * </pre>
     *
     * @param ticket       二维码ticket
     * @param needShortUrl 是否需要压缩的二维码地址
     * @return 二维码图片的URL地址
     * @throws WxErrorException 微信API调用异常
     * @deprecated 请使用 {@link #qrCodePictureUrl(String)} 方法
     */
    @Deprecated
    String qrCodePictureUrl(String ticket, boolean needShortUrl) throws WxErrorException;

    /**
     * <pre>
     * 换取二维码图片url地址
     * 详情请见: <a href="https://mp.weixin.qq.com/wiki?action=doc&id=mp1443433542&t=0.9274944716856435">生成带参数的二维码</a>
     * </pre>
     *
     * @param ticket 二维码ticket，通过创建二维码接口获取
     * @return 二维码图片的URL地址
     * @throws WxErrorException 微信API调用异常
     */
    String qrCodePictureUrl(String ticket) throws WxErrorException;

    /**
     * 获取已设置的二维码规则（支持“扫普通二维码打开小程序”及“扫服务号二维码打开小程序”）.
     * <pre>
     * 请求地址：POST https://api.weixin.qq.com/cgi-bin/wxopen/qrcodejumpget?access_token=ACCESS_TOKEN
     * 文档地址：https://developers.weixin.qq.com/doc/service/api/qrcode/qrcodejump/api_qrcodejumpget.html
     * </pre>
     *
     * @param request 查询参数（获取普通二维码规则可传 {@code null}；获取服务号二维码规则需传 appid、get_type 等）
     * @return 二维码规则列表与配额信息
     * @throws IllegalArgumentException 参数组合无效（如 get_type=1 缺少 prefix_list 或超过 200 条、get_type=2 缺少分页参数）时抛出
     * @throws WxErrorException         微信接口调用失败
     */
    default WxMpQrcodeJumpGetResult getQrcodeJump(WxMpQrcodeJumpGetRequest request) throws WxErrorException {
      throw new UnsupportedOperationException("当前服务实现未提供获取已设置的二维码规则");
    }

    /**
     * 增加或修改二维码规则（支持“扫普通二维码打开小程序”及“扫服务号二维码打开小程序”）.
     * <pre>
     * 请求地址：POST https://api.weixin.qq.com/cgi-bin/wxopen/qrcodejumpadd?access_token=ACCESS_TOKEN
     * 文档地址：https://developers.weixin.qq.com/doc/service/api/qrcode/qrcodejump/api_qrcodejumpadd.html
     * </pre>
     *
     * @param request 二维码规则请求参数
     * @throws IllegalArgumentException 必填参数缺失或测试链接超过 5 条时抛出
     * @throws WxErrorException         微信接口调用失败
     */
    default void addQrcodeJump(WxMpQrcodeJumpAddRequest request) throws WxErrorException {
      throw new UnsupportedOperationException("当前服务实现未提供增加或修改二维码规则");
    }

    /**
     * 发布已设置的二维码规则.
     * <pre>
     * 请求地址：POST https://api.weixin.qq.com/cgi-bin/wxopen/qrcodejumppublish?access_token=ACCESS_TOKEN
     * 文档地址：https://developers.weixin.qq.com/doc/service/api/qrcode/qrcodejump/api_qrcodejumppublish.html
     * </pre>
     *
     * @param prefix 二维码规则（如果是服务号，则是服务号带参二维码 url）
     * @throws IllegalArgumentException prefix 为空时抛出
     * @throws WxErrorException         微信接口调用失败
     */
    default void publishQrcodeJump(String prefix) throws WxErrorException {
      throw new UnsupportedOperationException("当前服务实现未提供发布已设置的二维码规则");
    }

    /**
     * 删除已设置的二维码规则.
     * <pre>
     * 请求地址：POST https://api.weixin.qq.com/cgi-bin/wxopen/qrcodejumpdelete?access_token=ACCESS_TOKEN
     * 文档地址：https://developers.weixin.qq.com/doc/service/api/qrcode/qrcodejump/api_qrcodejumpdelete.html
     * </pre>
     *
     * @param request 删除规则请求参数
     * @throws IllegalArgumentException prefix 为空时抛出
     * @throws WxErrorException         微信接口调用失败
     */
    default void deleteQrcodeJump(WxMpQrcodeJumpDeleteRequest request) throws WxErrorException {
      throw new UnsupportedOperationException("当前服务实现未提供删除已设置的二维码规则");
    }

    /**
     * 删除已设置的二维码规则.
     * <pre>
     * 请求地址：POST https://api.weixin.qq.com/cgi-bin/wxopen/qrcodejumpdelete?access_token=ACCESS_TOKEN
     * 文档地址：https://developers.weixin.qq.com/doc/service/api/qrcode/qrcodejump/api_qrcodejumpdelete.html
     * </pre>
     *
     * @param prefix 二维码规则
     * @param appid  小程序 appid（删除“扫服务号二维码打开小程序”规则时传入，删除普通二维码规则可传 {@code null}）
     * @throws IllegalArgumentException prefix 为空时抛出
     * @throws WxErrorException         微信接口调用失败
     */
    default void deleteQrcodeJump(String prefix, String appid) throws WxErrorException {
      deleteQrcodeJump(WxMpQrcodeJumpDeleteRequest.builder().prefix(prefix).appid(appid).build());
    }

}
