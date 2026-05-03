package com.plantcare.nursery_expert.Service;

import com.plantcare.nursery_expert.Entity.Sections;
import com.plantcare.nursery_expert.Exception.ResourceNotFoundException;
import com.plantcare.nursery_expert.Exception.ValidationException;
import com.plantcare.nursery_expert.Repository.SectionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class SectionService {

    private final SectionRepository sectionRepository;

    public SectionService(SectionRepository sectionRepository) {
        this.sectionRepository = sectionRepository;
    }

    @Transactional(readOnly = true)
    public List<Sections> getAll() {
        return sectionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Sections getById(Long id) {
        return sectionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Section", "id", id));
    }

    public Sections create(String name, String description) {
        if (sectionRepository.existsByName(name)) {
            throw new ValidationException("A section with name '" + name + "' already exists");
        }
        Sections section = Sections.builder().name(name).description(description).build();
        return sectionRepository.save(section);
    }

    public Sections update(Long id, String name, String description) {
        Sections section = getById(id);
        section.setName(name);
        section.setDescription(description);
        return sectionRepository.save(section);
    }

    public void delete(Long id) {
        if (!sectionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Section", "id", id);
        }
        sectionRepository.deleteById(id);
    }
}
