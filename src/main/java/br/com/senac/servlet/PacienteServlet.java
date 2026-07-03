package br.com.senac.servlet;

import br.com.senac.dao.PacienteDAO;
import br.com.senac.model.Paciente;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/pacientes/")
public class PacienteServlet extends HttpServlet {

    private final PacienteDAO dao = new PacienteDAO();
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private String lerBody(HttpServletRequest req) throws IOException {

        StringBuilder sb = new StringBuilder();

        BufferedReader reader = req.getReader();

        String line;

        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }

        return sb.toString();

    }

    private Integer getId(HttpServletRequest req) {

        String path = req.getPathInfo();

        if (path == null || path.equals("/")) return null;

        try {
            return Integer.parseInt(path.substring(1));
        } catch (Exception e) {
            return null;
        }

    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        resp.setContentType("application/json;charset=UTF-8");

        try {

            String hospitalId = req.getParameter("hospitalId");

            // 🔥 FILTRO POR HOSPITAL (REQUISITO DO TRABALHO)
            if (hospitalId != null) {

                List<Paciente> lista =
                        dao.listarPorHospital(Integer.parseInt(hospitalId));

                resp.getWriter().print(gson.toJson(lista));

                return;

            }

            Integer id = getId(req);

            if (id == null) {

                List<Paciente> lista = dao.listarTodos();

                resp.getWriter().print(gson.toJson(lista));

            } else {

                Paciente p = dao.buscarPorId(id);

                if (p == null) {

                    resp.setStatus(404);
                    resp.getWriter().print("{\"erro\":\"Paciente não encontrado\"}");
                    return;

                }

                resp.getWriter().print(gson.toJson(p));

            }

        } catch (SQLException | NumberFormatException e) {

            resp.setStatus(500);
            resp.getWriter().print("{\"erro\":\"" + e.getMessage() + "\"}");

        }

    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        try {

            String json = lerBody(req);

            Paciente p = gson.fromJson(json, Paciente.class);

            p = dao.inserir(p);

            resp.setStatus(201);

            resp.getWriter().print(gson.toJson(p));

        } catch (SQLException e) {

            resp.setStatus(500);
            resp.getWriter().print("{\"erro\":\"" + e.getMessage() + "\"}");

        }

    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        try {

            Integer id = getId(req);

            if (id == null) {
                resp.setStatus(400);
                resp.getWriter().print("{\"erro\":\"ID inválido\"}");
                return;
            }

            String json = lerBody(req);

            Paciente p = gson.fromJson(json, Paciente.class);

            p.setId(id);

            boolean ok = dao.atualizar(p);

            if (!ok) {
                resp.setStatus(404);
                resp.getWriter().print("{\"erro\":\"Paciente não encontrado\"}");
                return;
            }

            resp.getWriter().print(gson.toJson(p));

        } catch (SQLException e) {

            resp.setStatus(500);
            resp.getWriter().print("{\"erro\":\"" + e.getMessage() + "\"}");

        }

    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        try {

            Integer id = getId(req);

            if (id == null) {
                resp.setStatus(400);
                resp.getWriter().print("{\"erro\":\"ID inválido\"}");
                return;
            }

            boolean ok = dao.excluir(id);

            if (!ok) {
                resp.setStatus(404);
                resp.getWriter().print("{\"erro\":\"Paciente não encontrado\"}");
                return;
            }

            resp.setStatus(204);

        } catch (SQLException e) {

            resp.setStatus(500);
            resp.getWriter().print("{\"erro\":\"" + e.getMessage() + "\"}");

        }

    }

}