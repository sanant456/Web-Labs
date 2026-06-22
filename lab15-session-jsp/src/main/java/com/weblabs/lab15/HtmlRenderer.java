package com.weblabs.lab15;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;

final class HtmlRenderer {
    private HtmlRenderer() {
    }

    static void login(HttpServletRequest request, HttpServletResponse response, String lastUser, String error)
            throws IOException {
        start(response, "Lab 15 - Login", "login-page");

        PrintWriter out = response.getWriter();
        out.println("<main class=\"auth-shell\">");
        out.println("<section class=\"auth-panel\">");
        out.println("<p class=\"eyebrow\">Java Servlet Lab</p>");
        out.println("<h1>Session Login</h1>");
        out.println("<p class=\"lead\">Sign in to create an HTTP session, store cookies, and enter the protected navigation area.</p>");

        if (!isBlank(error)) {
            out.println("<p class=\"error\">" + escape(error) + "</p>");
        }

        out.println("<form action=\"" + request.getContextPath() + "/login\" method=\"post\" class=\"stack-form\">");
        out.println("<label for=\"username\">Username</label>");
        out.println("<input id=\"username\" name=\"username\" type=\"text\" value=\"" + escape(lastUser) + "\" autocomplete=\"username\" required>");
        out.println("<label for=\"password\">Password</label>");
        out.println("<input id=\"password\" name=\"password\" type=\"password\" autocomplete=\"current-password\" required>");
        out.println("<button type=\"submit\">Login</button>");
        out.println("</form>");
        out.println("</section>");
        out.println("</main>");

        end(response);
    }

    static void dashboard(HttpServletRequest request, HttpServletResponse response, HttpSession session, String theme)
            throws IOException {
        String safeTheme = "dark".equals(theme) ? "dark" : "light";
        start(response, "Lab 15 - Dashboard", "theme-" + safeTheme);

        PrintWriter out = response.getWriter();
        nav(request, out);
        out.println("<main class=\"page-shell\">");
        out.println("<section class=\"page-header\">");
        out.println("<p class=\"eyebrow\">Protected Page</p>");
        out.println("<h1>Welcome, " + escape(value(session, "username")) + "</h1>");
        out.println("<p class=\"lead\">This page is available only while the server-side session is active.</p>");
        out.println("</section>");

        out.println("<section class=\"info-grid\">");
        out.println("<article class=\"info-card\">");
        out.println("<h2>Session</h2>");
        out.println("<p>Username: <strong>" + escape(value(session, "username")) + "</strong></p>");
        out.println("<p>Login time: <strong>" + escape(value(session, "loginTime")) + "</strong></p>");
        out.println("<p>Inactive timeout: <strong>10 minutes</strong></p>");
        out.println("</article>");

        out.println("<article class=\"info-card\">");
        out.println("<h2>Cookies</h2>");
        out.println("<p>The login servlet saves the last username for one week.</p>");
        out.println("<p>The theme preference is also stored in a cookie.</p>");
        out.println("<form action=\"" + request.getContextPath() + "/theme\" method=\"post\" class=\"inline-form\">");
        out.println("<label for=\"theme\">Theme</label>");
        out.println("<select id=\"theme\" name=\"theme\">");
        out.println("<option value=\"light\"" + selected(safeTheme, "light") + ">Light</option>");
        out.println("<option value=\"dark\"" + selected(safeTheme, "dark") + ">Dark</option>");
        out.println("</select>");
        out.println("<button type=\"submit\">Save</button>");
        out.println("</form>");
        out.println("</article>");
        out.println("</section>");
        out.println("</main>");

        end(response);
    }

    static void profile(HttpServletRequest request, HttpServletResponse response, HttpSession session)
            throws IOException {
        start(response, "Lab 15 - Profile", "");

        PrintWriter out = response.getWriter();
        nav(request, out);
        out.println("<main class=\"page-shell\">");
        out.println("<section class=\"page-header\">");
        out.println("<p class=\"eyebrow\">Navigation</p>");
        out.println("<h1>Profile</h1>");
        out.println("<p class=\"lead\">The profile page uses the same session check as the dashboard before rendering Java-generated HTML.</p>");
        out.println("</section>");

        out.println("<section class=\"info-grid single\">");
        out.println("<article class=\"info-card\">");
        out.println("<h2>Current User</h2>");
        out.println("<p>Name: <strong>" + escape(value(session, "username")) + "</strong></p>");
        out.println("<p>Session ID: <strong>" + escape(session.getId()) + "</strong></p>");
        out.println("<p>Use the navigation links to move between protected servlet routes.</p>");
        out.println("</article>");
        out.println("</section>");
        out.println("</main>");

        end(response);
    }

