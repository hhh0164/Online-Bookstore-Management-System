package com.example.bookstore.api;

import com.example.bookstore.dto.ApiResponse;
import com.example.bookstore.dao.meta.ReferenceDataDao;
import com.example.bookstore.support.PageHelper;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class ReferenceDataController {

    private final ReferenceDataDao referenceDataDao;

    public ReferenceDataController(ReferenceDataDao referenceDataDao) {
        this.referenceDataDao = referenceDataDao;
    }

    @GetMapping("/api/publishers")
    public ApiResponse<Map<String, Object>> publishers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return pageResult(
                referenceDataDao.countPublishers(keyword),
                referenceDataDao.listPublishers(keyword, PageHelper.clampPage(page), PageHelper.clampSize(size)),
                page,
                size);
    }

    @PostMapping("/api/publishers")
    public ApiResponse<Map<String, Long>> createPublisher(@RequestBody PublisherBody body) {
        long id = referenceDataDao.insertPublisher(
                body.name(), body.contactName(), body.phone(), body.email(), body.address());
        return ApiResponse.ok(Map.of("id", id));
    }

    @PutMapping("/api/publishers/{id}")
    public ApiResponse<Void> updatePublisher(@PathVariable long id, @RequestBody PublisherBody body) {
        referenceDataDao.updatePublisher(id, body.name(), body.contactName(), body.phone(), body.email(), body.address());
        return ApiResponse.ok(null);
    }

    @DeleteMapping("/api/publishers/{id}")
    public ApiResponse<Void> deletePublisher(@PathVariable long id) {
        referenceDataDao.deletePublisher(id);
        return ApiResponse.ok(null);
    }

    @GetMapping("/api/authors")
    public ApiResponse<Map<String, Object>> authors(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return pageResult(
                referenceDataDao.countAuthors(keyword),
                referenceDataDao.listAuthors(keyword, PageHelper.clampPage(page), PageHelper.clampSize(size)),
                page,
                size);
    }

    @PostMapping("/api/authors")
    public ApiResponse<Map<String, Long>> createAuthor(@RequestBody AuthorBody body) {
        return ApiResponse.ok(Map.of("id", referenceDataDao.insertAuthor(body.name(), body.bio())));
    }

    @PutMapping("/api/authors/{id}")
    public ApiResponse<Void> updateAuthor(@PathVariable long id, @RequestBody AuthorBody body) {
        referenceDataDao.updateAuthor(id, body.name(), body.bio());
        return ApiResponse.ok(null);
    }

    @DeleteMapping("/api/authors/{id}")
    public ApiResponse<Void> deleteAuthor(@PathVariable long id) {
        referenceDataDao.deleteAuthor(id);
        return ApiResponse.ok(null);
    }

    @GetMapping("/api/keywords")
    public ApiResponse<?> keywords(@RequestParam(required = false) String keyword) {
        return ApiResponse.ok(referenceDataDao.listKeywords(keyword));
    }

    @PostMapping("/api/keywords")
    public ApiResponse<Map<String, Long>> createKeyword(@RequestBody KeywordBody body) {
        return ApiResponse.ok(Map.of("id", referenceDataDao.insertKeyword(body.word())));
    }

    @DeleteMapping("/api/keywords/{id}")
    public ApiResponse<Void> deleteKeyword(@PathVariable long id) {
        referenceDataDao.deleteKeyword(id);
        return ApiResponse.ok(null);
    }

    @GetMapping("/api/series")
    public ApiResponse<Map<String, Object>> series(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return pageResult(
                referenceDataDao.countSeries(keyword),
                referenceDataDao.listSeries(keyword, PageHelper.clampPage(page), PageHelper.clampSize(size)),
                page,
                size);
    }

    @PostMapping("/api/series")
    public ApiResponse<Map<String, Long>> createSeries(@RequestBody SeriesBody body) {
        return ApiResponse.ok(Map.of("id", referenceDataDao.insertSeries(body.seriesName(), body.description())));
    }

    @PutMapping("/api/series/{id}")
    public ApiResponse<Void> updateSeries(@PathVariable long id, @RequestBody SeriesBody body) {
        referenceDataDao.updateSeries(id, body.seriesName(), body.description());
        return ApiResponse.ok(null);
    }

    @DeleteMapping("/api/series/{id}")
    public ApiResponse<Void> deleteSeries(@PathVariable long id) {
        referenceDataDao.deleteSeries(id);
        return ApiResponse.ok(null);
    }

    private ApiResponse<Map<String, Object>> pageResult(
            long total, java.util.List<Map<String, Object>> items, Integer page, Integer size) {
        return ApiResponse.ok(Map.of(
                "items",
                items,
                "total",
                total,
                "page",
                PageHelper.clampPage(page),
                "size",
                PageHelper.clampSize(size)));
    }

    public record PublisherBody(String name, String contactName, String phone, String email, String address) {
    }

    public record AuthorBody(String name, String bio) {
    }

    public record KeywordBody(String word) {
    }

    public record SeriesBody(String seriesName, String description) {
    }
}