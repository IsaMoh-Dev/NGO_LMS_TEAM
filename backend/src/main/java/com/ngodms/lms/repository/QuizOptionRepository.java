package com.ngodms.lms.repository;

import com.ngodms.lms.model.QuizOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

/** Option data access; the batched In-variant feeds quiz details and grading in one query. */
@Repository
public interface QuizOptionRepository extends JpaRepository<QuizOption, Long> {

    List<QuizOption> findByQuestionId(Long questionId);

    // findByQuestionIdIn: the "In" suffix becomes SQL WHERE question_id IN (...),
    // fetching options for MANY questions in ONE query instead of one per question.
    List<QuizOption> findByQuestionIdIn(Collection<Long> questionIds);

    @Modifying
    void deleteByQuestionId(Long questionId);
}
