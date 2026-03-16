package com.vaadin.starter.skeleton.repository;

import com.vaadin.starter.skeleton.model.AccessCertification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpreadsheetRepository extends JpaRepository<AccessCertification, Long> {
}
