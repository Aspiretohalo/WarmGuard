package com.busymango.WarmGuardBack.core.utils;

public class JwtUtils {

    private static final String signKey = "xlxlxlxlxlxlxlxlxlxlxlxlxlxlxlxlxlxl";//key要足够长才满足其安全条件
    private static final Long expire = 43200000L;

//    public static String generateJwt(Map<String, Object> claims) {
//        Map<String, Object> map = new HashMap<String, Object>() {
//            private static final long serialVersionUID = 1L;
//
//            {
//                put("uid", Integer.parseInt("123"));
//                put("expire_time", System.currentTimeMillis() + 1000 * 60 * 60 * 24 * 15);
//            }
//        };
//        JWTUtil.createToken(map, "1234".getBytes());
//
//        return null;
//    }

}
