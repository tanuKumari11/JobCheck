package com.jobcheck.check;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface SavedCheckRepository extends JpaRepository<SavedCheck, Long> {

    List<SavedCheck> findTop50ByUsernameOrderByIdDesc(String username);

    /** The username is part of the query, so nobody can delete another person's check by guessing its ID. */
    @Transactional
    long deleteByIdAndUsername(Long id, String username);
}
