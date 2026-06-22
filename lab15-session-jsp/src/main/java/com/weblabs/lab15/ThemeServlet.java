package com.weblabs.lab15;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(name = "ThemeServlet", urlPatterns = "/theme")
public class ThemeServlet extends HttpServlet {
    private static final int ONE_WEEK_SECONDS = 7 * 24 * 60 * 60;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("username") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String theme = "dark".equals(request.getParameter("theme")) ? "dark" : "light";
        CookieUtil.add(response, "theme", theme, ONE_WEEK_SECONDS);
        response.sendRedirect(request.getContextPath() + "/dashboard");
    }
}
