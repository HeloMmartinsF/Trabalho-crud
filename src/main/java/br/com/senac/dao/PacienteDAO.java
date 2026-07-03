package br.com.senac.dao;

import br.com.senac.model.Paciente;
import br.com.senac.util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PacienteDAO {

    public List<Paciente> listarTodos() throws SQLException {

        List<Paciente> pacientes = new ArrayList<>();

        String sql = """
                SELECT *
                FROM paciente
                ORDER BY nome
                """;

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                pacientes.add(new Paciente(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getInt("idade"),
                        rs.getString("cpf"),
                        rs.getString("diagnostico"),
                        rs.getInt("hospital_id")
                ));

            }

        }

        return pacientes;

    }

    public List<Paciente> listarPorHospital(Integer hospitalId) throws SQLException {

        List<Paciente> pacientes = new ArrayList<>();

        String sql = """
                SELECT *
                FROM paciente
                WHERE hospital_id = ?
                ORDER BY nome
                """;

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, hospitalId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    pacientes.add(new Paciente(
                            rs.getInt("id"),
                            rs.getString("nome"),
                            rs.getInt("idade"),
                            rs.getString("cpf"),
                            rs.getString("diagnostico"),
                            rs.getInt("hospital_id")
                    ));

                }

            }

        }

        return pacientes;

    }

    public Paciente buscarPorId(Integer id) throws SQLException {

        String sql = """
                SELECT *
                FROM paciente
                WHERE id = ?
                """;

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Paciente(
                            rs.getInt("id"),
                            rs.getString("nome"),
                            rs.getInt("idade"),
                            rs.getString("cpf"),
                            rs.getString("diagnostico"),
                            rs.getInt("hospital_id")
                    );

                }

            }

        }

        return null;

    }

    public Paciente inserir(Paciente paciente) throws SQLException {

        String sql = """
                INSERT INTO paciente
                (nome,idade,cpf,diagnostico,hospital_id)
                VALUES (?,?,?,?,?)
                """;

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql,
                     Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, paciente.getNome());
            ps.setInt(2, paciente.getIdade());
            ps.setString(3, paciente.getCpf());
            ps.setString(4, paciente.getDiagnostico());
            ps.setInt(5, paciente.getHospitalId());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {

                    paciente.setId(rs.getInt(1));

                }

            }

        }

        return paciente;

    }

    public boolean atualizar(Paciente paciente) throws SQLException {

        String sql = """
                UPDATE paciente
                SET nome=?,
                    idade=?,
                    cpf=?,
                    diagnostico=?,
                    hospital_id=?
                WHERE id=?
                """;

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, paciente.getNome());
            ps.setInt(2, paciente.getIdade());
            ps.setString(3, paciente.getCpf());
            ps.setString(4, paciente.getDiagnostico());
            ps.setInt(5, paciente.getHospitalId());
            ps.setInt(6, paciente.getId());

            return ps.executeUpdate() > 0;

        }

    }

    public boolean excluir(Integer id) throws SQLException {

        String sql = "DELETE FROM paciente WHERE id=?";

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        }

    }

}