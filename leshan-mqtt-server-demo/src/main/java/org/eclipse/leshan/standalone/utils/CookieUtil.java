package org.eclipse.leshan.standalone.utils;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class CookieUtil {
    public static final String jwtTokenCookieName = "token";

    public static void create(HttpServletResponse httpServletResponse, String value, Boolean secure, Integer maxAge, String domain) {
        Cookie cookie = new Cookie(jwtTokenCookieName, value);
        cookie.setSecure(secure);
        cookie.setHttpOnly(true);
        cookie.setMaxAge(maxAge);
        cookie.setDomain(domain);
        cookie.setPath("/");
        httpServletResponse.addCookie(cookie);
    }

    public static void clear(HttpServletResponse httpServletResponse, String name) {
        Cookie cookie = new Cookie(name, null);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setMaxAge(0);
        httpServletResponse.addCookie(cookie);
    }

    public static String getValue(HttpServletRequest httpServletRequest, String name) {
        Cookie[] cookies =  httpServletRequest.getCookies();
        if (cookies != null) {
            // 遍历数组
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals(name)) {
                    // 取出cookie的值
                    String value = cookie.getValue();
                    // 字符串转long
                    return value;

                }
            }
        }
        return null;
    }
}

