package com.weblabs.lab15;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@WebServlet(name = "LoginServlet", urlPatterns = {"/", "/login"})
public class LoginServlet extends HttpServlet {
    private static final int ONE_WEEK_SECONDS = 7 * 24 * 60 * 60;
    private static final DateTimeFormatter LOGIN_TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession existingSession = request.getSession(false);
        if (existingSession != null && existingSession.getAttribute("username") != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        String lastUser = CookieUtil.find(request, "lastUser").orElse("");
        HtmlRenderer.login(request, response, lastUser, null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (isBlank(username) || isBlank(password)) {
            String lastUser = username == null ? "" : username.trim();
            HtmlRenderer.login(request, response, lastUser, "Enter both username and password.");
            return;
        }

        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }

        HttpSession session = request.getSession(true);
        session.setAttribute("username", username.trim());
        session.setAttribute("loginTime", LocalDateTime.now().format(LOGIN_TIME_FORMAT));
        session.setMaxInactiveInterval(10 * 60);

        CookieUtil.add(response, "lastUser", username.trim(), ONE_WEEK_SECONDS);
        CookieUtil.add(response, "theme", "light", ONE_WEEK_SECONDS);

        response.sendRedirect(request.getContextPath() + "/dashboard");
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
