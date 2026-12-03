package com.aubadminton.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * File trong src/main/resources/static được phục vụ ở gốc "/" (vd: /login.html).
 * Nếu mở nhầm URL theo đường dẫn mã nguồn (vd: /src/main/resources/static/login.html)
 * thì chuyển hướng về đúng đường dẫn.
 */
@Controller
public class StaticPathRedirectController {

    private static final String SOURCE_PREFIX = "/src/main/resources/static";

    @GetMapping({SOURCE_PREFIX, SOURCE_PREFIX + "/**"})
    public String redirect(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        String target = path.substring(SOURCE_PREFIX.length());
        if (target.isEmpty()) target = "/";
        String query = request.getQueryString();
        return "redirect:" + target + (query != null ? "?" + query : "");
    }
}
