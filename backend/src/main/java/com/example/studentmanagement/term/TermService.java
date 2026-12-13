package com.example.studentmanagement.term;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.studentmanagement.common.api.PageQuery;
import com.example.studentmanagement.common.api.PageResponse;
import com.example.studentmanagement.common.api.SortWhitelist;
import com.example.studentmanagement.common.exception.ConflictException;
import com.example.studentmanagement.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Map;

/**
 * 学期的增删改查：学期名称唯一，重复时返回 409；不存在时返回 404。
 */
@Service
@RequiredArgsConstructor
public class TermService {

    /** 学期列表允许的排序字段。 */
    private static final Map<String, SFunction<Term, ?>> SORTS = Map.of(
            "id", Term::getId,
            "name", Term::getName,
            "startDate", Term::getStartDate,
            "endDate", Term::getEndDate);

    private final TermMapper termMapper;

    public PageResponse<TermResponse> list(PageQuery pageQuery, String keyword) {
        LambdaQueryWrapper<Term> wrapper = Wrappers.lambdaQuery();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Term::getName, keyword.trim());
        }
        SortWhitelist.apply(wrapper, pageQuery, SORTS, Term::getId);
        IPage<Term> page = termMapper.selectPage(
                new Page<>(pageQuery.getPage(), pageQuery.getSize()), wrapper);
        return PageResponse.from(page.convert(TermResponse::from));
    }

    public TermResponse get(Long id) {
        return TermResponse.from(findExisting(id));
    }

    public TermResponse create(TermRequest request) {
        ensureNameAvailable(request.name().trim(), null);
        Term term = new Term();
        term.setName(request.name().trim());
        term.setStartDate(request.startDate());
        term.setEndDate(request.endDate());
        termMapper.insert(term);
        return TermResponse.from(term);
    }

    public TermResponse update(Long id, TermRequest request) {
        Term term = findExisting(id);
        ensureNameAvailable(request.name().trim(), id);
        term.setName(request.name().trim());
        term.setStartDate(request.startDate());
        term.setEndDate(request.endDate());
        termMapper.updateById(term);
        return TermResponse.from(term);
    }

    public void delete(Long id) {
        findExisting(id);
        termMapper.deleteById(id);
    }

    private Term findExisting(Long id) {
        Term term = termMapper.selectById(id);
        if (term == null) {
            throw new ResourceNotFoundException("学期不存在");
        }
        return term;
    }

    private void ensureNameAvailable(String name, Long excludeId) {
        LambdaQueryWrapper<Term> wrapper = Wrappers.<Term>lambdaQuery().eq(Term::getName, name);
        if (excludeId != null) {
            wrapper.ne(Term::getId, excludeId);
        }
        if (termMapper.selectCount(wrapper) > 0) {
            throw new ConflictException("学期名称已存在");
        }
    }
}
