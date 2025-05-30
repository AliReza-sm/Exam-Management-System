package service;

import dto.QuestionDto.OptionCreationDto;
import dto.QuestionDto.OptionResponseDto;
import dto.QuestionDto.QuestionCreationDto;
import dto.QuestionDto.QuestionResponseDto;
import entity.*;
import exception.InvalidInputException;
import exception.NotAllowedException;
import exception.ResourceNotFoundException;
import repository.*;
import util.MyValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class QuestionServiceImpl implements QuestionService {

    private final QuestionRepository questionRepository;
    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;
    private final ExamQuestionRepository examQuestionRepository;

    public QuestionServiceImpl(QuestionRepository questionRepository,
                               TeacherRepository teacherRepository,
                               CourseRepository courseRepository,
                               ExamQuestionRepository examQuestionRepository) {
        this.questionRepository = questionRepository;
        this.teacherRepository = teacherRepository;
        this.courseRepository = courseRepository;
        this.examQuestionRepository = examQuestionRepository;
    }


    @Override
    public QuestionResponseDto createQuestion(Long teacherId, QuestionCreationDto questionCreationDto) {
        try {
            questionRepository.startTransaction();
            MyValidator.validate(questionCreationDto);
            Teacher teacher = teacherRepository.findById(teacherId)
                    .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
            Question question;
            if (questionCreationDto.type() == QuestionType.MULTIPLE_CHOICE) {
                if (questionCreationDto.options() != null || questionCreationDto.options().size() < 2) {
                    throw new InvalidInputException("multiple choice questions required at least 2 options");
                }
                if (questionCreationDto.options().stream()
                            .filter(OptionCreationDto::isCorrect)
                            .count() != 1) {
                    throw new InvalidInputException("multiple choice questions must have one correct option");
                }
                MultipleChoiceQuestion multipleChoiceQuestion = new MultipleChoiceQuestion();
                multipleChoiceQuestion.setText(questionCreationDto.text());
                multipleChoiceQuestion.setTitle(questionCreationDto.title());
                multipleChoiceQuestion.setCreatedBy(teacher);
                questionCreationDto.options().
                        forEach(optionDto -> {
                            Option option = new Option();
                            option.setText(optionDto.text());
                            option.setCorrect(optionDto.isCorrect());
                            multipleChoiceQuestion.addOption(option);
                        });
                question = multipleChoiceQuestion;
            } else if (questionCreationDto.type() == QuestionType.DESCRIPTIVE) {
                DescriptiveQuestion descriptiveQuestion = new DescriptiveQuestion();
                descriptiveQuestion.setText(questionCreationDto.text());
                descriptiveQuestion.setTitle(questionCreationDto.title());
                descriptiveQuestion.setCreatedBy(teacher);
                question = descriptiveQuestion;
            } else {
                throw new InvalidInputException("Invalid type of question");
            }

            if (questionCreationDto.courseBankId() != null) {
                Course course = courseRepository.findById(questionCreationDto.courseBankId())
                        .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
                course.addQuestionToBank(question);
            }
            Question savedQuestion = questionRepository.save(question);
            questionRepository.commitTransaction();
            return mapToQuestionResponseDto(savedQuestion);
        } catch (Exception e) {
            questionRepository.rollbackTransaction();
            throw new InvalidInputException("Course not found");
        }
    }

    @Override
    public QuestionResponseDto mapToQuestionResponseDto(Question question) {
        List<OptionResponseDto> optionResponseDtoList = new ArrayList<>();
        if (question instanceof MultipleChoiceQuestion multipleChoiceQuestion) {
            optionResponseDtoList = multipleChoiceQuestion.getOptions()
                    .stream().map(option -> new OptionResponseDto(option.getId(), option.getText(), option.isCorrect())).toList();
        }
        return new QuestionResponseDto(
                question.getId(),
                question.getTitle(),
                question.getText(),
                question.getQuestionType(),
                question.getCreatedBy().getId(),
                question.getCourseForBank().getId(),
                optionResponseDtoList
        );
    }

    @Override
    public QuestionResponseDto updateQuestion(Long questionId, QuestionCreationDto updateDto, Long requestingTeacherId) {
        try {
            questionRepository.startTransaction();
            Question question = questionRepository.findById(questionId)
                    .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
            if (!question.getCreatedBy().getId().equals(requestingTeacherId)) {
                throw new NotAllowedException("only the writer can update this question");
            }
            if (updateDto.title() != null) {
                question.setTitle(updateDto.title());
            }
            if (updateDto.text() != null) {
                question.setText(updateDto.text());
            }

            if (question.getQuestionType() == updateDto.type()) {
                if (question instanceof MultipleChoiceQuestion multipleChoiceQuestion) {
                    int size = updateDto.options().size();
                    for (int i = 0; i < size; i++) {
                        OptionCreationDto optionCreationDto = updateDto.options().get(i);
                        if (optionCreationDto != null) {
                            if (i < multipleChoiceQuestion.getOptions().size()) {
                                Option option = new Option();
                                option.setText(optionCreationDto.text());
                                option.setCorrect(optionCreationDto.isCorrect());
                                multipleChoiceQuestion.removeOption(multipleChoiceQuestion.getOptions().get(i));
                                multipleChoiceQuestion.addOption(option);
                            } else {
                                Option option = new Option();
                                option.setText(optionCreationDto.text());
                                option.setCorrect(optionCreationDto.isCorrect());
                                multipleChoiceQuestion.addOption(option);
                            }
                        }
                    }
                }
            } else {
                if (question instanceof MultipleChoiceQuestion) {
                    QuestionCreationDto questionCreationDto = new QuestionCreationDto(
                            question.getTitle(),
                            question.getText(),
                            QuestionType.DESCRIPTIVE,
                            question.getCourseForBank().getId(),
                            null);
                    QuestionResponseDto createdQuestion = createQuestion(question.getId(), questionCreationDto);
                    deleteQuestion(questionId, requestingTeacherId);
                    return createdQuestion;
                }
                if (question instanceof DescriptiveQuestion) {
                    QuestionCreationDto questionCreationDto = new QuestionCreationDto(
                            question.getTitle(),
                            question.getText(),
                            QuestionType.MULTIPLE_CHOICE,
                            question.getCourseForBank().getId(),
                            updateDto.options()
                    );
                    QuestionResponseDto createdQuestion = createQuestion(question.getId(), questionCreationDto);
                    deleteQuestion(questionId, requestingTeacherId);
                    return createdQuestion;
                }
            }
            Question updatedQuestion = questionRepository.update(question);
            questionRepository.commitTransaction();
            return mapToQuestionResponseDto(updatedQuestion);
        } catch (Exception e) {
            questionRepository.rollbackTransaction();
            throw new NotAllowedException(e.getMessage());
        }
    }

    @Override
    public void deleteQuestion(Long questionId, Long requestingTeacherId) {
        try {
            questionRepository.startTransaction();
            Question question = questionRepository.findById(questionId)
                    .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
            if (!question.getCreatedBy().getId().equals(requestingTeacherId)) {
                throw new NotAllowedException("only the writer can delete this question");
            }
            List<ExamQuestion> usagesInExams = examQuestionRepository.findByQuestion(question);
            if (!usagesInExams.isEmpty()) {
                throw new NotAllowedException("question used in an exam and cannot be deleted");
            }
            questionRepository.delete(question);
            questionRepository.commitTransaction();
        } catch (Exception e) {
            questionRepository.rollbackTransaction();
            throw new NotAllowedException(e.getMessage());
        }
    }

    @Override
    public QuestionResponseDto getQuestionById(Long questionId) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
        return mapToQuestionResponseDto(question);
    }

    @Override
    public List<QuestionResponseDto> getQuestionsByTeacher(Long teacherId) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
        return questionRepository.findByCreatedBy(teacher)
                .stream().map(this::mapToQuestionResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<QuestionResponseDto> getQuestionBankForCourse(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        return questionRepository.findByCourseForBank(course)
                .stream().map(this::mapToQuestionResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<QuestionResponseDto> getQuestionByTitle(String title) {
        return questionRepository.findByTitleContaining(title)
                .stream().map(this::mapToQuestionResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<QuestionResponseDto> getQuestionByText(String text) {
        return questionRepository.findByTextContaining(text)
                .stream().map(this::mapToQuestionResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    public void addQuestionToCourseBank(Long questionId, Long courseId, Long requestingTeacherId) {
        try {
            questionRepository.startTransaction();
            Question question = questionRepository.findById(questionId)
                    .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

            if (!question.getCreatedBy().getId().equals(requestingTeacherId) && !course.getTeacher().getId().equals(requestingTeacherId)) {
                throw new NotAllowedException("teacher does not belong to this course or not the writer of this question");
            }

            course.addQuestionToBank(question);
            questionRepository.update(question);
            questionRepository.commitTransaction();
        } catch (Exception e) {
            questionRepository.rollbackTransaction();
            throw new NotAllowedException(e.getMessage());
        }
    }

    @Override
    public void removeQuestionFromCourseBank(Long questionId, Long courseId, Long requestingTeacherId) {
        try {
            questionRepository.startTransaction();
            Question question = questionRepository.findById(questionId)
                    .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
            Course course = courseRepository.findById(courseId)
                    .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
            if (!course.getTeacher().getId().equals(requestingTeacherId)) {
                throw new NotAllowedException("teacher does not belong to this course");
            }
            if (!question.getCourseForBank().getId().equals(courseId)) {
                throw new InvalidInputException("question does not belong to this course question's bank");
            }

            course.removeQuestionFromBank(question);
            questionRepository.update(question);
            questionRepository.commitTransaction();
        }catch (Exception e){
            questionRepository.rollbackTransaction();
            throw new NotAllowedException(e.getMessage());
        }
    }
}
