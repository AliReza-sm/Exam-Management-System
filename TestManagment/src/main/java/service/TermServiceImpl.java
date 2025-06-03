package service;

import dto.TermDto.TermDto;
import dto.TermDto.TermUpdateDto;
import entity.Term;
import exception.InvalidInputException;
import exception.NotAllowedException;
import exception.ResourceNotFoundException;
import repository.TermRepository;
import util.MyValidator;

import java.util.List;

public class TermServiceImpl implements TermService {

    private final TermRepository termRepository;

    public TermServiceImpl(TermRepository termRepository) {
        this.termRepository = termRepository;
    }

    @Override
    public TermDto createTerm(TermDto termDto) {
        try {
            termRepository.startTransaction();
            MyValidator.validate(termDto);
            try {
                termRepository.findByName(termDto.name());
            }catch (Exception e) {
                Term term = new Term();
                term.setName(termDto.name());
                term.setStartDate(termDto.startDate());
                term.setEndDate(termDto.endDate());
                Term savedTerm = termRepository.save(term);
                termRepository.commitTransaction();
                return mapToTermDto(savedTerm);
            }
        }catch (Exception e) {
            termRepository.rollbackTransaction();
            throw new InvalidInputException(e.getMessage());
        }
        throw new NotAllowedException("Term with this name already exists");
    }

    private TermDto mapToTermDto(Term term) {
        return new TermDto(term.getId(), term.getName(), term.getStartDate(), term.getEndDate());
    }

    @Override
    public TermDto getTermById(Long id) {
        Term term = termRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("term not found"));
        return mapToTermDto(term);
    }

    @Override
    public List<TermDto> getAllTerms() {
        return termRepository.findAll().stream()
                .map(this::mapToTermDto).toList();
    }

    @Override
    public void deleteTerm(Long id) {
        try {
            termRepository.startTransaction();
            termRepository.deleteById(id);
            termRepository.commitTransaction();
        }catch (Exception e) {
            termRepository.rollbackTransaction();
            throw new InvalidInputException(e.getMessage());
        }
    }
}
