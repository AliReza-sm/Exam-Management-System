package service;

import dto.TermDto.TermDto;
import dto.TermDto.TermUpdateDto;

import java.util.List;

public interface TermService {
    TermDto createTerm(TermDto termDto);
    TermDto getTermById(Long id);
    List<TermDto> getAllTerms();
    void deleteTerm(Long id);
}
