package com.example.springbootai.common;

import lombok.Data;

@Data
public class PageResult<T> {
    private Integer code;
    private String message;
    private PageData<T> data;

    @Data
    public static class PageData<T> {
        private java.util.List<T> list;
        private Long total;
        private Integer pageNum;
        private Integer pageSize;
        private Integer totalPages;
    }

    private PageResult() {}

    public static <T> PageResult<T> success(java.util.List<T> list, Long total, Integer pageNum, Integer pageSize) {
        PageResult<T> result = new PageResult<>();
        result.setCode(200);
        result.setMessage("success");
        
        PageData<T> pageData = new PageData<>();
        pageData.setList(list);
        pageData.setTotal(total);
        pageData.setPageNum(pageNum);
        pageData.setPageSize(pageSize);
        pageData.setTotalPages((int) Math.ceil((double) total / pageSize));
        
        result.setData(pageData);
        return result;
    }

    public static <T> PageResult<T> error(Integer code, String message) {
        PageResult<T> result = new PageResult<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    public static <T> PageResult<T> error(String message) {
        return error(500, message);
    }
}
