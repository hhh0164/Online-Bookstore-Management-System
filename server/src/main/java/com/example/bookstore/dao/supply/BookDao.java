package com.example.bookstore.dao.supply;

import com.example.bookstore.support.PageHelper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class BookDao {

    private final JdbcTemplate jdbcTemplate;

    public BookDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long countBooks(String keyword, Long publisherId, Long authorId, String status) {
        var q = baseBookFilter(keyword, publisherId, authorId, status);
        Long c = jdbcTemplate.queryForObject(
                "SELECT COUNT(DISTINCT b.book_id) FROM book b "
                        + "LEFT JOIN book_author ba ON ba.book_id = b.book_id "
                        + "LEFT JOIN author a ON a.author_id = ba.author_id "
                        + "LEFT JOIN book_keyword bk ON bk.book_id = b.book_id "
                        + "LEFT JOIN keyword k ON k.keyword_id = bk.keyword_id "
                        + "WHERE 1=1 " + q.sql(),
                Long.class,
                q.args().toArray());
        return c == null ? 0 : c;
    }

    public List<Map<String, Object>> listBooks(
            String keyword, Long publisherId, Long authorId, String status, int page, int size) {
        var q = baseBookFilter(keyword, publisherId, authorId, status);
        String sql =
                "SELECT b.book_id AS bookId, b.isbn, b.title, b.publisher_id AS publisherId, p.name AS publisherName, "
                        + "b.price, b.status, IFNULL(i.stock_qty, 0) AS stockQty, "
                        + "(SELECT GROUP_CONCAT(a2.name ORDER BY ba2.author_order SEPARATOR ', ') "
                        + " FROM book_author ba2 JOIN author a2 ON a2.author_id = ba2.author_id WHERE ba2.book_id = b.book_id) AS authors, "
                        + "(SELECT GROUP_CONCAT(k2.word ORDER BY k2.word SEPARATOR ', ') "
                        + " FROM book_keyword bk2 JOIN keyword k2 ON k2.keyword_id = bk2.keyword_id WHERE bk2.book_id = b.book_id) AS keywords "
                        + "FROM book b JOIN publisher p ON p.publisher_id = b.publisher_id "
                        + "LEFT JOIN inventory i ON i.book_id = b.book_id "
                        + "LEFT JOIN book_author ba ON ba.book_id = b.book_id "
                        + "LEFT JOIN author a ON a.author_id = ba.author_id "
                        + "LEFT JOIN book_keyword bk ON bk.book_id = b.book_id "
                        + "LEFT JOIN keyword k ON k.keyword_id = bk.keyword_id "
                        + "WHERE 1=1 " + q.sql()
                        + " GROUP BY b.book_id ORDER BY b.book_id LIMIT ? OFFSET ?";
        List<Object> args = new ArrayList<>(q.args());
        args.add(size);
        args.add(PageHelper.offset(page, size));
        return jdbcTemplate.queryForList(sql, args.toArray());
    }

    public Optional<Map<String, Object>> findDetail(long bookId) {
        List<Map<String, Object>> head = jdbcTemplate.queryForList(
                "SELECT b.book_id AS bookId, b.isbn, b.title, b.publisher_id AS publisherId, p.name AS publisherName, "
                        + "b.series_id AS seriesId, s.series_name AS seriesName, b.price, b.publish_date AS publishDate, "
                        + "b.catalog, b.cover_url AS coverUrl, b.description, b.status, "
                        + "IFNULL(i.stock_qty, 0) AS stockQty, IFNULL(i.safety_stock, 5) AS safetyStock "
                        + "FROM book b JOIN publisher p ON p.publisher_id = b.publisher_id "
                        + "LEFT JOIN series s ON s.series_id = b.series_id "
                        + "LEFT JOIN inventory i ON i.book_id = b.book_id WHERE b.book_id = ?",
                bookId);
        if (head.isEmpty()) {
            return Optional.empty();
        }
        Map<String, Object> data = new LinkedHashMap<>(head.getFirst());
        data.put("authors", jdbcTemplate.query(
                "SELECT a.author_id AS authorId, a.name, ba.author_order AS authorOrder "
                        + "FROM book_author ba JOIN author a ON a.author_id = ba.author_id "
                        + "WHERE ba.book_id = ? ORDER BY ba.author_order",
                (rs, i) -> Map.of(
                        "authorId", rs.getLong("authorId"),
                        "name", rs.getString("name"),
                        "authorOrder", rs.getInt("authorOrder")),
                bookId));
        data.put("keywords", jdbcTemplate.query(
                "SELECT k.keyword_id AS keywordId, k.word FROM book_keyword bk "
                        + "JOIN keyword k ON k.keyword_id = bk.keyword_id WHERE bk.book_id = ? ORDER BY k.word",
                (rs, i) -> Map.of("keywordId", rs.getLong("keywordId"), "word", rs.getString("word")),
                bookId));
        data.put("suppliers", jdbcTemplate.query(
                "SELECT sup.supplier_id AS supplierId, sup.name AS supplierName, sb.supply_price AS supplyPrice, "
                        + "sb.lead_time_days AS leadTimeDays, sb.min_order_qty AS minOrderQty, sb.available "
                        + "FROM supplier_book sb JOIN supplier sup ON sup.supplier_id = sb.supplier_id "
                        + "WHERE sb.book_id = ?",
                (rs, i) -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("supplierId", rs.getLong("supplierId"));
                    m.put("supplierName", rs.getString("supplierName"));
                    m.put("supplyPrice", rs.getBigDecimal("supplyPrice"));
                    m.put("leadTimeDays", rs.getInt("leadTimeDays"));
                    m.put("minOrderQty", rs.getInt("minOrderQty"));
                    m.put("available", rs.getBoolean("available"));
                    return m;
                },
                bookId));
        return Optional.of(data);
    }

    public long insertBook(BookWrite w) {
        var kh = new GeneratedKeyHolder();
        jdbcTemplate.update(
                con -> {
                    PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO book (isbn, title, publisher_id, series_id, price, publish_date, catalog, "
                                    + "cover_url, description, status) VALUES (?,?,?,?,?,?,?,?,?,?)",
                            Statement.RETURN_GENERATED_KEYS);
                    ps.setString(1, w.isbn());
                    ps.setString(2, w.title());
                    ps.setLong(3, w.publisherId());
                    if (w.seriesId() == null) {
                        ps.setNull(4, java.sql.Types.BIGINT);
                    } else {
                        ps.setLong(4, w.seriesId());
                    }
                    ps.setBigDecimal(5, w.price());
                    if (w.publishDate() == null) {
                        ps.setNull(6, java.sql.Types.DATE);
                    } else {
                        ps.setDate(6, java.sql.Date.valueOf(w.publishDate()));
                    }
                    ps.setString(7, w.catalog());
                    ps.setString(8, w.coverUrl());
                    ps.setString(9, w.description());
                    ps.setString(10, w.status());
                    return ps;
                },
                kh);
        long id = kh.getKey().longValue();
        replaceAuthors(id, w.authors());
        replaceKeywords(id, w.keywordIds());
        jdbcTemplate.update(
                "INSERT INTO inventory (book_id, stock_qty, safety_stock) VALUES (?, 0, 5) "
                        + "ON DUPLICATE KEY UPDATE book_id = book_id",
                id);
        return id;
    }

    public void updateBook(long bookId, BookWrite w) {
        int n = jdbcTemplate.update(
                "UPDATE book SET isbn=?, title=?, publisher_id=?, series_id=?, price=?, publish_date=?, "
                        + "catalog=?, cover_url=?, description=?, status=? WHERE book_id=?",
                w.isbn(),
                w.title(),
                w.publisherId(),
                w.seriesId(),
                w.price(),
                w.publishDate(),
                w.catalog(),
                w.coverUrl(),
                w.description(),
                w.status(),
                bookId);
        if (n == 0) {
            throw new IllegalArgumentException("book not found");
        }
        replaceAuthors(bookId, w.authors());
        replaceKeywords(bookId, w.keywordIds());
    }

    public void softDelete(long bookId) {
        jdbcTemplate.update("UPDATE book SET status = 'OFF_SALE' WHERE book_id = ?", bookId);
    }

    public boolean existsIsbn(String isbn, Long excludeBookId) {
        if (excludeBookId == null) {
            Integer c = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM book WHERE isbn = ?", Integer.class, isbn);
            return c != null && c > 0;
        }
        Integer c = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM book WHERE isbn = ? AND book_id <> ?", Integer.class, isbn, excludeBookId);
        return c != null && c > 0;
    }

    private void replaceAuthors(long bookId, List<AuthorLink> authors) {
        jdbcTemplate.update("DELETE FROM book_author WHERE book_id = ?", bookId);
        for (AuthorLink a : authors) {
            jdbcTemplate.update(
                    "INSERT INTO book_author (book_id, author_id, author_order) VALUES (?,?,?)",
                    bookId,
                    a.authorId(),
                    a.authorOrder());
        }
    }

    private void replaceKeywords(long bookId, List<Long> keywordIds) {
        jdbcTemplate.update("DELETE FROM book_keyword WHERE book_id = ?", bookId);
        for (Long kid : keywordIds) {
            jdbcTemplate.update("INSERT INTO book_keyword (book_id, keyword_id) VALUES (?,?)", bookId, kid);
        }
    }

    private QueryParts baseBookFilter(String keyword, Long publisherId, Long authorId, String status) {
        StringBuilder sql = new StringBuilder();
        List<Object> args = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append(
                    " AND (b.title LIKE ? OR b.isbn LIKE ? OR a.name LIKE ? OR k.word LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            args.add(like);
            args.add(like);
            args.add(like);
            args.add(like);
        }
        if (publisherId != null) {
            sql.append(" AND b.publisher_id = ?");
            args.add(publisherId);
        }
        if (authorId != null) {
            sql.append(" AND ba.author_id = ?");
            args.add(authorId);
        }
        if (status != null && !status.isBlank()) {
            sql.append(" AND b.status = ?");
            args.add(status);
        }
        return new QueryParts(sql.toString(), args);
    }

    private record QueryParts(String sql, List<Object> args) {
    }

    public record AuthorLink(long authorId, int authorOrder) {
    }

    public record BookWrite(
            String isbn,
            String title,
            long publisherId,
            Long seriesId,
            BigDecimal price,
            LocalDate publishDate,
            String catalog,
            String coverUrl,
            String description,
            String status,
            List<AuthorLink> authors,
            List<Long> keywordIds) {
    }
}