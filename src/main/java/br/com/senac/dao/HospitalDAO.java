package br.com.senac.dao;

import br.com.senac.model.Hospital;
import br.com.senac.util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HospitalDAO {

    public List<Hospital> listarTodos() throws SQLException {

        List<Hospital> hospitais = new ArrayList<>();

        String sql = """
                SELECT id,nome,endereco,telefone
                FROM hospital
                ORDER BY nome
                """;

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Hospital hospital = new Hospital();

                hospital.setId(rs.getInt("id"));
                hospital.setNome(rs.getString("nome"));
                hospital.setEndereco(rs.getString("endereco"));
                hospital.setTelefone(rs.getString("telefone"));

                hospitais.add(hospital);

            }

        }

        return hospitais;

    }

    public Hospital buscarPorId(Integer id) throws SQLException {

        String sql = """
                SELECT *
                FROM hospital
                WHERE id = ?
                """;

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Hospital hospital = new Hospital();

                    hospital.setId(rs.getInt("id"));
                    hospital.setNome(rs.getString("nome"));
                    hospital.setEndereco(rs.getString("endereco"));
                    hospital.setTelefone(rs.getString("telefone"));

                    return hospital;

                }

            }

        }

        return null;

    }

    public Hospital inserir(Hospital hospital) throws SQLException {

        String sql = """
                INSERT INTO hospital
                (nome,endereco,telefone)
                VALUES (?,?,?)
                """;

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql,
                     Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, hospital.getNome());
            ps.setString(2, hospital.getEndereco());
            ps.setString(3, hospital.getTelefone());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {

                    hospital.setId(rs.getInt(1));

                }

            }

        }

        return hospital;

    }

    public boolean atualizar(Hospital hospital) throws SQLException {

        String sql = """
                UPDATE hospital
                SET nome=?,
                    endereco=?,
                    telefone=?
                WHERE id=?
                """;

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, hospital.getNome());
            ps.setString(2, hospital.getEndereco());
            ps.setString(3, hospital.getTelefone());
            ps.setInt(4, hospital.getId());

            return ps.executeUpdate() > 0;

        }

    }

    public boolean excluir(Integer id) throws SQLException {

        String sql = "DELETE FROM hospital WHERE id=?";

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        }

    }

}