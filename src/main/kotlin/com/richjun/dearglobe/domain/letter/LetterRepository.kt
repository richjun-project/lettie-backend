package com.richjun.dearglobe.domain.letter

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface LetterRepository : JpaRepository<Letter, Long>, LetterRepositoryCustom 