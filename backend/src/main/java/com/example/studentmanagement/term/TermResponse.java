package com.example.studentmanagement.term;

import java.time.LocalDate;

/**
 * 学期接口返回体，日期以 yyyy-MM-dd 输出。
 */
public record TermResponse(Long id, String name, LocalDate startDate, LocalDate endDate) {

    public static TermResponse from(Term term) {
        return new TermResponse(term.getId(), term.getName(), term.getStartDate(), term.getEndDate());
    }
}
