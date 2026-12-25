package com.vertyll.snaptale.translation;

import org.springframework.data.jpa.repository.JpaRepository;

interface TranslationRepository extends JpaRepository<TranslationEntity, String> {
}