    private static void start(HttpServletResponse response, String title, String bodyClass)
            throws IOException {
        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();
        out.println("<!DOCTYPE html>");
        out.println("<html lang=\"en\">");
        out.println("<head>");
        out.println("<meta charset=\"UTF-8\">");
        out.println("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
        out.println("<title>" + escape(title) + "</title>");
        out.println("<style>");
        out.println(css());
        out.println("</style>");
        out.println("</head>");
        out.println("<body class=\"" + escape(bodyClass) + "\">");
    }

    private static void end(HttpServletResponse response) throws IOException {
        PrintWriter out = response.getWriter();
        out.println("</body>");
        out.println("</html>");
    }

    private static void nav(HttpServletRequest request, PrintWriter out) {
        String context = request.getContextPath();
        out.println("<nav class=\"top-nav\" aria-label=\"Main navigation\">");
        out.println("<a href=\"" + context + "/dashboard\">Dashboard</a>");
        out.println("<a href=\"" + context + "/profile\">Profile</a>");
        out.println("<form action=\"" + context + "/logout\" method=\"post\">");
        out.println("<button type=\"submit\">Logout</button>");
        out.println("</form>");
        out.println("</nav>");
    }

    private static String value(HttpSession session, String name) {
        Object value = session.getAttribute(name);
        return value == null ? "" : value.toString();
    }

    private static String selected(String actual, String expected) {
        return expected.equals(actual) ? " selected" : "";
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static String css() {
        return """
                * { box-sizing: border-box; }
                body {
                    min-height: 100vh;
                    margin: 0;
                    color: #1b2430;
                    background: #f6f8fb;
                    font-family: Arial, Helvetica, sans-serif;
                }
                a { color: inherit; }
                button, input, select { font: inherit; }
                .login-page {
                    display: grid;
                    place-items: center;
                    padding: 24px;
                    background: #f6f8fb;
                }
                .auth-shell, .page-shell {
                    width: min(100%, 980px);
                    margin: 0 auto;
                }
                .auth-panel, .info-card {
                    border: 1px solid #d8e1ec;
                    border-radius: 8px;
                    background: #ffffff;
                    box-shadow: 0 18px 45px rgba(29, 41, 57, 0.12);
                }
                .auth-panel {
                    width: min(100%, 460px);
                    padding: 34px;
                }
                .eyebrow {
                    margin: 0 0 10px;
                    color: #0f766e;
                    font-size: 0.78rem;
                    font-weight: 800;
                    letter-spacing: 0;
                    text-transform: uppercase;
                }
                h1, h2, p { margin-top: 0; }
                h1 {
                    margin-bottom: 12px;
                    font-size: clamp(2rem, 8vw, 3.4rem);
                    line-height: 1;
                }
                h2 {
                    margin-bottom: 18px;
                    font-size: 1.2rem;
                }
                .lead {
                    margin-bottom: 26px;
                    color: #526173;
                    line-height: 1.6;
                }
                .error {
                    padding: 12px 14px;
                    border: 1px solid #fecaca;
                    border-radius: 8px;
                    color: #991b1b;
                    background: #fff1f2;
                }
                .stack-form {
                    display: grid;
                    gap: 10px;
                }
                .stack-form input, .inline-form select {
                    width: 100%;
                    border: 1px solid #cbd5e1;
                    border-radius: 8px;
                    padding: 12px 14px;
                    background: #ffffff;
                }
                .stack-form button, .inline-form button, .top-nav button {
                    border: 0;
                    border-radius: 8px;
                    padding: 12px 16px;
                    color: #ffffff;
                    background: #1d4ed8;
                    cursor: pointer;
                }
                .stack-form button { margin-top: 12px; }
                .top-nav {
                    display: flex;
                    align-items: center;
                    gap: 16px;
                    padding: 16px 24px;
                    color: #ffffff;
                    background: #111827;
                }
                .top-nav a {
                    font-weight: 700;
                    text-decoration: none;
                }
                .top-nav form { margin: 0 0 0 auto; }
                .top-nav button { background: #dc2626; }
                .page-shell { padding: 42px 24px; }
                .page-header { margin-bottom: 28px; }
                .info-grid {
                    display: grid;
                    grid-template-columns: repeat(2, minmax(0, 1fr));
                    gap: 20px;
                }
                .info-grid.single { grid-template-columns: 1fr; }
                .info-card { padding: 24px; }
                .info-card p {
                    color: #475569;
                    line-height: 1.5;
                }
                .inline-form {
                    display: grid;
                    grid-template-columns: 1fr auto;
                    gap: 10px;
                    align-items: end;
                }
                .inline-form label {
                    grid-column: 1 / -1;
                    font-weight: 700;
                }
                .theme-dark {
                    color: #e5edf7;
                    background: #0f172a;
                }
                .theme-dark .info-card {
                    border-color: #334155;
                    background: #162033;
                }
                .theme-dark .lead, .theme-dark .info-card p { color: #cbd5e1; }
                @media (max-width: 720px) {
                    .top-nav { flex-wrap: wrap; }
                    .top-nav form {
                        width: 100%;
                        margin-left: 0;
                    }
                    .top-nav button { width: 100%; }
                    .info-grid { grid-template-columns: 1fr; }
                }
                """;
    }
}
