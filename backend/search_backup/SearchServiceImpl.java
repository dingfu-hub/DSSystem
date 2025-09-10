package com.globalfashion.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.globalfashion.dto.request.SearchRequest;
import com.globalfashion.dto.response.SearchResponse;
import com.globalfashion.entity.Brand;
import com.globalfashion.entity.Category;
import com.globalfashion.entity.Product;
import com.globalfashion.entity.SearchRecord;
import com.globalfashion.entity.SearchSuggestion;
import com.globalfashion.repository.ProductRepository;
import com.globalfashion.repository.SearchRecordRepository;
import com.globalfashion.repository.SearchSuggestionRepository;
import com.globalfashion.repository.CategoryRepository;
import com.globalfashion.repository.BrandRepository;
import com.globalfashion.service.SearchService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 搜索服务实现类
 * 提供商品搜索、建议和统计功能
 *
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SearchServiceImpl implements SearchService {

    private final SearchRecordRepository searchRecordRepository;
    private final SearchSuggestionRepository searchSuggestionRepository;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;

    @Override
    public SearchResponse search(SearchRequest searchRequest, String userAgent, String ipAddress) {
        long startTime = System.currentTimeMillis();
        
        try {
            // 构建搜索结果
            Map<String, Object> searchResult = search(
                searchRequest.getKeyword(),
                buildFiltersMap(searchRequest),
                searchRequest.getSortBy(),
                searchRequest.getPage(),
                searchRequest.getSize(),
                searchRequest.getUserId(),
                ipAddress
            );
            
            long searchTime = System.currentTimeMillis() - startTime;
            
            return SearchResponse.builder()
                .keyword(searchRequest.getKeyword())
                .products((List<Product>) searchResult.get("products"))
                .totalElements((Long) searchResult.getOrDefault("totalElements", 0L))
                .totalPages((Integer) searchResult.getOrDefault("totalPages", 0))
                .currentPage(searchRequest.getPage())
                .pageSize(searchRequest.getSize())
                .hasNext((Boolean) searchResult.getOrDefault("hasNext", false))
                .searchTime(searchTime)
                .suggestions((List<SearchSuggestion>) searchResult.getOrDefault("suggestions", new ArrayList<>()))
                .relatedBrands((List<Brand>) searchResult.getOrDefault("brands", new ArrayList<>()))
                .relatedCategories((List<Category>) searchResult.getOrDefault("categories", new ArrayList<>()))
                .fallback(false)
                .source("database")
                .build();
                
        } catch (Exception e) {
            log.error("搜索服务异常", e);
            return SearchResponse.builder()
                .keyword(searchRequest.getKeyword())
                .products(new ArrayList<>())
                .totalElements(0L)
                .totalPages(0)
                .currentPage(searchRequest.getPage())
                .pageSize(searchRequest.getSize())
                .hasNext(false)
                .searchTime(System.currentTimeMillis() - startTime)
                .suggestions(new ArrayList<>())
                .relatedBrands(new ArrayList<>())
                .relatedCategories(new ArrayList<>())
                .fallback(true)
                .source("error")
                .build();
        }
    }

    @Override
    public Map<String, Object> search(String keyword, Map<String, Object> filters, String sortBy,
                                    Integer page, Integer size, Long userId, String ipAddress) {
        try {
            // 记录搜索行为
            recordSearchAsync(keyword, filters, userId, ipAddress);
            
            // 执行搜索
            if (StringUtils.hasText(keyword)) {
                return performKeywordSearch(keyword, filters, sortBy, page, size);
            } else {
                return performBrowseSearch(filters, sortBy, page, size);
            }
            
        } catch (Exception e) {
            log.error("搜索异常: keyword={}, error={}", keyword, e.getMessage(), e);
            return createEmptySearchResult();
        }
    }

    @Override
    public Map<String, Object> performDatabaseSearch(String keyword, Map<String, Object> filters,
                                                   String sortBy, Integer page, Integer size,
                                                   Long userId, String ipAddress) {
        return search(keyword, filters, sortBy, page, size, userId, ipAddress);
    }

    @Override
    public List<SearchSuggestion> getSuggestions(String prefix, Integer limit) {
        try {
            if (!StringUtils.hasText(prefix) || prefix.length() < 2) {
                return new ArrayList<>();
            }
            
            Pageable pageable = PageRequest.of(0, limit != null ? limit : 10);
            return searchSuggestionRepository.findByKeywordStartingWithIgnoreCaseAndEnabledTrue(
                prefix, pageable);
                
        } catch (Exception e) {
            log.error("获取搜索建议异常: prefix={}", prefix, e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<SearchSuggestion> getTrendingSearches(Integer limit) {
        try {
            Pageable pageable = PageRequest.of(0, limit != null ? limit : 10);
            LocalDateTime since = LocalDateTime.now().minusDays(7);
            return searchSuggestionRepository.findTrendingSearches(since, pageable);
            
        } catch (Exception e) {
            log.error("获取热门搜索异常", e);
            return new ArrayList<>();
        }
    }

    @Override
    @Transactional
    public SearchRecord recordSearch(SearchRecord searchRecord) {
        try {
            SearchRecord saved = searchRecordRepository.save(searchRecord);
            // 异步更新搜索统计
            updateSearchStatistics(saved);
            return saved;
        } catch (Exception e) {
            log.error("记录搜索行为异常", e);
            throw e;
        }
    }

    @Override
    public void updateSearchStatistics(SearchRecord searchRecord) {
        try {
            if (StringUtils.hasText(searchRecord.getKeyword())) {
                searchSuggestionRepository.incrementSearchCount(searchRecord.getKeyword());
            }
        } catch (Exception e) {
            log.error("更新搜索统计异常", e);
        }
    }

    @Override
    @Transactional
    public SearchSuggestion createSuggestion(SearchSuggestion suggestion) {
        try {
            Optional<SearchSuggestion> existing = searchSuggestionRepository
                .findByKeywordIgnoreCase(suggestion.getKeyword());
                
            if (existing.isPresent()) {
                SearchSuggestion existingSuggestion = existing.get();
                existingSuggestion.setSearchCount(existingSuggestion.getSearchCount() + 1);
                existingSuggestion.setUpdatedAt(LocalDateTime.now());
                return searchSuggestionRepository.save(existingSuggestion);
            } else {
                suggestion.setSearchCount(1L);
                suggestion.setEnabled(true);
                suggestion.setCreatedAt(LocalDateTime.now());
                suggestion.setUpdatedAt(LocalDateTime.now());
                return searchSuggestionRepository.save(suggestion);
            }
        } catch (Exception e) {
            log.error("创建搜索建议异常", e);
            throw e;
        }
    }

    @Override
    public Page<SearchRecord> getSearchHistory(Long userId, Pageable pageable) {
        try {
            if (userId == null) {
                return new PageImpl<>(new ArrayList<>());
            }
            return searchRecordRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        } catch (Exception e) {
            log.error("获取搜索历史异常: userId={}", userId, e);
            return new PageImpl<>(new ArrayList<>());
        }
    }

    @Override
    @Transactional
    public boolean deleteSearchHistory(Long userId, Long recordId) {
        try {
            if (userId == null || recordId == null) {
                return false;
            }
            
            Optional<SearchRecord> record = searchRecordRepository.findById(recordId);
            if (record.isPresent() && Objects.equals(record.get().getUserId(), userId)) {
                searchRecordRepository.deleteById(recordId);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("删除搜索历史异常: userId={}, recordId={}", userId, recordId, e);
            return false;
        }
    }

    @Override
    @Transactional
    public int clearSearchHistory(Long userId) {
        try {
            if (userId == null) {
                return 0;
            }
            return searchRecordRepository.deleteByUserId(userId);
        } catch (Exception e) {
            log.error("清空搜索历史异常: userId={}", userId, e);
            return 0;
        }
    }

    // 私有辅助方法
    
    private Map<String, Object> buildFiltersMap(SearchRequest request) {
        Map<String, Object> filters = new HashMap<>();
        
        if (request.getCategoryId() != null) {
            filters.put("categoryId", request.getCategoryId());
        }
        if (request.getBrandId() != null) {
            filters.put("brandId", request.getBrandId());
        }
        if (request.getMinPrice() != null) {
            filters.put("minPrice", request.getMinPrice());
        }
        if (request.getMaxPrice() != null) {
            filters.put("maxPrice", request.getMaxPrice());
        }
        if (StringUtils.hasText(request.getTag())) {
            filters.put("tag", request.getTag());
        }
        
        return filters;
    }

    private Map<String, Object> performKeywordSearch(String keyword, Map<String, Object> filters,
                                                   String sortBy, Integer page, Integer size) {
        Map<String, Object> result = new HashMap<>();
        
        // 构建分页参数
        Pageable pageable = buildPageable(page, size, sortBy);
        
        // 搜索商品
        Page<Product> productPage = productRepository.searchByKeyword(keyword, pageable);
        
        // 搜索相关品牌
        List<Brand> brands = brandRepository.findByNameContainingIgnoreCaseOrderByProductCountDesc(
            keyword, PageRequest.of(0, 5));
            
        // 搜索相关分类
        List<Category> categories = categoryRepository.findByNameContainingIgnoreCaseOrderByProductCountDesc(
            keyword, PageRequest.of(0, 5));
            
        // 获取搜索建议
        List<SearchSuggestion> suggestions = getSuggestions(keyword, 5);
        
        // 构建结果
        result.put("products", productPage.getContent());
        result.put("totalElements", productPage.getTotalElements());
        result.put("totalPages", productPage.getTotalPages());
        result.put("currentPage", productPage.getNumber());
        result.put("hasNext", productPage.hasNext());
        result.put("brands", brands);
        result.put("categories", categories);
        result.put("suggestions", suggestions);
        result.put("statistics", buildSearchStatistics(keyword, productPage.getTotalElements()));
        
        return result;
    }

    private Map<String, Object> performBrowseSearch(Map<String, Object> filters, String sortBy,
                                                  Integer page, Integer size) {
        Map<String, Object> result = new HashMap<>();
        
        // 构建分页参数
        Pageable pageable = buildPageable(page, size, sortBy);
        
        // 获取已发布的商品
        Page<Product> productPage = productRepository.findByStatusAndDeletedAtIsNull(
            Product.ProductStatus.PUBLISHED, pageable);
        
        // 构建结果
        result.put("products", productPage.getContent());
        result.put("totalElements", productPage.getTotalElements());
        result.put("totalPages", productPage.getTotalPages());
        result.put("currentPage", productPage.getNumber());
        result.put("hasNext", productPage.hasNext());
        result.put("brands", new ArrayList<>());
        result.put("categories", new ArrayList<>());
        result.put("suggestions", new ArrayList<>());
        result.put("statistics", buildSearchStatistics("", productPage.getTotalElements()));
        
        return result;
    }

    private Pageable buildPageable(Integer page, Integer size, String sortBy) {
        page = page != null ? page : 0;
        size = size != null ? size : 20;
        
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt"); // 默认排序
        
        if (StringUtils.hasText(sortBy)) {
            switch (sortBy) {
                case "price_asc":
                    sort = Sort.by(Sort.Direction.ASC, "retailPrice");
                    break;
                case "price_desc":
                    sort = Sort.by(Sort.Direction.DESC, "retailPrice");
                    break;
                case "name_asc":
                    sort = Sort.by(Sort.Direction.ASC, "name");
                    break;
                case "name_desc":
                    sort = Sort.by(Sort.Direction.DESC, "name");
                    break;
                case "newest":
                    sort = Sort.by(Sort.Direction.DESC, "createdAt");
                    break;
                case "oldest":
                    sort = Sort.by(Sort.Direction.ASC, "createdAt");
                    break;
                case "rating":
                    sort = Sort.by(Sort.Direction.DESC, "averageRating");
                    break;
                case "sales":
                    sort = Sort.by(Sort.Direction.DESC, "salesCount");
                    break;
            }
        }
        
        return PageRequest.of(page, size, sort);
    }

    private void recordSearchAsync(String keyword, Map<String, Object> filters, Long userId, String ipAddress) {
        try {
            SearchRecord record = SearchRecord.builder()
                .keyword(keyword)
                .userId(userId)
                .ipAddress(ipAddress)
                .filters(filters != null ? filters.toString() : null)
                .resultCount(0L) // 将在搜索完成后更新
                .createdAt(LocalDateTime.now())
                .build();
                
            recordSearch(record);
        } catch (Exception e) {
            log.error("异步记录搜索异常", e);
        }
    }

    private Map<String, Object> buildSearchStatistics(String keyword, Long resultCount) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("keyword", keyword);
        stats.put("resultCount", resultCount);
        stats.put("searchTime", System.currentTimeMillis());
        return stats;
    }

    private Map<String, Object> createEmptySearchResult() {
        Map<String, Object> result = new HashMap<>();
        result.put("products", new PageImpl<Product>(new ArrayList<>()));
        result.put("totalElements", 0L);
        result.put("totalPages", 0);
        result.put("currentPage", 0);
        result.put("hasNext", false);
        result.put("brands", new ArrayList<>());
        result.put("categories", new ArrayList<>());
        result.put("suggestions", new ArrayList<>());
        result.put("statistics", buildSearchStatistics("", 0L));
        return result;
    }

    // 其他接口方法的基础实现
    
    @Override
    public Map<String, Object> getSearchStatistics(String startDate, String endDate) {
        // 基础实现，可以后续扩展
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalSearches", searchRecordRepository.count());
        return stats;
    }

    @Override
    public List<Map<String, Object>> getHotKeywords(Integer days, Integer limit) {
        // 基础实现，可以后续扩展
        return new ArrayList<>();
    }

    @Override
    public List<Map<String, Object>> getNoResultSearches(Integer days, Integer limit) {
        // 基础实现，可以后续扩展
        return new ArrayList<>();
    }

    @Override
    public int updateSuggestionWeights(List<Long> suggestionIds, Integer weight) {
        // 基础实现，可以后续扩展
        return 0;
    }

    @Override
    public int updateSuggestionStatus(List<Long> suggestionIds, Boolean enabled) {
        // 基础实现，可以后续扩展
        return 0;
    }

    @Override
    public int cleanupExpiredRecords(Integer days) {
        try {
            LocalDateTime cutoff = LocalDateTime.now().minusDays(days);
            return searchRecordRepository.deleteByCreatedAtBefore(cutoff);
        } catch (Exception e) {
            log.error("清理过期记录异常", e);
            return 0;
        }
    }

    @Override
    public int cleanupLowQualitySuggestions(Long minSearchCount, Integer days) {
        // 基础实现，可以后续扩展
        return 0;
    }

    @Override
    public Map<String, Object> generateSearchReport(String startDate, String endDate) {
        // 基础实现，可以后续扩展
        return new HashMap<>();
    }

    @Override
    public String exportSearchData(String startDate, String endDate, String format) {
        // 基础实现，可以后续扩展
        return "";
    }

    @Override
    public boolean isDuplicateSuggestion(String keyword) {
        return searchSuggestionRepository.findByKeywordIgnoreCase(keyword).isPresent();
    }

    @Override
    public Map<String, Object> getUserSearchPreferences(Long userId) {
        // 基础实现，可以后续扩展
        return new HashMap<>();
    }

    @Override
    public List<SearchSuggestion> getSmartSuggestions(Long userId, Integer limit) {
        // 基础实现，可以后续扩展
        return getTrendingSearches(limit);
    }

    @Override
    public List<String> getSpellingSuggestions(String keyword) {
        // 基础实现，可以后续扩展
        return new ArrayList<>();
    }

    @Override
    public List<String> getRelatedSearches(String keyword, Integer limit) {
        // 基础实现，可以后续扩展
        return new ArrayList<>();
    }
}