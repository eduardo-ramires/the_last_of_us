package com.example.firstapp.dao;

import com.example.firstapp.db.Db;
import com.example.firstapp.model.Noticia;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NoticiaDAO {

    // SELECT com JOIN para trazer o nome da categoria e do autor
    private static final String SELECT =
            "SELECT n.id, n.titulo, n.resumo, n.texto, n.imagem_capa, n.categoria_id, c.nome AS categoria_nome, " +
            "n.autor_id, u.nome AS autor_nome, n.data_publicacao, n.situacao, n.destaque " +
            "FROM noticia n " +
            "JOIN categoria c ON c.id = n.categoria_id " +
            "JOIN usuario u ON u.id = n.autor_id ";

    public void inserir(Noticia n) throws SQLException {
        final String sql = "INSERT INTO noticia (titulo, resumo, texto, imagem_capa, categoria_id, autor_id, data_publicacao, situacao, destaque) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, n.getTitulo());
            ps.setString(2, n.getResumo());
            ps.setString(3, n.getTexto());
            ps.setString(4, n.getImagemCapa());
            ps.setInt(5, n.getCategoriaId());
            ps.setInt(6, n.getAutorId());
            ps.setDate(7, n.getDataPublicacao() == null ? null : Date.valueOf(n.getDataPublicacao()));
            ps.setString(8, n.getSituacao());
            ps.setBoolean(9, n.isDestaque());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) n.setId(rs.getInt(1));
            }
        }
    }

    // O autor não muda ao editar (continua quem cadastrou)
    public void atualizar(Noticia n) throws SQLException {
        if (n.getId() == null) throw new SQLException("ID nulo para atualizar.");
        final String sql = "UPDATE noticia SET titulo=?, resumo=?, texto=?, imagem_capa=?, categoria_id=?, " +
                "data_publicacao=?, situacao=?, destaque=? WHERE id=?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, n.getTitulo());
            ps.setString(2, n.getResumo());
            ps.setString(3, n.getTexto());
            ps.setString(4, n.getImagemCapa());
            ps.setInt(5, n.getCategoriaId());
            ps.setDate(6, n.getDataPublicacao() == null ? null : Date.valueOf(n.getDataPublicacao()));
            ps.setString(7, n.getSituacao());
            ps.setBoolean(8, n.isDestaque());
            ps.setInt(9, n.getId());
            ps.executeUpdate();
        }
    }

    public void excluir(int id) throws SQLException {
        final String sql = "DELETE FROM noticia WHERE id=?";
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Todas as notícias (tela de cadastro)
    public List<Noticia> listar() throws SQLException {
        final String sql = SELECT + "ORDER BY n.id DESC";
        List<Noticia> lista = new ArrayList<>();
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(map(rs));
        }
        return lista;
    }

    // Feed: só PUBLICADAS, destaques no topo, depois da mais recente para a mais antiga.
    // categoriaId null = todas; palavra vazia = sem busca
    public List<Noticia> listarFeed(Integer categoriaId, String palavra) throws SQLException {
        String sql = SELECT + "WHERE n.situacao = 'PUBLICADA' ";
        if (categoriaId != null) sql += "AND n.categoria_id = ? ";
        if (!palavra.isEmpty()) sql += "AND (n.titulo LIKE ? OR n.resumo LIKE ? OR n.texto LIKE ?) ";
        sql += "ORDER BY n.destaque DESC, n.data_publicacao DESC, n.id DESC";

        List<Noticia> lista = new ArrayList<>();
        try (Connection conn = Db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int i = 1;
            if (categoriaId != null) ps.setInt(i++, categoriaId);
            if (!palavra.isEmpty()) {
                String like = "%" + palavra + "%";
                ps.setString(i++, like);
                ps.setString(i++, like);
                ps.setString(i++, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(map(rs));
            }
        }
        return lista;
    }

    private Noticia map(ResultSet rs) throws SQLException {
        Noticia n = new Noticia();
        n.setId(rs.getInt("id"));
        n.setTitulo(rs.getString("titulo"));
        n.setResumo(rs.getString("resumo"));
        n.setTexto(rs.getString("texto"));
        n.setImagemCapa(rs.getString("imagem_capa"));
        n.setCategoriaId(rs.getInt("categoria_id"));
        n.setCategoriaNome(rs.getString("categoria_nome"));
        n.setAutorId(rs.getInt("autor_id"));
        n.setAutorNome(rs.getString("autor_nome"));
        Date data = rs.getDate("data_publicacao");
        n.setDataPublicacao(data == null ? null : data.toLocalDate());
        n.setSituacao(rs.getString("situacao"));
        n.setDestaque(rs.getBoolean("destaque"));
        return n;
    }
}
