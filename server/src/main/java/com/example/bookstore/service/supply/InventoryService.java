package com.example.bookstore.service.supply;

import com.example.bookstore.common.PageData;
import com.example.bookstore.dao.supply.InventoryDao;
import com.example.bookstore.exception.BusinessException;
import com.example.bookstore.support.PageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class InventoryService {

    private final InventoryDao inventoryDao;

    public InventoryService(InventoryDao inventoryDao) {
        this.inventoryDao = inventoryDao;
    }

    public PageData<Map<String, Object>> list(Boolean lowStock, Integer page, Integer size) {
        int p = PageHelper.clampPage(page);
        int s = PageHelper.clampSize(size);
        boolean low = Boolean.TRUE.equals(lowStock);
        long total = inventoryDao.count(low);
        return new PageData<>(inventoryDao.list(low, p, s), total, p, s);
    }

    public Map<String, Object> get(long bookId) {
        return inventoryDao.findByBookId(bookId)
                .orElseThrow(() -> new BusinessException("NOT_FOUND", "库存记录不存在"));
    }

    @Transactional
    @Transactional
    public void scanLowStockShortages() {
        inventoryDao.scanLowStockShortages();
    }

    @Transactional
    public Map<String, Object> adjust(long bookId, int changeQty) {
        if (changeQty == 0) {
            throw new BusinessException("BAD_REQUEST", "调整数量不能为 0");
        }
        return inventoryDao.adjust(bookId, changeQty);
    }
}