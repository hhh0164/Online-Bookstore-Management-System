package com.example.bookstore.service.supply;

import com.example.bookstore.common.PageData;
import com.example.bookstore.dao.supply.BookDao;
import com.example.bookstore.exception.BusinessException;
import com.example.bookstore.support.PageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class BookService {

    private final BookDao bookDao;

    public BookService(BookDao bookDao) {
        this.bookDao = bookDao;
    }

    public PageData<Map<String, Object>> list(
            String keyword, Long publisherId, Long authorId, String status, Integer page, Integer size) {
        int p = PageHelper.clampPage(page);
        int s = PageHelper.clampSize(size);
        long total = bookDao.countBooks(keyword, publisherId, authorId, status);
        var items = bookDao.listBooks(keyword, publisherId, authorId, status, p, s);
        return new PageData<>(items, total, p, s);
    }

    public Map<String, Object> get(long id) {
        return bookDao.findDetail(id)
                .orElseThrow(() -> new BusinessException("NOT_FOUND", "图书不存在"));
    }

    @Transactional
    public long create(BookRequest req) {
        validate(req, null);
        return bookDao.insertBook(toWrite(req));
    }

    @Transactional
    public void update(long id, BookRequest req) {
        bookDao.findDetail(id)
                .orElseThrow(() -> new BusinessException("NOT_FOUND", "图书不存在"));
        validate(req, id);
        bookDao.updateBook(id, toWrite(req));
    }

    @Transactional
    public void softDelete(long id) {
        bookDao.softDelete(id);
    }

    private void validate(BookRequest req, Long excludeId) {
        if (req.title() == null || req.title().isBlank()) {
            throw new BusinessException("VALIDATION_ERROR", "书名不能为空");
        }
        if (req.price() == null || req.price().signum() < 0) {
            throw new BusinessException("VALIDATION_ERROR", "价格不能小于 0");
        }
        if (bookDao.existsIsbn(req.isbn(), excludeId)) {
            throw new BusinessException("CONFLICT", "ISBN 已存在");
        }
        if (req.authors() != null && req.authors().size() > 4) {
            throw new BusinessException("BAD_REQUEST", "作者最多 4 人");
        }
        if (req.keywords() != null && req.keywords().size() > 10) {
            throw new BusinessException("BAD_REQUEST", "关键字最多 10 个");
        }
    }

    private BookDao.BookWrite toWrite(BookRequest req) {
        List<BookDao.AuthorLink> authors = new ArrayList<>();
        if (req.authors() != null) {
            for (var a : req.authors()) {
                authors.add(new BookDao.AuthorLink(a.authorId(), a.authorOrder()));
            }
        }
        List<Long> keywords = req.keywords() == null ? List.of() : req.keywords();
        String status = req.status() == null ? "ON_SALE" : req.status();
        return new BookDao.BookWrite(
                req.isbn(),
                req.title(),
                req.publisherId(),
                req.seriesId(),
                req.price(),
                req.publishDate(),
                req.catalog(),
                req.coverUrl(),
                req.description(),
                status,
                authors,
                keywords);
    }

    public record AuthorOrder(long authorId, int authorOrder) {
    }

    public record BookRequest(
            String isbn,
            String title,
            long publisherId,
            Long seriesId,
            java.math.BigDecimal price,
            java.time.LocalDate publishDate,
            String catalog,
            String coverUrl,
            String description,
            String status,
            List<AuthorOrder> authors,
            List<Long> keywords) {
    }
}