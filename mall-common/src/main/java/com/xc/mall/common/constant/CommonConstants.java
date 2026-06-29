package com.xc.mall.common.constant;

/**
 * 跨服务共用的常量：请求头名称、Redis key 前缀等。
 */
public final class CommonConstants {

    private CommonConstants() {
    }

    /** 客户端携带 token 的请求头 */
    public static final String AUTH_HEADER = "Authorization";

    /** token 前缀 */
    public static final String TOKEN_PREFIX = "Bearer ";

    /** 网关鉴权通过后，向下游透传的用户 ID */
    public static final String USER_ID_HEADER = "X-User-Id";

    /** 网关鉴权通过后，向下游透传的用户名 */
    public static final String USERNAME_HEADER = "X-User-Name";

    /** 购物车 Redis key 前缀，完整 key 形如 mall:cart:{userId} */
    public static final String CART_KEY_PREFIX = "mall:cart:";

    /** 商品详情缓存 key 前缀 */
    public static final String PRODUCT_CACHE_PREFIX = "mall:product:detail:";

    /** 登录 token 在 Redis 中的 key 前缀 */
    public static final String USER_TOKEN_PREFIX = "mall:user:token:";
}
