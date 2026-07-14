package com.example.userservice.dto.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 📌 Page Response - Định dạng response cho API có phân trang
 * Cấu trúc chuẩn: { "data": [...], "meta": { "total": 100, "page": 0, "size": 10 } }
 *
 * @param <T> Kiểu dữ liệu của danh sách (UserResponseDTO, ProductDTO, ...)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PageResponse<T> {

    /**
     * Danh sách dữ liệu trong trang hiện tại
     */
    private List<T> data;

    /**
     * Thông tin meta của phân trang
     */
    private Meta meta;

    /**
     * Lớp Meta chứa thông tin phân trang
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Meta {
        /**
         * Tổng số bản ghi
         */
        private long total;

        /**
         * Trang hiện tại (bắt đầu từ 0)
         */
        private int page;

        /**
         * Số bản ghi trên mỗi trang
         */
        private int size;

        /**
         * Tổng số trang
         */
        private int totalPages;

        /**
         * Có trang trước không?
         */
        private boolean hasPrevious;

        /**
         * Có trang sau không?
         */
        private boolean hasNext;
    }

    /**
     * Tạo PageResponse từ Spring Page object
     */
    public static <T> PageResponse<T> from(org.springframework.data.domain.Page<T> page) {
        Meta meta = Meta.builder()
                .total(page.getTotalElements())
                .page(page.getNumber())
                .size(page.getSize())
                .totalPages(page.getTotalPages())
                .hasPrevious(page.hasPrevious())
                .hasNext(page.hasNext())
                .build();

        return PageResponse.<T>builder()
                .data(page.getContent())
                .meta(meta)
                .build();
    }
}