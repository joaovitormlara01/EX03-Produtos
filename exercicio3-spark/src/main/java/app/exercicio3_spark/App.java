package app.exercicio3_spark;

import static spark.Spark.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class App {
    public static void main(String[] args) {
        port(4567);
        staticFiles.location("/public");

        get("/", (req, res) -> {
            res.redirect("/index.html");
            return null;
        });

        post("/inserir", (req, res) -> {
            String nome = req.queryParams("nome");
            String descricao = req.queryParams("descricao");
            String precoTexto = req.queryParams("preco");

            try {
                double preco = Double.parseDouble(precoTexto);

                Connection conn = Conexao.conectar();

                if (conn == null) {
                    return "Erro: não foi possível conectar ao banco.";
                }

                String sql = "INSERT INTO produto (nome, descricao, preco) VALUES (?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, nome);
                stmt.setString(2, descricao);
                stmt.setDouble(3, preco);

                stmt.executeUpdate();

                stmt.close();
                conn.close();

            } catch (Exception e) {
                e.printStackTrace();
                return "Erro ao cadastrar: " + e.getMessage();
            }

            res.redirect("/listar");
            return null;
        });

        get("/listar", (req, res) -> {
            String html = "";
            html += "<html>";
            html += "<head>";
            html += "<meta charset='UTF-8'>";
            html += "<title>Produtos</title>";
            html += "<style>";
            html += "body { font-family: Arial, sans-serif; margin: 30px; }";
            html += "table { border-collapse: collapse; width: 70%; }";
            html += "th, td { border: 1px solid #000; padding: 8px; text-align: left; }";
            html += "th { background-color: #f2f2f2; }";
            html += "a { text-decoration: none; color: blue; }";
            html += "</style>";
            html += "</head>";
            html += "<body>";

            html += "<h1>Lista de Produtos</h1>";
            html += "<a href='/index.html'>Novo produto</a><br><br>";
            html += "<table>";
            html += "<tr><th>ID</th><th>Nome</th><th>Descrição</th><th>Preço</th><th>Ação</th></tr>";

            try {
                Connection conn = Conexao.conectar();

                if (conn == null) {
                    return "Erro: não foi possível conectar ao banco.";
                }

                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM produto ORDER BY id");

                while (rs.next()) {
                    html += "<tr>";
                    html += "<td>" + rs.getInt("id") + "</td>";
                    html += "<td>" + rs.getString("nome") + "</td>";
                    html += "<td>" + rs.getString("descricao") + "</td>";
                    html += "<td>" + rs.getDouble("preco") + "</td>";
                    html += "<td><a href='/deletar?id=" + rs.getInt("id") + "' onclick=\"return confirm('Deseja excluir este produto?')\">Excluir</a></td>";
                    html += "</tr>";
                }

                rs.close();
                stmt.close();
                conn.close();

            } catch (Exception e) {
                e.printStackTrace();
                return "Erro ao listar: " + e.getMessage();
            }

            html += "</table>";
            html += "</body>";
            html += "</html>";

            return html;
        });

        get("/deletar", (req, res) -> {
            try {
                int id = Integer.parseInt(req.queryParams("id"));

                Connection conn = Conexao.conectar();

                if (conn == null) {
                    return "Erro: não foi possível conectar ao banco.";
                }

                PreparedStatement stmt = conn.prepareStatement("DELETE FROM produto WHERE id = ?");
                stmt.setInt(1, id);
                stmt.executeUpdate();

                stmt.close();
                conn.close();

            } catch (Exception e) {
                e.printStackTrace();
                return "Erro ao excluir: " + e.getMessage();
            }

            res.redirect("/listar");
            return null;
        });
    }
}