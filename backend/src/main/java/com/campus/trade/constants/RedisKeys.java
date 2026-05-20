package com.campus.trade.constants;

public interface RedisKeys {

    String LOGIN_TOKEN_PREFIX = "login:token:";
    String GOODS_DETAIL_PREFIX = "goods:detail:";
    String GOODS_VIEW_COUNT_PREFIX = "goods:view:";
    String USER_INFO_PREFIX = "user:info:";
    String CAPTCHA_PREFIX = "captcha:";

    static String loginToken(Long userId) {
        return LOGIN_TOKEN_PREFIX + userId;
    }

    static String goodsDetail(Long goodsId) {
        return GOODS_DETAIL_PREFIX + goodsId;
    }

    static String goodsViewCount(Long goodsId) {
        return GOODS_VIEW_COUNT_PREFIX + goodsId;
    }

    static String userInfo(Long userId) {
        return USER_INFO_PREFIX + userId;
    }

    static String captcha(String key) {
        return CAPTCHA_PREFIX + key;
    }
}
