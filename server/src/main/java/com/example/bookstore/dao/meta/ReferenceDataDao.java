package com.example.bookstore.dao.meta;

import com.example.bookstore.support.PageHelper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
public class ReferenceDataDao {

    private final JdbcTemplate jdbcTemplate;

    public ReferenceDataDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long countPublishers(String keyword) {
        return countLike("publisher", "publisher_id", "name", keyword);
    }

    public List<Map<String, Object>> listPublishers(String keyword, int page, int size) {
        return listLike("publisher", "publisher_id AS publisherId", "name", keyword, page, size);
    }

    public long insertPublisher(String name, String contactName, String phone, String email, String address) {
        return insertEntity(
                "INSERT INTO publisher (name, contact_name, phone, email, address) VALUES (?,?,?,?,?)",
                name,
                contactName,
                phone,
                email,
                address);
    }

    public void updatePublisher(
            long id, String name, String contactName, String phone, String email, String address) {
        jdbcTemplate.update(
                "UPDATE publisher SET name=?, contact_name=?, phone=?, email=?, address=? WHERE publisher_id=?",
                name,
                contactName,
                phone,
                email,
                address,
                id);
    }

    public void deletePublisher(long id) {
        jdbcTemplate.update("DELETE FROM publisher WHERE publisher_id = ?", id);
    }

    public long countAuthors(String keyword) {
        return countLike("author", "author_id", "name", keyword);
    }

    public List<Map<String, Object>> listAuthors(String keyword, int page, int size) {
        return listLike("author", "author_id AS authorId", "name", keyword, page, size, "bio");
    }

    public long insertAuthor(String name, String bio) {
        return insertEntity("INSERT INTO author (name, bio) VALUES (?,?)", name, bio);
    }

    public void updateAuthor(long id, String name, String bio) {
        jdbcTemplate.update("UPDATE author SET name=?, bio=? WHERE author_id=?", name, bio, id);
    }

    public void deleteAuthor(long id) {
        jdbcTemplate.update("DELETE FROM author WHERE author_id = ?", id);
    }

    public List<Map<String, Object>> listKeywords(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return jdbcTemplate.queryForList(
                    "SELECT keyword_id AS keywordId, word FROM keyword ORDER BY word LIMIT 100");
        }
        return jdbcTemplate.queryForList(
                "SELECT keyword_id AS keywordId, word FROM keyword WHERE word LIKE ? ORDER BY word LIMIT 50",
                "%" + keyword.trim() + "%");
    }

    public long insertKeyword(String word) {
        return insertEntity("INSERT INTO keyword (word) VALUES (?)", word);
    }

    public void deleteKeyword(long id) {
        jdbcTemplate.update("DELETE FROM keyword WHERE keyword_id = ?", id);
    }

    public long countSeries(String keyword) {
        return countLike("series", "series_id", "series_name", keyword);
    }

    public List<Map<String, Object>> listSeries(String keyword, int page, int size) {
        return listLike("series", "series_id AS seriesId", "series_name AS seriesName", keyword, page, size, "description");
    }

    public long insertSeries(String seriesName, String description) {
        return insertEntity("INSERT INTO series (series_name, description) VALUES (?,?)", seriesName, description);
    }

    public void updateSeries(long id, String seriesName, String description) {
        jdbcTemplate.update(
                "UPDATE series SET series_name=?, description=? WHERE series_id=?", seriesName, description, id);
    }

    public void deleteSeries(long id) {
        jdbcTemplate.update("DELETE FROM series WHERE series_id = ?", id);
    }

    private long countLike(String table, String idCol, String nameCol, String keyword) {
        String sql = "SELECT COUNT(*) FROM " + table;
        if (keyword != null && !keyword.isBlank()) {
            Long c = jdbcTemplate.queryForObject(sql + " WHERE " + nameCol + " LIKE ?", Long.class, "%" + keyword + "%");
            return c == null ? 0 : c;
        }
        Long c = jdbcTemplate.queryForObject(sql, Long.class);
        return c == null ? 0 : c;
    }

    private List<Map<String, Object>> listLike(
            String table, String selectCols, String nameCol, String keyword, int page, int size, String... extra) {
        String cols = selectCols;
        if (extra.length > 0) {
            cols = selectCols + ", " + extra[0];
        }
        StringBuilder sql = new StringBuilder("SELECT ").append(cols).append(" FROM ").append(table);
        List<Object> args = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" WHERE ").append(nameCol).append(" LIKE ?");
            args.add("%" + keyword.trim() + "%");
        }
        sql.append(" ORDER BY 1 LIMIT ? OFFSET ?");
        args.add(size);
        args.add(PageHelper.offset(page, size));
        return jdbcTemplate.queryForList(sql.toString(), args.toArray());
    }

    private long insertEntity(String sql, Object... params) {
        var kh = new GeneratedKeyHolder();
        jdbcTemplate.update(
                con -> {
                    PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                    for (int i = 0; i < params.length; i++) {
                        ps.setObject(i + 1, params[i]);
                    }
                    return ps;
                },
                kh);
        return kh.getKey().longValue();
    }
}