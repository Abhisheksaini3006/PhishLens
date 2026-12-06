package com.phishlens;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.UUID;
import static java.nio.charset.StandardCharsets.UTF_8;

@WebFilter({"/admin.jsp", "/dashboard.jsp"})
public class ReviewFilter extends HttpFilter {
    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        res.setHeader("Cache-Control", "no-store");
        res.setHeader("X-Frame-Options", "DENY");
        String password = System.getenv("ADMIN_PASSWORD");
        if (password == null || password.isBlank()) {
            res.sendError(503);
            return;
        }
        String expected = "Basic " + Base64.getEncoder()
                .encodeToString(("admin:" + password).getBytes(UTF_8));
        String header = req.getHeader("Authorization");
        if (header == null || !MessageDigest.isEqual(expected.getBytes(UTF_8), header.getBytes(UTF_8))) {
            res.setHeader("WWW-Authenticate", "Basic realm=\"PhishLens\", charset=\"UTF-8\"");
            res.sendError(401);
            return;
        }

        HttpSession session = req.getSession();
        String token = (String) session.getAttribute("csrf");
        if ("POST".equals(req.getMethod()) && "/admin.jsp".equals(req.getServletPath())) {
            if (token == null || !token.equals(req.getParameter("csrf"))) {
                res.sendError(403);
                return;
            }
            String status = switch (String.valueOf(req.getParameter("action"))) {
                case "approve" -> "APPROVED";
                case "reject" -> "REJECTED";
                default -> null;
            };
            try {
                int id = Integer.parseInt(req.getParameter("id"));
                if (status == null || id <= 0) {
                    res.sendError(400);
                    return;
                }
                if (!new PhishingDAO().updateReportStatus(id, status)) {
                    res.sendError(409);
                    return;
                }
            } catch (NumberFormatException ex) {
                res.sendError(400);
                return;
            } catch (Exception ex) {
                req.getServletContext().log("Review failed", ex);
                res.sendError(503);
                return;
            }
            res.sendRedirect(req.getContextPath() + "/admin.jsp");
            return;
        }
        if (!"GET".equals(req.getMethod())) {
            res.sendError(405);
            return;
        }
        if (token == null) {
            session.setAttribute("csrf", UUID.randomUUID().toString());
        }
        chain.doFilter(req, res);
    }
}
