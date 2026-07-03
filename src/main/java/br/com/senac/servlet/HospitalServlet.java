package br.com.senac.servlet;

import br.com.senac.dao.HospitalDAO;
import br.com.senac.model.Hospital;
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

@WebServlet("/hospitais/")
public class HospitalServlet extends HttpServlet {

    private final HospitalDAO dao = new HospitalDAO();
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private String lerBody(HttpServletRequest request) throws IOException {

        StringBuilder sb = new StringBuilder();

        BufferedReader reader = request.getReader();

        String line;

        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }

        return sb.toString();

    }

    private Integer getId(HttpServletRequest request) {

        String path = request.getPathInfo();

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

            Integer id = getId(req);

            if (id == null) {

                List<Hospital> lista = dao.listarTodos();

                resp.getWriter().print(gson.toJson(lista));

            } else {

                Hospital h = dao.buscarPorId(id);

                if (h == null) {

                    resp.setStatus(404);
                    resp.getWriter().print("{\"erro\":\"Hospital não encontrado\"}");
                    return;

                }

                resp.getWriter().print(gson.toJson(h));

            }

        } catch (SQLException e) {

            resp.setStatus(500);
            resp.getWriter().print("{\"erro\":\"" + e.getMessage() + "\"}");

        }

    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        resp.setContentType("application/json;charset=UTF-8");

        try {

            String json = lerBody(req);

            Hospital h = gson.fromJson(json, Hospital.class);

            h = dao.inserir(h);

            resp.setStatus(201);

            resp.getWriter().print(gson.toJson(h));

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

            Hospital h = gson.fromJson(json, Hospital.class);

            h.setId(id);

            boolean ok = dao.atualizar(h);

            if (!ok) {
                resp.setStatus(404);
                resp.getWriter().print("{\"erro\":\"Hospital não encontrado\"}");
                return;
            }

            resp.getWriter().print(gson.toJson(h));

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
                resp.getWriter().print("{\"erro\":\"Hospital não encontrado\"}");
                return;
            }

            resp.setStatus(204);

        } catch (SQLException e) {

            resp.setStatus(500);
            resp.getWriter().print("{\"erro\":\"" + e.getMessage() + "\"}");

        }

    }

}