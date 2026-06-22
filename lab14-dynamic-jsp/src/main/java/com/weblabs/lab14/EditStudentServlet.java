package com.weblabs.lab14;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "EditStudentServlet", urlPatterns = "/students/edit")
public class EditStudentServlet extends HttpServlet {
    private final StudentDao studentDao = new StudentDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = parseId(request);
        Student student = studentDao.findById(id).orElse(null);
        if (student == null) {
            response.sendRedirect(request.getContextPath() + "/students?message=Student+not+found");
            return;
        }

        request.setAttribute("mode", "edit");
        request.setAttribute("student", student);
        request.getRequestDispatcher("/WEB-INF/jsp/student-form.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = parseId(request);
        Student student = AddStudentServlet.readStudent(request, id);
        if (AddStudentServlet.isInvalid(student)) {
            request.setAttribute("mode", "edit");
            request.setAttribute("error", "Please enter name, email, and course.");
            request.setAttribute("student", student);
            request.getRequestDispatcher("/WEB-INF/jsp/student-form.jsp").forward(request, response);
            return;
        }

        studentDao.update(student);
        response.sendRedirect(request.getContextPath() + "/students?message=Student+updated");
    }

    private int parseId(HttpServletRequest request) {
        try {
            return Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException exception) {
            return 0;
        }
    }
}
