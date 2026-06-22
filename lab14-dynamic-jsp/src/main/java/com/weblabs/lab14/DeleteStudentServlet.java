package com.weblabs.lab14;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "DeleteStudentServlet", urlPatterns = "/students/delete")
public class DeleteStudentServlet extends HttpServlet {
    private final StudentDao studentDao = new StudentDao();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            studentDao.delete(Integer.parseInt(request.getParameter("id")));
            response.sendRedirect(request.getContextPath() + "/students?message=Student+deleted");
        } catch (NumberFormatException exception) {
            response.sendRedirect(request.getContextPath() + "/students?message=Invalid+student+id");
        }
    }
}
