package com.waimai.common;

import com.github.pagehelper.PageInfo;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页结果封装类
 * 配合 PageHelper 分页插件使用，将分页信息统一封装返回
 */
@Data
public class PageResult<T> implements Serializable {

    /** 总记录数 */
    private Long total;

    /** 当前页数据列表 */
    private List<T> list;

    /** 当前页码 */
    private Integer pageNum;

    /** 每页大小 */
    private Integer pageSize;

    /** 总页数 */
    private Integer pages;

    /**
     * 通过 PageInfo 构建分页结果
     * @param pageInfo PageHelper 分页信息对象
     */
    public static <T> PageResult<T> of(PageInfo<T> pageInfo) {
        PageResult<T> pageResult = new PageResult<>();
        pageResult.setTotal(pageInfo.getTotal());
        pageResult.setList(pageInfo.getList());
        pageResult.setPageNum(pageInfo.getPageNum());
        pageResult.setPageSize(pageInfo.getPageSize());
        pageResult.setPages(pageInfo.getPages());
        return pageResult;
    }

    /**
     * 通过列表和 PageInfo 构建分页结果（列表类型可能与 PageInfo 不同）
     */
    public static <T> PageResult<T> of(List<T> list, PageInfo<?> pageInfo) {
        PageResult<T> pageResult = new PageResult<>();
        pageResult.setTotal(pageInfo.getTotal());
        pageResult.setList(list);
        pageResult.setPageNum(pageInfo.getPageNum());
        pageResult.setPageSize(pageInfo.getPageSize());
        pageResult.setPages(pageInfo.getPages());
        return pageResult;
    }
}
