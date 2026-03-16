package com.vaadin.starter.skeleton.service;

import com.vaadin.starter.skeleton.model.AccessCertification;
import com.vaadin.starter.skeleton.model.AccessCertificationStatus;
import com.vaadin.starter.skeleton.repository.SpreadsheetRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class SpreadsheetService {

    private final SpreadsheetRepository repository;

    public SpreadsheetService(SpreadsheetRepository repository) {
        this.repository = repository;
    }

    public AccessCertification save(AccessCertification accessCertification) {
        return repository.save(accessCertification);
    }

    @Transactional(readOnly = true)
    public Page<AccessCertification> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }

    public void updateStatus(Long id, AccessCertificationStatus status, String reason) {
        repository.findById(id).ifPresent(s -> {
            s.setStatus(status);
            s.setReason(reason);
            repository.save(s);
        });
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}
